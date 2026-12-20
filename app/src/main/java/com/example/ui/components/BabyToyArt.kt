package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.model.ToyKind
import com.example.ui.theme.FredokaFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BabyToyVisual(
    kind: ToyKind,
    tint: Color,
    badgeText: String?,
    toySize: Dp,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.size(toySize), contentAlignment = Alignment.Center) {
        when (kind) {
            ToyKind.PHOTO_DUCK -> PlushStickerToy(
                drawableRes = R.drawable.img_baby_duck_1797794414317,
                contentDesc = stringResource(R.string.cd_baby_duck),
                borderColor = Color(0xFFFFF8E1),
                glowColor = Color(0xFFFFCA28),
                size = toySize,
            )

            ToyKind.PHOTO_BEAR -> PlushStickerToy(
                drawableRes = R.drawable.img_baby_bear_1797794413818,
                contentDesc = stringResource(R.string.cd_baby_bear),
                borderColor = Color(0xFFFFF3E0),
                glowColor = Color(0xFFFF9A62),
                size = toySize,
            )

            ToyKind.PHOTO_CLOUD -> PlushStickerToy(
                drawableRes = R.drawable.img_baby_cloud_1797794415204,
                contentDesc = stringResource(R.string.cd_baby_cloud),
                borderColor = Color(0xFFE3F2FD),
                glowColor = Color(0xFF4FC3F7),
                size = toySize,
            )

            else -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    when (kind) {
                        ToyKind.STAR -> drawSmilingStar(tint)
                        ToyKind.SUN -> drawSmilingSun()
                        ToyKind.HEART -> drawSmilingHeart(tint)
                        ToyKind.BALLOON -> drawToyBalloon(tint)
                        ToyKind.MUSIC_NOTE -> drawMusicNote(tint)
                        ToyKind.RAINBOW -> drawRainbowArch()
                        ToyKind.BUBBLE -> drawSoapBubble(tint)
                        ToyKind.MOON -> drawCrescentMoon(Color(0xFFFFEB84))
                        ToyKind.FLOWER -> drawPinwheelFlower(tint)
                        ToyKind.BOAT -> drawToyBoat(tint)
                        ToyKind.BUTTERFLY -> drawButterfly(tint)
                        ToyKind.SILENT_MOON -> drawSilentMoonBadge()
                        else -> drawSmilingStar(tint)
                    }
                }
            }
        }

        if (!badgeText.isNullOrBlank()) {
            Surface(
                shape = CircleShape,
                color = if (kind == ToyKind.SILENT_MOON) Color(0xFF1E3A5F) else Color.White,
                shadowElevation = 6.dp,
                border = BorderStroke(
                    width = 2.dp,
                    color = if (kind == ToyKind.SILENT_MOON) Color(0xFF4DD0E1) else tint,
                ),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 6.dp, y = 4.dp),
            ) {
                Text(
                    text = badgeText,
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (toySize.value * 0.19f).coerceIn(13f, 26f).sp,
                    color = if (kind == ToyKind.SILENT_MOON) Color.White else Color(0xFF1E293B),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
            }
        }
    }
}

@Composable
private fun PlushStickerToy(
    drawableRes: Int,
    contentDesc: String,
    borderColor: Color,
    glowColor: Color,
    size: Dp,
) {
    Surface(
        shape = CircleShape,
        color = borderColor,
        shadowElevation = 14.dp,
        border = BorderStroke(5.dp, Color.White),
        modifier = Modifier.size(size),
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(drawableRes),
                contentDescription = contentDesc,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
                    .clip(CircleShape),
            )
            // Subtle glossy ring highlight for toybox depth
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = glowColor.copy(alpha = 0.22f),
                    style = Stroke(width = size.toPx() * 0.03f),
                    radius = this.size.minDimension * 0.47f,
                )
            }
        }
    }
}

