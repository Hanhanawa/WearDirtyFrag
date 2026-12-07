package cc.star0.wear.dirtyfrag

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ListSubHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.SwitchButton
import androidx.wear.compose.material3.Text

@Composable
fun RootScreen(
    state: UiState,
    onRunConfirmed: () -> Unit,
    onOpenManager: () -> Unit,
    onPickSuManager: () -> Unit,
    onOpenMenu: @Suppress("UNUSED_PARAMETER") () -> Unit,
    onOpenLog: () -> Unit,
    onRequestPackageVisibility: () -> Unit,
    onExpertModeChange: (Boolean) -> Unit,
    onAutorunChange: (Boolean) -> Unit,
    onAutoRebootChange: (Boolean) -> Unit,
    onModulesChange: (Boolean) -> Unit,
    onOpenAbout: () -> Unit,
) {
    WearScreenList(
        title = stringResource(R.string.app_name),
        backToTop = true,
    ) { transformationSpec ->
        item {
            StatusCard(
                state = state,
                onRunConfirmed = onRunConfirmed,
                onOpenManager = onOpenManager,
                onPickSuManager = onPickSuManager,
                onRequestPackageVisibility = onRequestPackageVisibility,
                transformation = SurfaceTransformation(transformationSpec),
                modifier = listItem(transformationSpec, minListPadding = true),
            )
        }
        if (
            state.hasPackageVisibility &&
            state.suManagerPkg != null &&
            !state.rooted &&
            (state.rootAuthorizationPending || state.hookedNoRoot)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .then(listTextItem(transformationSpec))
                        .padding(horizontal = WearLayout.sectionPadding),
                ) {
                    Text(
                        text = stringResource(R.string.root_manager_authorization_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        item {
            Button(
                colors = ButtonDefaults.filledVariantButtonColors(),
                onClick = onPickSuManager,
                icon = {
                    if (state.suManagerIcon != null) {
                        ManagerIcon(
                            state.suManagerIcon,
                            Modifier.size(ButtonDefaults.IconSize),
                        )
                    } else {
                        Icon(
                            Icons.Filled.Terminal,
                            contentDescription = null,
                            Modifier.size(ButtonDefaults.IconSize),
                        )
                    }
                },
                label = {
                    Text(
                        text = stringResource(R.string.su_manager),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                secondaryLabel = {
                    Text(
                        text = suManagerSubtitle(state),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                transformation = SurfaceTransformation(transformationSpec),
                modifier = listItem(transformationSpec, minListPadding = true),
            )
        }
        item {
            ListSubHeader(
                modifier = listItem(transformationSpec),
                transformation = SurfaceTransformation(transformationSpec),
            ) { Text(stringResource(R.string.run_settings)) }
        }
        item {
            SwitchButton(
                checked = state.modulesEnabled,
                onCheckedChange = onModulesChange,
                icon = {
                    Icon(
                        Icons.Filled.Memory,
                        contentDescription = null,
                        Modifier.size(ButtonDefaults.IconSize),
                    )
                },
                label = { Text(stringResource(R.string.ksu_modules)) },
                secondaryLabel = {
                    Text(
                        stringResource(
                            if (state.modulesEnabled) R.string.modules_enabled
                            else R.string.modules_disabled
                        )
                    )
                },
                transformation = SurfaceTransformation(transformationSpec),
                modifier = listItem(transformationSpec, minListPadding = true),
            )
        }
        item {
            SwitchButton(
                checked = state.expertMode,
                onCheckedChange = onExpertModeChange,
                icon = {
                    Icon(
                        Icons.Filled.DeveloperMode,
                        contentDescription = null,
                        Modifier.size(ButtonDefaults.IconSize),
                    )
                },
                label = { Text(stringResource(R.string.expert_mode)) },
                transformation = SurfaceTransformation(transformationSpec),
                modifier = listItem(transformationSpec, minListPadding = true),
            )
        }
        if (state.expertMode) {
            item {
                ListSubHeader(
                    modifier = listItem(transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                ) { Text(stringResource(R.string.boot_settings)) }
            }
            item {
                SwitchButton(
                    checked = state.autorun,
                    onCheckedChange = onAutorunChange,
                    icon = {
                        Icon(
                            Icons.Filled.Power,
                            contentDescription = null,
                            Modifier.size(ButtonDefaults.IconSize),
                        )
                    },
                    label = { Text(stringResource(R.string.autorun)) },
                    secondaryLabel = { Text(stringResource(R.string.autorun_description)) },
                    transformation = SurfaceTransformation(transformationSpec),
                    modifier = listItem(transformationSpec, minListPadding = true),
                )
            }
            if (state.autorun) {
                item {
                    SwitchButton(
                        checked = state.autoReboot,
                        onCheckedChange = onAutoRebootChange,
                        icon = {
                            Icon(
                                Icons.Filled.Refresh,
                                contentDescription = null,
                                Modifier.size(ButtonDefaults.IconSize),
                            )
                        },
                        label = { Text(stringResource(R.string.auto_reboot)) },
                        secondaryLabel = { Text(stringResource(R.string.auto_reboot_description)) },
                        transformation = SurfaceTransformation(transformationSpec),
                        modifier = listItem(transformationSpec, minListPadding = true),
                    )
                }
            }
        }
        item {
            val hasLogs = state.availableLogFileNames.isNotEmpty()
            if (hasLogs) {
                Card(
                    onClick = onOpenLog,
                    transformation = SurfaceTransformation(transformationSpec),
                    contentPadding = WearLayout.cardPadding,
                    modifier = listItem(transformationSpec, minListPadding = true),
                ) {
                    LastRunLogContent(state)
                }
            } else {
                Card(
                    transformation = SurfaceTransformation(transformationSpec),
                    contentPadding = WearLayout.cardPadding,
                    modifier = listItem(transformationSpec, minListPadding = true),
                ) {
                    LastRunLogContent(state)
                }
            }
        }
        item {
            Button(
                colors = ButtonDefaults.filledVariantButtonColors(),
                onClick = onOpenAbout,
                icon = {
                    Icon(
                        Icons.Filled.Info,
                        contentDescription = null,
                        Modifier.size(ButtonDefaults.IconSize),
                    )
                },
                label = { Text(stringResource(R.string.about), maxLines = 1) },
                transformation = SurfaceTransformation(transformationSpec),
                modifier = listItem(transformationSpec, minListPadding = true),
            )
        }
    }
}

@Composable
private fun suManagerSubtitle(state: UiState): String {
    if (!state.hasPackageVisibility) {
        return stringResource(R.string.su_manager_missing_permission)
    }
    val label = state.suManagerLabel
    return if (label != null) {
        stringResource(R.string.su_manager_selected, label, state.suManagerPkg ?: "")
    } else {
        stringResource(R.string.su_manager_required)
    }
}

@Composable
private fun LastRunLogContent(state: UiState) {
    Column(verticalArrangement = Arrangement.spacedBy(WearLayout.compactSpacing)) {
        Text(
            text = stringResource(R.string.last_run_log),
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (state.lastRunLines.isEmpty()) {
            Text(
                text = stringResource(R.string.no_logs),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            state.lastRunLines.takeLast(3).forEach { line ->
                Text(
                    text = line.text,
                    color = if (line.header) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
