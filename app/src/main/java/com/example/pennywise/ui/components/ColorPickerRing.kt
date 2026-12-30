package com.example.pennywise.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ColorPickerRing(
    modifier: Modifier = Modifier,
    onColorSelected: (Color) -> Unit
) {
    val colors = listOf(
        Color.Red, Color.Magenta, Color.Blue, Color.Cyan,
        Color.Green, Color.Yellow, Color.Red
    )
    
    var currentAngle by remember { mutableStateOf(0f) }
    
    fun angleToColor(angle: Float): Color {
        val normalizedAngle = ((angle % 360) + 360) % 360
        val fraction = normalizedAngle / 360f
        val colorIndex = (fraction * (colors.size - 1)).toInt()
        val nextIndex = (colorIndex + 1).coerceAtMost(colors.size - 1)
        val remainder = (fraction * (colors.size - 1)) - colorIndex
        
        val c1 = colors[colorIndex]
        val c2 = colors[nextIndex]
        
        return Color(
            red = c1.red + (c2.red - c1.red) * remainder,
            green = c1.green + (c2.green - c1.green) * remainder,
            blue = c1.blue + (c2.blue - c1.blue) * remainder,
            alpha = 1f
        )
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(16.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val dx = offset.x - center.x
                        val dy = offset.y - center.y
                        var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                        if (angle < 0) angle += 360f
                        currentAngle = angle
                        onColorSelected(angleToColor(angle))
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val dx = change.position.x - center.x
                        val dy = change.position.y - center.y
                        var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                        if (angle < 0) angle += 360f
                        currentAngle = angle
                        onColorSelected(angleToColor(angle))
                    }
                }
        ) {
            val strokeWidth = 30.dp.toPx()
            val radius = (size.minDimension - strokeWidth) / 2
            
            drawCircle(
                brush = androidx.compose.ui.graphics.Brush.sweepGradient(colors = colors),
                radius = radius,
                style = Stroke(width = strokeWidth)
            )
            
            val angleRad = Math.toRadians(currentAngle.toDouble())
            val knobX = center.x + radius * cos(angleRad).toFloat()
            val knobY = center.y + radius * sin(angleRad).toFloat()
            
            drawCircle(
                color = Color.White,
                radius = strokeWidth / 2,
                center = Offset(knobX, knobY)
            )
            drawCircle(
                color = Color.Black,
                radius = strokeWidth / 2,
                center = Offset(knobX, knobY),
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}