package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.LocalLiquidGlass

@Composable
fun LiquidCanvasBackground(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val glass = LocalLiquidGlass.current
  val baseBg = MaterialTheme.colorScheme.background

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(baseBg)
        .drawWithCache {
          val brushes =
            if (!glass.solidFocusMode) {
              if (glass.isDark) {
                listOf(
                  Brush.radialGradient(
                    colors = listOf(Color(0x521D4ED8), Color.Transparent),
                    center = Offset(size.width * 0.14f, size.height * 0.12f),
                    radius = size.maxDimension * 0.60f,
                  ),
                  Brush.radialGradient(
                    colors = listOf(Color(0x420EA5E9), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.24f),
                    radius = size.maxDimension * 0.46f,
                  ),
                  Brush.radialGradient(
                    colors = listOf(Color(0x404F46E5), Color.Transparent),
                    center = Offset(size.width * 0.20f, size.height * 0.72f),
                    radius = size.maxDimension * 0.52f,
                  ),
                  Brush.radialGradient(
                    colors = listOf(Color(0x3610B981), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.88f),
                    radius = size.maxDimension * 0.48f,
                  ),
                )
              } else {
                listOf(
                  Brush.radialGradient(
                    colors = listOf(Color(0x99BAE6FD), Color.Transparent),
                    center = Offset(size.width * 0.10f, size.height * 0.12f),
                    radius = size.maxDimension * 0.62f,
                  ),
                  Brush.radialGradient(
                    colors = listOf(Color(0x8CE0E7FF), Color.Transparent),
                    center = Offset(size.width * 0.90f, size.height * 0.20f),
                    radius = size.maxDimension * 0.52f,
                  ),
                  Brush.radialGradient(
                    colors = listOf(Color(0x66A7F3D0), Color.Transparent),
                    center = Offset(size.width * 0.18f, size.height * 0.78f),
                    radius = size.maxDimension * 0.50f,
                  ),
                  Brush.radialGradient(
                    colors = listOf(Color(0x70DDD6FE), Color.Transparent),
                    center = Offset(size.width * 0.86f, size.height * 0.88f),
                    radius = size.maxDimension * 0.54f,
                  ),
                )
              }
            } else {
              emptyList()
            }
          onDrawBehind {
            brushes.forEach { brush -> drawRect(brush = brush) }
          }
        },
    content = content,
  )
}

@Composable
fun FrostedPaperCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 26.dp,
  contentPadding: PaddingValues = PaddingValues(18.dp),
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val glass = LocalLiquidGlass.current
  val shape = RoundedCornerShape(cornerRadius)
  val fillBrush =
    Brush.verticalGradient(colors = listOf(glass.glassFillTop, glass.glassFillBottom))
  val borderBrush =
    Brush.verticalGradient(colors = listOf(glass.glassBorderTop, glass.glassBorderBottom))

  Surface(
    modifier =
      modifier
        .clip(shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .background(fillBrush)
        .border(width = 1.dp, brush = borderBrush, shape = shape),
    shape = shape,
    color = Color.Transparent,
    tonalElevation = 0.dp,
    shadowElevation = 0.dp,
  ) {
    Column(modifier = Modifier.padding(contentPadding), content = content)
  }
}

@Composable
fun LiquidGlassCapsule(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 999.dp,
  content: @Composable BoxScope.() -> Unit,
) {
  val glass = LocalLiquidGlass.current
  val shape = RoundedCornerShape(cornerRadius)
  val fillBrush =
    Brush.verticalGradient(colors = listOf(glass.glassFillTop, glass.glassFillBottom))
  val borderBrush =
    Brush.verticalGradient(colors = listOf(glass.glassBorderTop, glass.glassBorderBottom))

  Box(
    modifier =
      modifier
        .clip(shape)
        .background(fillBrush)
        .border(1.dp, borderBrush, shape),
    content = content,
  )
}

@Composable
fun LiquidPillButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  icon: ImageVector? = null,
) {
  Button(
    onClick = onClick,
    enabled = enabled,
    modifier = modifier.height(48.dp),
    shape = CircleShape,
    colors =
      ButtonDefaults.buttonColors(
        containerColor = CobaltBright,
        contentColor = Color.White,
        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
      ),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
  ) {
    if (icon != null) {
      Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(8.dp))
    }
    Text(text = text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
  }
}

enum class MainNavTab(
  val route: String,
  val label: String,
  val activeIcon: ImageVector,
  val inactiveIcon: ImageVector,
) {
  BERANDA("beranda", "Beranda", Icons.Filled.Home, Icons.Outlined.Home),
  MATERI("materi", "Materi", Icons.Filled.Book, Icons.Outlined.Book),
  LATIHAN("latihan", "Latihan", Icons.Filled.Tune, Icons.Outlined.Tune),
  TRYOUT("tryout", "Try Out", Icons.Filled.Timer, Icons.Outlined.Timer),
  STATS("stats", "Stats", Icons.Filled.BarChart, Icons.Outlined.BarChart),
  MEDSOS("medsos", "Medsos", Icons.Filled.Forum, Icons.Outlined.Forum),
  AKUN("akun", "Akun", Icons.Filled.Person, Icons.Outlined.Person),
}