private fun DrawScope.drawKawaiiFace(center: Offset, faceScale: Float, mouthColor: Color = Color(0xFF4E342E)) {
    val eyeOffsetX = faceScale * 0.22f
    val eyeY = center.y - faceScale * 0.03f
    val eyeRadius = faceScale * 0.075f
    val cheekOffsetX = faceScale * 0.34f
    val cheekY = center.y + faceScale * 0.10f

    // Rosy cheeks
    drawCircle(Color(0xFFFF8A9B).copy(alpha = 0.55f), faceScale * 0.10f, Offset(center.x - cheekOffsetX, cheekY))
    drawCircle(Color(0xFFFF8A9B).copy(alpha = 0.55f), faceScale * 0.10f, Offset(center.x + cheekOffsetX, cheekY))

    // Eyes with sparkle dots
    drawCircle(mouthColor, eyeRadius, Offset(center.x - eyeOffsetX, eyeY))
    drawCircle(mouthColor, eyeRadius, Offset(center.x + eyeOffsetX, eyeY))
    drawCircle(Color.White, eyeRadius * 0.38f, Offset(center.x - eyeOffsetX - eyeRadius * 0.25f, eyeY - eyeRadius * 0.25f))
    drawCircle(Color.White, eyeRadius * 0.38f, Offset(center.x + eyeOffsetX - eyeRadius * 0.25f, eyeY - eyeRadius * 0.25f))

    // Smile arc
    val smilePath = Path().apply {
        moveTo(center.x - faceScale * 0.14f, center.y + faceScale * 0.12f)
        quadraticTo(center.x, center.y + faceScale * 0.26f, center.x + faceScale * 0.14f, center.y + faceScale * 0.12f)
    }
    drawPath(
        path = smilePath,
        color = mouthColor,
        style = Stroke(width = faceScale * 0.055f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawSmilingStar(tint: Color) {
    val c = Offset(size.width / 2f, size.height / 2f)
    val outer = size.minDimension * 0.46f
    val inner = outer * 0.52f
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outer else inner
        val angle = -PI / 2.0 + i * PI / 5.0
        val px = c.x + (r * cos(angle)).toFloat()
        val py = c.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, color = Color.White, style = Stroke(width = size.minDimension * 0.08f, cap = StrokeCap.Round))
    drawPath(
        path = path,
        brush = Brush.radialGradient(listOf(Color(0xFFFFF59D), tint), center = c, radius = outer),
    )
    drawKawaiiFace(Offset(c.x, c.y + size.minDimension * 0.04f), size.minDimension * 0.46f)
}

private fun DrawScope.drawSmilingSun() {
    val c = Offset(size.width / 2f, size.height / 2f)
    val bodyR = size.minDimension * 0.30f
    for (i in 0 until 12) {
        val angle = i * PI / 6.0
        val start = Offset(c.x + (bodyR * 1.10f * cos(angle)).toFloat(), c.y + (bodyR * 1.10f * sin(angle)).toFloat())
        val end = Offset(c.x + (bodyR * 1.48f * cos(angle)).toFloat(), c.y + (bodyR * 1.48f * sin(angle)).toFloat())
        drawLine(Color(0xFFFFB300), start, end, strokeWidth = size.minDimension * 0.08f, cap = StrokeCap.Round)
    }
    drawCircle(Color.White, bodyR + size.minDimension * 0.035f, c)
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB300)), center = Offset(c.x - bodyR * 0.2f, c.y - bodyR * 0.2f), radius = bodyR * 1.2f),
        radius = bodyR,
        center = c,
    )
    drawKawaiiFace(c, bodyR * 1.45f)
}

private fun DrawScope.drawSmilingHeart(tint: Color) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.5f, h * 0.86f)
        cubicTo(w * 0.12f, h * 0.62f, w * 0.04f, h * 0.26f, w * 0.30f, h * 0.18f)
        cubicTo(w * 0.42f, h * 0.14f, w * 0.48f, h * 0.26f, w * 0.5f, h * 0.32f)
        cubicTo(w * 0.52f, h * 0.26f, w * 0.58f, h * 0.14f, w * 0.70f, h * 0.18f)
        cubicTo(w * 0.96f, h * 0.26f, w * 0.88f, h * 0.62f, w * 0.5f, h * 0.86f)
        close()
    }
    drawPath(path, Color.White, style = Stroke(width = w * 0.075f))
    drawPath(
        path = path,
        brush = Brush.linearGradient(listOf(Color(0xFFFF9EBB), tint), Offset(0f, 0f), Offset(w, h)),
    )
    drawCircle(Color.White.copy(alpha = 0.45f), w * 0.06f, Offset(w * 0.30f, h * 0.32f))
    drawKawaiiFace(Offset(w * 0.5f, h * 0.50f), w * 0.46f)
}

private fun DrawScope.drawToyBalloon(tint: Color) {
    val w = size.width
    val h = size.height
    val stringPath = Path().apply {
        moveTo(w * 0.5f, h * 0.70f)
        cubicTo(w * 0.42f, h * 0.80f, w * 0.58f, h * 0.88f, w * 0.48f, h * 0.96f)
    }
    drawPath(stringPath, Color.White, style = Stroke(width = w * 0.03f, cap = StrokeCap.Round))
    drawOval(
        color = Color.White,
        topLeft = Offset(w * 0.15f, h * 0.05f),
        size = Size(w * 0.70f, h * 0.68f),
    )
    drawOval(
        brush = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.85f), tint), Offset(w * 0.36f, h * 0.24f), w * 0.52f),
        topLeft = Offset(w * 0.18f, h * 0.08f),
        size = Size(w * 0.64f, h * 0.62f),
    )
    drawKawaiiFace(Offset(w * 0.5f, h * 0.41f), w * 0.42f)
}

