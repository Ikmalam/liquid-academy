package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
  primary = SkyPrimaryDark,
  onPrimary = Color(0xFF0A192F),
  primaryContainer = Color(0xFF172D5C),
  onPrimaryContainer = Color(0xFFDBEAFE),
  secondary = Color(0xFF818CF8),
  onSecondary = Color(0xFF1E1B4B),
  tertiary = Color(0xFF34D399),
  background = ObsidianCanvas,
  onBackground = PearlInk,
  surface = Color(0xFF0F1624),
  onSurface = PearlInk,
  surfaceVariant = Color(0xFF1A2234),
  onSurfaceVariant = ZincMutedDark,
  outline = HairlineDark,
  outlineVariant = Color(0xFF28344A),
  error = Color(0xFFF87171),
  errorContainer = TrapRedBg,
)

private val LightColorScheme = lightColorScheme(
  primary = CobaltBright,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFDBEAFE),
  onPrimaryContainer = Color(0xFF1E3A8A),
  secondary = IndigoAccent,
  onSecondary = Color.White,
  tertiary = MasterEmerald,
  background = PearlCanvas,
  onBackground = ZincInk,
  surface = Color(0xFFFCFEFF),
  onSurface = ZincInk,
  surfaceVariant = Color(0xFFEAF1F8),
  onSurfaceVariant = ZincMuted,
  outline = HairlineLight,
  outlineVariant = Color(0xFFD6E0EC),
  error = TrapRed,
  errorContainer = TrapRedBg,
)

val KognisiaShapes = Shapes(
  small = RoundedCornerShape(14.dp),
  medium = RoundedCornerShape(22.dp),
  large = RoundedCornerShape(28.dp),
  extraLarge = RoundedCornerShape(34.dp),
)

data class LiquidGlassTokens(
  val isDark: Boolean = false,
  val solidFocusMode: Boolean = false,
  val glassFillTop: Color = Color(0xDBFFFFFF),
  val glassFillBottom: Color = Color(0x96FFFFFF),
  val frostedPaper: Color = FrostedLightSurface,
  val glassBorderTop: Color = Color(0xFFFFFFFF),
  val glassBorderBottom: Color = Color(0x5294A3B8),
  val glassSpecularGlow: Color = Color(0x4DFFFFFF),
)

val LocalLiquidGlass = staticCompositionLocalOf { LiquidGlassTokens() }

@Composable
fun KognisiaTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  solidFocusMode: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val glassTokens = if (darkTheme) {
    LiquidGlassTokens(
      isDark = true,
      solidFocusMode = solidFocusMode,
      glassFillTop = if (solidFocusMode) Color(0xFF131B2B) else Color(0xC41E293B),
      glassFillBottom = if (solidFocusMode) Color(0xFF131B2B) else Color(0x990F172A),
      frostedPaper = if (solidFocusMode) Color(0xFF131B2B) else FrostedDarkSurface,
      glassBorderTop = if (solidFocusMode) HairlineDark else Color(0x47FFFFFF),
      glassBorderBottom = if (solidFocusMode) HairlineDark else Color(0x14FFFFFF),
      glassSpecularGlow = if (solidFocusMode) Color.Transparent else Color(0x1C93C5FD),
    )
  } else {
    LiquidGlassTokens(
      isDark = false,
      solidFocusMode = solidFocusMode,
      glassFillTop = if (solidFocusMode) Color.White else Color(0xE0FFFFFF),
      glassFillBottom = if (solidFocusMode) Color.White else Color(0x9CFFFFFF),
      frostedPaper = if (solidFocusMode) Color.White else FrostedLightSurface,
      glassBorderTop = if (solidFocusMode) HairlineLight else Color(0xFFFFFFFF),
      glassBorderBottom = if (solidFocusMode) HairlineLight else Color(0x6694A3B8),
      glassSpecularGlow = if (solidFocusMode) Color.Transparent else Color(0x66FFFFFF),
    )
  }

  CompositionLocalProvider(LocalLiquidGlass provides glassTokens) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = KognisiaTypography,
      shapes = KognisiaShapes,
      content = content,
    )
  }
}