@Composable
fun KognisiaTopUtilityBar(
  title: String,
  subtitle: String,
  learningModeBadge: String,
  darkMode: Boolean,
  onOpenSettings: () -> Unit,
  onOpenAi: () -> Unit,
  onToggleDarkMode: () -> Unit,
  onOpenAccount: () -> Unit,
) {
  var menuExpanded by remember { mutableStateOf(false) }

  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .statusBarsPadding()
        .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = subtitle.uppercase(),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
        ) {
          Text(
            text = learningModeBadge,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
          )
        }
      }
      Text(
        text = title,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Box {
      LiquidGlassCapsule {
        IconButton(
          onClick = { menuExpanded = true },
          modifier = Modifier.size(48.dp).testTag("top_menu_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Menu,
            contentDescription = "Menu utama",
            tint = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      DropdownMenu(
        expanded = menuExpanded,
        onDismissRequest = { menuExpanded = false },
        modifier = Modifier.widthIn(min = 230.dp),
      ) {
        DropdownMenuItem(
          text = {
            Column {
              Text("Pengaturan", style = MaterialTheme.typography.titleSmall)
              Text(
                "Mode belajar ($learningModeBadge) & fokus",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          },
          leadingIcon = {
            Icon(
              Icons.Outlined.Settings,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
          },
          onClick = {
            menuExpanded = false
            onOpenSettings()
          },
          modifier = Modifier.testTag("menu_pengaturan"),
        )
        DropdownMenuItem(
          text = {
            Column {
              Text("AI Tutor", style = MaterialTheme.typography.titleSmall)
              Text(
                "Tanya konsep & bedah soal UTBK",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          },
          leadingIcon = {
            Icon(
              Icons.Filled.AutoAwesome,
              contentDescription = null,
              tint = CobaltBright,
            )
          },
          onClick = {
            menuExpanded = false
            onOpenAi()
          },
          modifier = Modifier.testTag("menu_ai"),
        )
        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        DropdownMenuItem(
          text = {
            Text(
              text = if (darkMode) "Pindah ke Mode Terang" else "Pindah ke Mode Gelap",
              style = MaterialTheme.typography.titleSmall,
            )
          },
          leadingIcon = {
            Icon(
              imageVector = if (darkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          },
          onClick = {
            menuExpanded = false
            onToggleDarkMode()
          },
          modifier = Modifier.testTag("menu_theme_toggle"),
        )
        DropdownMenuItem(
          text = {
            Text("Akun", style = MaterialTheme.typography.titleSmall)
          },
          leadingIcon = {
            Icon(
              Icons.Outlined.Person,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          },
          onClick = {
            menuExpanded = false
            onOpenAccount()
          },
          modifier = Modifier.testTag("menu_akun"),
        )
      }
    }
  }
}

@Composable
fun KognisiaBottomBar(
  currentTab: MainNavTab,
  onSelectTab: (MainNavTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 10.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    val wide = maxWidth >= 600.dp
    LiquidGlassCapsule(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .then(if (wide) Modifier else Modifier.horizontalScroll(rememberScrollState()))
            .padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalArrangement = if (wide) Arrangement.SpaceEvenly else Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        MainNavTab.entries.forEach { tab ->
          val selected = tab == currentTab
          val pillColor by
            animateColorAsState(
              targetValue = if (selected) CobaltBright else Color.Transparent,
              label = "pillColor_${tab.route}",
            )
          val contentColor by
            animateColorAsState(
              targetValue =
                if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
              label = "tabContentColor_${tab.route}",
            )

          Column(
            modifier =
              Modifier
                .then(if (wide) Modifier.weight(1f) else Modifier.widthIn(min = 62.dp))
                .height(50.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(pillColor)
                .clickable { onSelectTab(tab) }
                .testTag("nav_tab_${tab.route}")
                .padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
              contentDescription = tab.label,
              tint = contentColor,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.height(2.dp))
            Text(
              text = tab.label,
              style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 10.sp,
                lineHeight = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              ),
              color = contentColor,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
fun AuthWelcomeScreen(
  isLoading: Boolean,
  errorMessage: String?,
  onSignInClick: () -> Unit,
) {
  LiquidCanvasBackground {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
          .padding(horizontal = 24.dp, vertical = 20.dp),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        FrostedPaperCard(
          cornerRadius = 28.dp,
          contentPadding = PaddingValues(0.dp),
        ) {
          Box(modifier = Modifier.fillMaxWidth().height(175.dp)) {
            Image(
              painter = painterResource(id = R.drawable.img_utbk_hero_1797247120782),
              contentDescription = "Ilustrasi Kognisia Liquid Glass",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier =
                Modifier
                  .align(Alignment.BottomStart)
                  .padding(16.dp)
                  .clip(CircleShape)
                  .background(CobaltPrimary.copy(alpha = 0.88f))
                  .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Filled.AutoAwesome,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = "Fundamental → Master UTBK",
                  style = MaterialTheme.typography.labelMedium,
                  color = Color.White,
                )
              }
            }
          }

          Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "Kognisia SNBT",
              style = MaterialTheme.typography.displaySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text =
                "Pilih 4 mode belajar (Adaptif, 4 Ruang, Standar, Complex), asah kemampuan lewat latihan & tryout CBT, diskusi di Medsos, dan tanya Tutor AI kapan saja.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(6.dp))

            if (errorMessage != null) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
              ) {
                Text(
                  text = errorMessage,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.error,
                  modifier = Modifier.padding(12.dp),
                )
              }
            }

            Button(
              onClick = onSignInClick,
              enabled = !isLoading,
              modifier = Modifier.fillMaxWidth().height(52.dp).testTag("google_sign_in_button"),
              shape = CircleShape,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = CobaltBright,
                  contentColor = Color.White,
                ),
            ) {
              if (isLoading) {
                CircularProgressIndicator(
                  modifier = Modifier.size(22.dp),
                  color = Color.White,
                  strokeWidth = 2.dp,
                )
              } else {
                Text(
                  text = "Masuk dengan Google",
                  style = MaterialTheme.typography.titleSmall,
                )
              }
            }
          }
        }
      }
    }
  }
}
