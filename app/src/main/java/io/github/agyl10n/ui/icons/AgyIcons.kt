package io.github.agyl10n.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SunIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier = modifier.size(size)) {
        val sw = this.size.minDimension * 0.085f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = this.size.minDimension * 0.21f
        drawCircle(color = color, radius = r, center = Offset(cx, cy), style = stroke)
        val inner = this.size.minDimension * 0.34f
        val outer = this.size.minDimension * 0.44f
        for (i in 0 until 8) {
            val angle = i * (PI / 4.0)
            val sx = cx + (cos(angle) * inner).toFloat()
            val sy = cy + (sin(angle) * inner).toFloat()
            val ex = cx + (cos(angle) * outer).toFloat()
            val ey = cy + (sin(angle) * outer).toFloat()
            drawLine(color, Offset(sx, sy), Offset(ex, ey), strokeWidth = sw, cap = StrokeCap.Round)
        }
    }
}

@Composable
fun MoonIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.088f
        val path = Path().apply {
            moveTo(w * 0.72f, h * 0.62f)
            cubicTo(w * 0.62f, h * 0.78f, w * 0.38f, h * 0.80f, w * 0.26f, h * 0.64f)
            cubicTo(w * 0.14f, h * 0.48f, w * 0.20f, h * 0.24f, w * 0.40f, h * 0.18f)
            cubicTo(w * 0.36f, h * 0.36f, w * 0.46f, h * 0.56f, w * 0.72f, h * 0.62f)
            close()
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun MoreDotsIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val r = this.size.minDimension * 0.085f
        val dy = this.size.height * 0.24f
        val cy = this.size.height / 2f
        drawCircle(color, r, Offset(cx, cy - dy))
        drawCircle(color, r, Offset(cx, cy))
        drawCircle(color, r, Offset(cx, cy + dy))
    }
}

@Composable
fun CheckIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.11f
        val path = Path().apply {
            moveTo(w * 0.20f, h * 0.52f)
            lineTo(w * 0.41f, h * 0.73f)
            lineTo(w * 0.82f, h * 0.28f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun RefreshIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 19.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.09f
        val pad = w * 0.18f
        drawArc(
            color = color,
            startAngle = -55f,
            sweepAngle = 295f,
            useCenter = false,
            topLeft = Offset(pad, pad),
            size = Size(w - pad * 2f, h - pad * 2f),
            style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        val arrow = Path().apply {
            moveTo(w * 0.67f, h * 0.14f)
            lineTo(w * 0.77f, h * 0.30f)
            lineTo(w * 0.59f, h * 0.32f)
        }
        drawPath(arrow, color, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun LogIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 19.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.09f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(w * 0.20f, h * 0.32f)
            lineTo(w * 0.38f, h * 0.50f)
            lineTo(w * 0.20f, h * 0.68f)
        }
        drawPath(path, color, style = stroke)
        drawLine(color, Offset(w * 0.48f, h * 0.68f), Offset(w * 0.80f, h * 0.68f), sw, StrokeCap.Round)
    }
}

@Composable
fun CodeBranchIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 19.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.09f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val r = this.size.minDimension * 0.095f
        drawCircle(color, r, Offset(w * 0.30f, h * 0.26f), style = stroke)
        drawCircle(color, r, Offset(w * 0.30f, h * 0.74f), style = stroke)
        drawCircle(color, r, Offset(w * 0.72f, h * 0.38f), style = stroke)
        drawLine(color, Offset(w * 0.30f, h * 0.36f), Offset(w * 0.30f, h * 0.64f), sw, StrokeCap.Round)
        val curve = Path().apply {
            moveTo(w * 0.72f, h * 0.48f)
            cubicTo(w * 0.72f, h * 0.66f, w * 0.42f, h * 0.56f, w * 0.30f, h * 0.64f)
        }
        drawPath(curve, color, style = stroke)
    }
}

@Composable
fun InfoIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 19.dp) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val sw = this.size.minDimension * 0.09f
        drawCircle(
            color = color,
            radius = this.size.minDimension * 0.37f,
            center = Offset(cx, cy),
            style = Stroke(width = sw, cap = StrokeCap.Round)
        )
        drawCircle(color, sw * 0.65f, Offset(cx, cy - this.size.height * 0.14f))
        drawLine(
            color,
            Offset(cx, cy - this.size.height * 0.01f),
            Offset(cx, cy + this.size.height * 0.19f),
            strokeWidth = sw,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun GlobeIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 19.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = this.size.minDimension * 0.37f
        val sw = this.size.minDimension * 0.088f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(color, r, Offset(cx, cy), style = stroke)
        drawLine(color, Offset(cx - r, cy), Offset(cx + r, cy), sw, StrokeCap.Round)
        val meridian = Path().apply {
            moveTo(cx, cy - r)
            cubicTo(cx - r * 0.56f, cy - r * 0.35f, cx - r * 0.56f, cy + r * 0.35f, cx, cy + r)
            cubicTo(cx + r * 0.56f, cy + r * 0.35f, cx + r * 0.56f, cy - r * 0.35f, cx, cy - r)
        }
        drawPath(meridian, color, style = stroke)
    }
}
