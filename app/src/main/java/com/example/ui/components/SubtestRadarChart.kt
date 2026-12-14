package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SubtestStatDoc
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.JetBrainsMono
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SubtestRadarChart(
  stats: List<SubtestStatDoc>,
  modifier: Modifier = Modifier,
) {
  if (stats.isEmpty()) return
  val textMeasurer = rememberTextMeasurer()
  val gridColor = MaterialTheme.colorScheme.outlineVariant
  val labelColor = MaterialTheme.colorScheme.onSurface
  val fillColor = CobaltBright.copy(alpha = 0.24f)
  val strokeColor = MaterialTheme.colorScheme.primary
  val nodeInner = MaterialTheme.colorScheme.surface

  val animatedPcts =
    stats.map { stat ->
      val anim by
        animateFloatAsState(
          targetValue = stat.masteryPct.toFloat().coerceIn(0f, 100f),
          animationSpec = spring(dampingRatio = 0.78f, stiffness = 240f),
          label = "radar_${stat.subtestCode}",
        )
      anim
    }

  Box(modifier = modifier.size(280.dp), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val count = stats.size
      val cx = size.width / 2f
      val cy = size.height / 2f
      val maxRadius = (size.minDimension / 2f) * 0.68f

      fun pointAt(index: Int, pct: Float): Offset {
        val angle = -PI / 2.0 + (index * 2.0 * PI) / count
        val r = (pct / 100f) * maxRadius
        return Offset(
          x = cx + (r * cos(angle)).toFloat(),
          y = cy + (r * sin(angle)).toFloat(),
        )
      }

      // Draw concentric rings at 25%, 50%, 75%, 100%
      listOf(25f, 50f, 75f, 100f).forEach { ring ->
        val ringPath = Path()
        for (i in 0 until count) {
          val p = pointAt(i, ring)
          if (i == 0) ringPath.moveTo(p.x, p.y) else ringPath.lineTo(p.x, p.y)
        }
        ringPath.close()
        drawPath(
          path = ringPath,
          color = gridColor,
          style =
            Stroke(
              width = if (ring == 100f) 1.5.dp.toPx() else 1.dp.toPx(),
              pathEffect =
                if (ring < 100f) PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f) else null,
            ),
        )
      }

      // Axes & Labels
      for (i in 0 until count) {
        val edge = pointAt(i, 100f)
        drawLine(
          color = gridColor,
          start = Offset(cx, cy),
          end = edge,
          strokeWidth = 1.dp.toPx(),
        )

        val labelCenter = pointAt(i, 126f)
        val measured =
          textMeasurer.measure(
            text = stats[i].subtestCode,
            style =
              TextStyle(
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = labelColor,
              ),
          )
        drawText(
          textLayoutResult = measured,
          topLeft =
            Offset(
              x = labelCenter.x - measured.size.width / 2f,
              y = labelCenter.y - measured.size.height / 2f,
            ),
        )
      }

      // Data polygon
      val dataPath = Path()
      val vertices = mutableListOf<Offset>()
      for (i in 0 until count) {
        val p = pointAt(i, animatedPcts[i])
        vertices += p
        if (i == 0) dataPath.moveTo(p.x, p.y) else dataPath.lineTo(p.x, p.y)
      }
      dataPath.close()

      drawPath(path = dataPath, color = fillColor)
      drawPath(
        path = dataPath,
        color = strokeColor,
        style = Stroke(width = 2.4.dp.toPx(), join = StrokeJoin.Round),
      )

      // Vertices
      vertices.forEach { v ->
        drawCircle(color = strokeColor, radius = 4.5.dp.toPx(), center = v)
        drawCircle(color = nodeInner, radius = 2.dp.toPx(), center = v)
      }
    }
  }
}