private fun DrawScope.drawMusicNote(tint: Color) {
    val w = size.width
    val h = size.height
    // Double eighth note
    drawLine(Color.White, Offset(w * 0.36f, h * 0.24f), Offset(w * 0.36f, h * 0.72f), w * 0.13f, StrokeCap.Round)
    drawLine(Color.White, Offset(w * 0.74f, h * 0.16f), Offset(w * 0.74f, h * 0.64f), w * 0.13f, StrokeCap.Round)
    drawLine(Color.White, Offset(w * 0.35f, h * 0.24f), Offset(w * 0.75f, h * 0.16f), w * 0.14f, StrokeCap.Round)

    drawLine(tint, Offset(w * 0.36f, h * 0.24f), Offset(w * 0.36f, h * 0.72f), w * 0.08f, StrokeCap.Round)
    drawLine(tint, Offset(w * 0.74f, h * 0.16f), Offset(w * 0.74f, h * 0.64f), w * 0.08f, StrokeCap.Round)
    drawLine(tint, Offset(w * 0.35f, h * 0.24f), Offset(w * 0.75f, h * 0.16f), w * 0.09f, StrokeCap.Round)

    drawCircle(Color.White, w * 0.16f, Offset(w * 0.26f, h * 0.73f))
    drawCircle(tint, w * 0.13f, Offset(w * 0.26f, h * 0.73f))
    drawCircle(Color.White, w * 0.16f, Offset(w * 0.64f, h * 0.65f))
    drawCircle(tint, w * 0.13f, Offset(w * 0.64f, h * 0.65f))
}

private fun DrawScope.drawRainbowArch() {
    val w = size.width
    val h = size.height
    val colors = listOf(Color(0xFFFF6B8A), Color(0xFFFFB74D), Color(0xFFFFEE58), Color(0xFF4DD0A3), Color(0xFF64B5F6))
    val strokeW = w * 0.082f
    colors.forEachIndexed { idx, c ->
        val inset = w * 0.08f + idx * (strokeW * 0.88f)
        drawArc(
            color = c,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(inset, h * 0.20f + idx * (strokeW * 0.88f)),
            size = Size(w - inset * 2f, h * 0.88f - idx * (strokeW * 1.4f)),
            style = Stroke(width = strokeW, cap = StrokeCap.Round),
        )
    }
    // Fluffy white end clouds
    drawCircle(Color.White, w * 0.13f, Offset(w * 0.18f, h * 0.68f))
    drawCircle(Color.White, w * 0.10f, Offset(w * 0.11f, h * 0.71f))
    drawCircle(Color.White, w * 0.13f, Offset(w * 0.82f, h * 0.68f))
    drawCircle(Color.White, w * 0.10f, Offset(w * 0.89f, h * 0.71f))
}

private fun DrawScope.drawSoapBubble(tint: Color) {
    val c = Offset(size.width / 2f, size.height / 2f)
    val r = size.minDimension * 0.42f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.20f), tint.copy(alpha = 0.28f), Color.White.copy(alpha = 0.78f)),
            center = Offset(c.x - r * 0.25f, c.y - r * 0.25f),
            radius = r * 1.3f,
        ),
        radius = r,
        center = c,
    )
    drawCircle(Color.White.copy(alpha = 0.85f), r, c, style = Stroke(width = size.minDimension * 0.032f))
    drawOval(
        color = Color.White.copy(alpha = 0.85f),
        topLeft = Offset(c.x - r * 0.56f, c.y - r * 0.60f),
        size = Size(r * 0.42f, r * 0.24f),
    )
    drawCircle(Color(0xFFFF80AB).copy(alpha = 0.55f), r * 0.09f, Offset(c.x + r * 0.42f, c.y + r * 0.36f))
}

private fun DrawScope.drawCrescentMoon(color: Color) {
    val c = Offset(size.width / 2f, size.height / 2f)
    val r = size.minDimension * 0.40f
    drawCircle(Color.White.copy(alpha = 0.30f), r * 1.15f, c)
    drawCircle(color, r, c)
    // Inner cutout simulated with warm twilight accent
    drawCircle(Color(0xFF4A5BA8).copy(alpha = 0.88f), r * 0.82f, Offset(c.x + r * 0.34f, c.y - r * 0.14f))
    drawCircle(Color(0xFFFFF59D), size.minDimension * 0.06f, Offset(c.x + r * 0.52f, c.y - r * 0.48f))
    drawCircle(Color(0xFFFFF59D), size.minDimension * 0.04f, Offset(c.x + r * 0.72f, c.y - r * 0.18f))
}

