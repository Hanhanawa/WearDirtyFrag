package cc.star0.wear.dirtyfrag

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ProgressIndicatorDefaults
import androidx.wear.compose.material3.SegmentedCircularProgressIndicator
import androidx.wear.compose.material3.SurfaceTransformation
import kotlinx.coroutines.flow.first
import androidx.wear.compose.material3.Text

@Composable
fun RunScreen(
    state: UiState,
    onBack: () -> Unit,
    onOpenManager: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberTransformingLazyColumnState()
    val pending = state.rootAuthorizationPending || state.hookedNoRoot
    val title = stringResource(
        when {
            state.running -> R.string.running
            state.rooted -> R.string.rooted
            pending -> R.string.status_root_check_manager
            else -> R.string.progress_failure
        },
    )
    val container = when {
        state.running || pending -> MaterialTheme.colorScheme.primaryContainer
        state.rooted -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.errorContainer
    }
    val contentColor = when {
        state.running || pending -> MaterialTheme.colorScheme.onPrimaryContainer
        state.rooted -> MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.onErrorContainer
    }
    LaunchedEffect(state.running, state.logLines.size) {
        if (!state.running) {
            listState.scrollToItem(0)
            return@LaunchedEffect
        }
        if (state.logLines.isNotEmpty()) {
            // Wait for layout to include the latest log batch before choosing the last item.
            val totalItemsCount = snapshotFlow { listState.layoutInfo.totalItemsCount }
                .first { it >= state.logLines.size + 2 }
            listState.animateScrollToItem(totalItemsCount - 1)
        }
    }
    WearScreenList(
        title = title,
        modifier = modifier,
        onBack = onBack.takeUnless { state.running },
        listState = listState,
    ) { spec ->
        item(key = "progress") {
            Card(
                modifier = listItem(spec, minListPadding = true).semantics {
                    liveRegion = LiveRegionMode.Polite
                },
                colors = CardDefaults.cardColors(containerColor = container, contentColor = contentColor),
                contentPadding = WearLayout.cardPadding,
                transformation = SurfaceTransformation(spec),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(WearLayout.itemSpacing),
                ) {
                    Box(Modifier.size(ProgressSize), contentAlignment = Alignment.Center) {
                        SegmentedCircularProgressIndicator(
                            segmentCount = UiState.RUN_STEPS,
                            segmentValue = { it < state.runStep },
                            colors = ProgressIndicatorDefaults.colors(
                                indicatorColor = contentColor,
                                trackColor = contentColor.copy(alpha = 0.2f),
                            ),
                        )
                        Text(
                            text = stringResource(R.string.run_step_short, state.runStep, UiState.RUN_STEPS),
                            style = MaterialTheme.typography.numeralSmall,
                            color = contentColor,
                        )
                    }
                    Text(
                        text = when (state.exploitPhase) {
                            "setup" -> stringResource(R.string.run_step_phase_setup)
                            "exploit" -> stringResource(R.string.run_step_phase_exploit)
                            "init" -> stringResource(R.string.run_step_phase_init)
                            "cleanup" -> stringResource(R.string.run_step_phase_cleanup)
                            else -> stringResource(R.string.run_step_counter, state.runStep, UiState.RUN_STEPS)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = contentColor,
                        textAlign = TextAlign.Center,
                    )
                    if (pending && !state.running && !state.rooted) {
                        Text(
                            text = stringResource(R.string.root_manager_authorization_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = contentColor,
                        )
                    }
                }
            }
        }
        if (!state.running && (state.rooted || pending)) {
            item(key = "open-manager") {
                Button(
                    onClick = onOpenManager,
                    colors = ButtonDefaults.filledVariantButtonColors(),
                    icon = { Icon(Icons.Rounded.Terminal, null, Modifier.size(ButtonDefaults.IconSize)) },
                    modifier = listItem(spec, minListPadding = true),
                    transformation = SurfaceTransformation(spec),
                ) { Text(stringResource(R.string.open_su_manager)) }
            }
        }
        items(state.logLines.size) { index ->
            val line = state.logLines[index]
            Text(
                text = line.text,
                color = if (line.header) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                style = if (line.header) MaterialTheme.typography.labelMedium
                    else MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                modifier = listTextItem(spec).padding(horizontal = WearLayout.sectionPadding),
            )
        }
    }
}

private val ProgressSize = 72.dp
