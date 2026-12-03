package app.logy.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.logy.ThemeMode

private val LightColors = lightColorScheme(
    primary = Color(0xFF6236AB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8E1FF),
    onPrimaryContainer = Color(0xFF21105E),
    secondary = Color(0xFF006B5C),
    secondaryContainer = Color(0xFF79F8DC),
    background = Color(0xFFF7F6FA),
    surface = Color(0xFFF7F6FA),
    onSurface = Color(0xFF201D29),
    onSurfaceVariant = Color(0xFF514B5D),
    surfaceContainerLow = Color(0xFFFCFAFF),
    surfaceContainer = Color(0xFFF0EDF6),
    surfaceContainerHigh = Color(0xFFEAE6F2),
    outlineVariant = Color(0xFFCEC8DA)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFC5B3FF),
    onPrimary = Color(0xFF362479),
    primaryContainer = Color(0xFF4D3B96),
    onPrimaryContainer = Color(0xFFE8E1FF),
    secondary = Color(0xFF58DBC1),
    secondaryContainer = Color(0xFF005045),
    background = Color(0xFF15141D),
    surface = Color(0xFF15141D),
    onSurface = Color(0xFFF3F0FA),
    onSurfaceVariant = Color(0xFFCDC6DB),
    surfaceContainerLow = Color(0xFF1B1924),
    surfaceContainer = Color(0xFF22202D),
    surfaceContainerHigh = Color(0xFF2E2B3B),
    outlineVariant = Color(0xFF504A60)
)

private val LogyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LogyTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = mode == ThemeMode.DARK || (mode == ThemeMode.SYSTEM && isSystemInDarkTheme())
    MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, shapes = LogyShapes, content = content)
}