private fun DrawScope.drawPinwheelFlower(tint: Color) {
    val c = Offset(size.width / 2f, size.height / 2f)
    val petalR = size.minDimension * 0.19f
    val dist = size.minDimension * 0.24f
    for (i in 0 until 6) {
        val angle = i * PI / 3.0
        val pc = Offset(c.x + (dist * cos(angle)).toFloat(), c.y + (dist * sin(angle)).toFloat())
        drawCircle(Color.White, petalR + 3f, pc)
        drawCircle(if (i % 2 == 0) tint else tint.copy(alpha = 0.78f), petalR, pc)
    }
    drawCircle(Color.White, size.minDimension * 0.21f, c)
    drawCircle(Color(0xFFFFD54F), size.minDimension * 0.18f, c)
    drawKawaiiFace(c, size.minDimension * 0.32f)
}

private fun DrawScope.drawToyBoat(tint: Color) {
    val w = size.width
    val h = size.height
    // Sail
    val sail = Path().apply {
        moveTo(w * 0.48f, h * 0.16f)
        lineTo(w * 0.80f, h * 0.56f)
        lineTo(w * 0.48f, h * 0.56f)
        close()
    }
    drawPath(sail, Color.White)
    val pennant = Path().apply {
        moveTo(w * 0.48f, h * 0.16f)
        lineTo(w * 0.24f, h * 0.28f)
        lineTo(w * 0.48f, h * 0.34f)
        close()
    }
    drawPath(pennant, Color(0xFFFFCA28))
    // Mast
    drawLine(Color(0xFF795548), Offset(w * 0.48f, h * 0.16f), Offset(w * 0.48f, h * 0.62f), w * 0.055f, StrokeCap.Round)
    // Hull
    val hull = Path().apply {
        moveTo(w * 0.14f, h * 0.58f)
        lineTo(w * 0.86f, h * 0.58f)
        lineTo(w * 0.72f, h * 0.82f)
        lineTo(w * 0.28f, h * 0.82f)
        close()
    }
    drawPath(hull, Color.White, style = Stroke(width = w * 0.06f))
    drawPath(hull, tint)
    drawCircle(Color.White, w * 0.055f, Offset(w * 0.38f, h * 0.69f))
    drawCircle(Color.White, w * 0.055f, Offset(w * 0.62f, h * 0.69f))
}

private fun DrawScope.drawButterfly(tint: Color) {
    val w = size.width
    val h = size.height
    val wingColor = tint
    val accent = Color(0xFFFFEE58)
    drawCircle(Color.White, w * 0.22f, Offset(w * 0.28f, h * 0.34f))
    drawCircle(Color.White, w * 0.22f, Offset(w * 0.72f, h * 0.34f))
    drawCircle(wingColor, w * 0.19f, Offset(w * 0.28f, h * 0.34f))
    drawCircle(wingColor, w * 0.19f, Offset(w * 0.72f, h * 0.34f))
    drawCircle(accent, w * 0.08f, Offset(w * 0.26f, h * 0.32f))
    drawCircle(accent, w * 0.08f, Offset(w * 0.74f, h * 0.32f))

    drawCircle(Color.White, w * 0.17f, Offset(w * 0.32f, h * 0.62f))
    drawCircle(Color.White, w * 0.17f, Offset(w * 0.68f, h * 0.62f))
    drawCircle(wingColor.copy(alpha = 0.82f), w * 0.14f, Offset(w * 0.32f, h * 0.62f))
    drawCircle(wingColor.copy(alpha = 0.82f), w * 0.14f, Offset(w * 0.68f, h * 0.62f))

    drawRoundRect(
        color = Color(0xFF4E342E),
        topLeft = Offset(w * 0.44f, h * 0.24f),
        size = Size(w * 0.12f, h * 0.50f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
    )
}

private fun DrawScope.drawSilentMoonBadge() {
    val c = Offset(size.width / 2f, size.height / 2f)
    val r = size.minDimension * 0.44f
    drawCircle(Color(0xFF26C6DA).copy(alpha = 0.26f), r * 1.12f, c)
    drawCircle(Color.White, r, c)
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF2C4D75), Color(0xFF1A2A4A)), center = c, radius = r),
        radius = r * 0.90f,
        center = c,
    )
    // Friendly quiet crescent
    val moonC = Offset(c.x - r * 0.04f, c.y)
    drawCircle(Color(0xFFFFF59D), r * 0.44f, moonC)
    drawCircle(Color(0xFF233A5E), r * 0.35f, Offset(moonC.x + r * 0.19f, moonC.y - r * 0.09f))
    // Tiny muted slash indicator dot
    drawLine(
        color = Color(0xFF4DD0E1),
        start = Offset(c.x - r * 0.50f, c.y - r * 0.50f),
        end = Offset(c.x + r * 0.50f, c.y + r * 0.50f),
        strokeWidth = size.minDimension * 0.055f,
        cap = StrokeCap.Round,
    )
}
