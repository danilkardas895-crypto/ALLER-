package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SmoothAnalogClock(
    time: Calendar,
    modifier: Modifier = Modifier,
    dialColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
    handColor: Color = MaterialTheme.colorScheme.onSurface,
    accentColor: Color = MaterialTheme.colorScheme.tertiary
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(dialColor),
        contentAlignment = Alignment.Center
    ) {
        // Draw the analog aspects on a Canvas
        Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.width / 2f
            
            // 1. Draw outer soft outline ring
            drawCircle(
                color = borderColor,
                radius = radius,
                style = Stroke(width = 8.dp.toPx())
            )

            // 2. Draw modern ticking markers around the dial (every 30 degrees = 12 indices)
            for (angleDegrees in 0 until 360 step 30) {
                val angleRad = Math.toRadians(angleDegrees.toDouble())
                val isHourMarker = angleDegrees % 90 == 0
                val tickLength = if (isHourMarker) 16.dp.toPx() else 8.dp.toPx()
                val tickWidth = if (isHourMarker) 3.dp.toPx() else 1.5.dp.toPx()
                val tickColor = if (isHourMarker) handColor.copy(alpha = 0.6f) else handColor.copy(alpha = 0.3f)

                val startOffset = Offset(
                    (center.x + (radius - 12.dp.toPx() - tickLength) * cos(angleRad)).toFloat(),
                    (center.y + (radius - 12.dp.toPx() - tickLength) * sin(angleRad)).toFloat()
                )
                val endOffset = Offset(
                    (center.x + (radius - 12.dp.toPx()) * cos(angleRad)).toFloat(),
                    (center.y + (radius - 12.dp.toPx()) * sin(angleRad)).toFloat()
                )
                
                drawLine(
                    color = tickColor,
                    start = startOffset,
                    end = endOffset,
                    strokeWidth = tickWidth,
                    cap = StrokeCap.Round
                )
            }

            // 3. Extract time coordinates
            val hour = time.get(Calendar.HOUR)
            val minute = time.get(Calendar.MINUTE)
            val second = time.get(Calendar.SECOND)
            val millisecond = time.get(Calendar.MILLISECOND)

            // Compute ultra-smooth sweep floating seconds & minutes
            val smoothSecond = second + (millisecond / 1000f)
            val smoothMinute = minute + (smoothSecond / 60f)
            val smoothHour = hour + (smoothMinute / 60f)

            // 4. Draw Hour Hand (Shorter, thicker)
            val hourAngleRad = Math.toRadians((smoothHour * 30 - 90).toDouble())
            val hourHandLength = radius * 0.5f
            val hourEnd = Offset(
                (center.x + hourHandLength * cos(hourAngleRad)).toFloat(),
                (center.y + hourHandLength * sin(hourAngleRad)).toFloat()
            )
            drawLine(
                color = handColor,
                start = center,
                end = hourEnd,
                strokeWidth = 6.dp.toPx(),
                cap = StrokeCap.Round
            )

            // 5. Draw Minute Hand (Longer, medium thickness)
            val minuteAngleRad = Math.toRadians((smoothMinute * 6 - 90).toDouble())
            val minuteHandLength = radius * 0.75f
            val minuteEnd = Offset(
                (center.x + minuteHandLength * cos(minuteAngleRad)).toFloat(),
                (center.y + minuteHandLength * sin(minuteAngleRad)).toFloat()
            )
            drawLine(
                color = handColor.copy(alpha = 0.8f),
                start = center,
                end = minuteEnd,
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )

            // 6. Draw Second Hand (Longest, extremely thin, glowing accent color)
            val secondAngleRad = Math.toRadians((smoothSecond * 6 - 90).toDouble())
            val secondHandLength = radius * 0.85f
            val secondEnd = Offset(
                (center.x + secondHandLength * cos(secondAngleRad)).toFloat(),
                (center.y + secondHandLength * sin(secondAngleRad)).toFloat()
            )
            val tailEnd = Offset(
                (center.x - radius * 0.15f * cos(secondAngleRad)).toFloat(),
                (center.y - radius * 0.15f * sin(secondAngleRad)).toFloat()
            )
            // Draw continuous sweep line
            drawLine(
                color = accentColor,
                start = tailEnd,
                end = secondEnd,
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )

            // 7. Draw decorative pivot pin center cap
            drawCircle(
                color = dialColor,
                radius = 6.dp.toPx()
            )
            drawCircle(
                color = accentColor,
                radius = 4.dp.toPx()
            )
        }
    }
}

@Composable
fun DigitalClockView(
    time: Calendar,
    is24Hour: Boolean,
    modifier: Modifier = Modifier
) {
    val hour = time.get(if (is24Hour) Calendar.HOUR_OF_DAY else Calendar.HOUR)
    val minute = time.get(Calendar.MINUTE)
    val second = time.get(Calendar.SECOND)
    val amPm = if (is24Hour) "" else if (time.get(Calendar.AM_PM) == Calendar.AM) " AM" else " PM"

    val timeString = String.format("%02d:%02d:%02d", hour, minute, second)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "$timeString$amPm",
            fontSize = 42.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 2.sp
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        val dateString = String.format(
            "%ta, %td %tb",
            time.time, time.time, time.time
        ) // e.g. "Sat, 13 Jun"
        
        Text(
            text = dateString,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
            letterSpacing = 1.sp
        )
    }
}
