package cc.star0.wear.dirtyfrag

import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.MotionScheme
import androidx.wear.compose.material3.dynamicColorScheme

// Blue accent from BakaSU's wear_theme_swatches, on black with tinted surface roles.
private val DirtyFragColors = ColorScheme(
    primary = Color(0xFF9FCAFF),
    primaryDim = Color(0xFF80B6F2),
    onPrimary = Color(0xFF003258),
    primaryContainer = Color(0xFF00497D),
    onPrimaryContainer = Color(0xFFD1E4FF),
    secondary = Color(0xFFBBC7DB),
    secondaryDim = Color(0xFFA0ADC0),
    onSecondary = Color(0xFF253141),
    secondaryContainer = Color(0xFF3B4858),
    onSecondaryContainer = Color(0xFFD7E3F8),
    tertiary = Color(0xFFB8D3B0),
    tertiaryDim = Color(0xFF9EB996),
    onTertiary = Color(0xFF253622),
    tertiaryContainer = Color(0xFF3B4D37),
    onTertiaryContainer = Color(0xFFD4EFCC),
    surfaceContainerLow = Color(0xFF17212D),
    surfaceContainer = Color(0xFF202C3A),
    surfaceContainerHigh = Color(0xFF374253),
    onSurface = Color(0xFFE1E2E8),
    onSurfaceVariant = Color(0xFFC2C7D0),
    outline = Color(0xFF8C919A),
    outlineVariant = Color(0xFF424750),
    background = Color.Black,
    onBackground = Color(0xFFE1E2E8),
    error = Color(0xFFFFB4AB),
    errorDim = Color(0xFFFF897D),
    errorContainer = Color(0xFF93000A),
    onError = Color(0xFF690005),
    onErrorContainer = Color(0xFFFFDAD6),
)

internal object WearLayout {
    val itemSpacing = 4.dp
    val compactSpacing = 2.dp
    val cardPadding = CardDefaults.ContentPadding
    val sectionPadding = ButtonDefaults.ContentPadding.calculateStartPadding(LayoutDirection.Ltr)
}

@Composable
fun WearDirtyFragTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    // Re-read system colors when Android updates the resource configuration.
    val colorScheme = remember(context, LocalConfiguration.current) {
        dynamicColorScheme(context)?.copy(background = Color.Black) ?: DirtyFragColors
    }
    MaterialTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}
