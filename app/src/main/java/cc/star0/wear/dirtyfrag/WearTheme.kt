package cc.star0.wear.dirtyfrag

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.MotionScheme

private val ExploitBlue = Color(0xFFA8C7FA)

private val DirtyFragColors: ColorScheme = ColorScheme(
    primary = ExploitBlue,
    onPrimary = Color(0xFF0B1D35),
    error = Color(0xFFFFB4AB),
)

@Composable
fun WearDirtyFragTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DirtyFragColors,
        motionScheme = MaterialTheme.motionScheme,
        content = content,
    )
}
