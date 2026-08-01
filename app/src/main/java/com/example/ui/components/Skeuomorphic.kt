package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun Modifier.skeuomorphicShadow(
    lightColor: Color = Color(0xB3FFFFFF),
    darkColor: Color = Color(0x66B4AAA0),
    shadowRadius: Dp = 12.dp,
    offsetX: Dp = 6.dp,
    offsetY: Dp = 6.dp,
    shapeRadius: Dp = 24.dp
) = this.drawBehind {
    val canvas = drawContext.canvas
    val paintDark = Paint().apply {
        color = Color.Transparent
        asFrameworkPaint().apply {
            setShadowLayer(
                shadowRadius.toPx(),
                offsetX.toPx(),
                offsetY.toPx(),
                darkColor.toArgb()
            )
        }
    }
    val paintLight = Paint().apply {
        color = Color.Transparent
        asFrameworkPaint().apply {
            setShadowLayer(
                shadowRadius.toPx(),
                -offsetX.toPx(),
                -offsetY.toPx(),
                lightColor.toArgb()
            )
        }
    }
    
    val rect = size
    
    // Draw shadows
    canvas.drawRoundRect(
        0f, 0f, rect.width, rect.height, shapeRadius.toPx(), shapeRadius.toPx(), paintDark
    )
    canvas.drawRoundRect(
        0f, 0f, rect.width, rect.height, shapeRadius.toPx(), shapeRadius.toPx(), paintLight
    )
}.clip(RoundedCornerShape(shapeRadius))

fun Modifier.skeuomorphicInnerShadow(
    lightColor: Color = Color(0xB3FFFFFF),
    darkColor: Color = Color(0x66B4AAA0),
    shadowRadius: Dp = 6.dp,
    offsetX: Dp = 3.dp,
    offsetY: Dp = 3.dp,
    shapeRadius: Dp = 24.dp
) = this.drawBehind {
    val canvas = drawContext.canvas
    
    // To draw an inner shadow, we stroke the border with a shadow layer, then clip to the bounds
    val shadowStrokeWidth = shadowRadius.toPx()
    val paintDark = Paint().apply {
        color = Color.Transparent
        style = PaintingStyle.Stroke
        strokeWidth = shadowStrokeWidth
        asFrameworkPaint().apply {
            setShadowLayer(
                shadowRadius.toPx(),
                offsetX.toPx(),
                offsetY.toPx(),
                darkColor.toArgb()
            )
        }
    }
    val paintLight = Paint().apply {
        color = Color.Transparent
        style = PaintingStyle.Stroke
        strokeWidth = shadowStrokeWidth
        asFrameworkPaint().apply {
            setShadowLayer(
                shadowRadius.toPx(),
                -offsetX.toPx(),
                -offsetY.toPx(),
                lightColor.toArgb()
            )
        }
    }
    
    val rect = size
    
    clipRect(0f, 0f, rect.width, rect.height) {
        // Draw stroked rounded rects slightly outside the clip area
        canvas.drawRoundRect(
            -shadowStrokeWidth/2, -shadowStrokeWidth/2, rect.width + shadowStrokeWidth/2, rect.height + shadowStrokeWidth/2,
            shapeRadius.toPx(), shapeRadius.toPx(), paintDark
        )
        canvas.drawRoundRect(
            -shadowStrokeWidth/2, -shadowStrokeWidth/2, rect.width + shadowStrokeWidth/2, rect.height + shadowStrokeWidth/2,
            shapeRadius.toPx(), shapeRadius.toPx(), paintLight
        )
    }
}.clip(RoundedCornerShape(shapeRadius))

fun Modifier.leatherTag(
    color: Color = Color(0xFFC97A54),
    borderColor: Color = Color(0xFF3B322C).copy(alpha = 0.3f),
    shapeRadius: Dp = 24.dp
) = this
    .background(color, RoundedCornerShape(shapeRadius))
    .border(1.dp, borderColor, RoundedCornerShape(shapeRadius)) // compose doesn't support dashed border natively without custom draw, keeping solid for simplicity

fun Modifier.linenTexture() = this.drawBehind {
    val dotColor = Color(0xFF000000).copy(alpha = 0.02f)
    val dotSize = 1.dp.toPx()
    val spacing = 4.dp.toPx()
    var x = 0f
    while (x < size.width) {
        var y = 0f
        while (y < size.height) {
            drawCircle(color = dotColor, radius = dotSize, center = Offset(x, y))
            y += spacing
        }
        x += spacing
    }
}

fun Modifier.paperCorner(cornerRadius: Dp = 16.dp) = this.drawWithContent {
    drawContent()
    val cornerSize = cornerRadius.toPx()
    val path = Path().apply {
        moveTo(size.width - cornerSize, size.height)
        lineTo(size.width, size.height)
        lineTo(size.width, size.height - cornerSize)
        close()
    }
    drawPath(path, color = Color.Black.copy(alpha = 0.05f))
}

fun Modifier.stitchedBorder(
    color: Color = Color(0xFF3B322C).copy(alpha = 0.3f),
    width: Dp = 1.dp,
    shapeRadius: Dp = 8.dp
) = this
    .padding(2.dp)
    .border(width, color, RoundedCornerShape(shapeRadius))
    .padding(2.dp)
