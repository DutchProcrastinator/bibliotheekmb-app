package nl.dutchprocrastinator.bibliotheekmb.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/*
 * Landelijke huisstijl de Bibliotheek (huisstijlhandboek juni 2026):
 * colours are beige, antraciet and wit. Orange is for the logo only (too little contrast for text).
 * Layout: white and beige rounded blocks with antraciet text; pill-shaped dark labels.
 * Fonts: The Mix (licensed to VOB members only, not bundled) for headings, Arial for body text;
 * we use the system sans, with light weights for large headings as The Mix Semi Light does.
 */
val Beige = Color(0xFFFDE5D0)
val Antraciet = Color(0xFF39373A)
val Wit = Color(0xFFFFFFFF)
private val AntracietLight = Color(0xFF4A484B)
private val Grey = Color(0xFF6B686C)
private val ErrorRed = Color(0xFFB3261E)

private val LightColors = lightColorScheme(
    primary = Antraciet, onPrimary = Wit,
    primaryContainer = Antraciet, onPrimaryContainer = Wit,
    secondary = Antraciet, onSecondary = Wit,
    secondaryContainer = Beige, onSecondaryContainer = Antraciet,
    background = Beige, onBackground = Antraciet,
    surface = Wit, onSurface = Antraciet,
    surfaceVariant = Beige, onSurfaceVariant = Grey,
    surfaceContainerLowest = Wit, surfaceContainerLow = Wit, surfaceContainer = Wit,
    surfaceContainerHigh = Wit, surfaceContainerHighest = Wit,
    outline = Antraciet, outlineVariant = Color(0xFFE6CDB8),
    error = ErrorRed,
)

private val DarkColors = darkColorScheme(
    primary = Beige, onPrimary = Antraciet,
    primaryContainer = Beige, onPrimaryContainer = Antraciet,
    secondary = Beige, onSecondary = Antraciet,
    secondaryContainer = Color(0xFF5C595D), onSecondaryContainer = Beige,
    background = Color(0xFF211F22), onBackground = Wit,
    surface = Antraciet, onSurface = Wit,
    surfaceVariant = AntracietLight, onSurfaceVariant = Color(0xFFCFC8C2),
    surfaceContainerLowest = Antraciet, surfaceContainerLow = Antraciet, surfaceContainer = Antraciet,
    surfaceContainerHigh = Antraciet, surfaceContainerHighest = Antraciet,
    outline = Beige, outlineVariant = Color(0xFF5A575B),
    error = Color(0xFFF2B8B5),
)

private val BrandShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val BrandTypography = Typography().run {
    copy(
        displaySmall = displaySmall.copy(fontWeight = FontWeight.Light),
        headlineLarge = headlineLarge.copy(fontWeight = FontWeight.Light),
        headlineMedium = headlineMedium.copy(fontWeight = FontWeight.Light),
        headlineSmall = headlineSmall.copy(fontWeight = FontWeight.Normal),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.Normal),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.Medium),
    )
}

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        shapes = BrandShapes,
        typography = BrandTypography,
        content = content,
    )
}
