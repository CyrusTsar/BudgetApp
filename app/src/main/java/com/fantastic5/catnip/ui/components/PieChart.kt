package com.fantastic5.catnip.ui.components

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fantastic5.catnip.data.model.PieChartInput
import kotlin.math.PI
import kotlin.math.atan2

@Composable
fun PieChart(
    modifier: Modifier = Modifier,
    radius: Float = 250f,
    innerRadius: Float = 120f,
    input: List<PieChartInput>,
    centerText: String = ""
) {

    var circleCenter by remember {
        mutableStateOf(Offset.Zero)
    }

    var inputList by remember(input) {
        mutableStateOf(input)
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {

        Canvas(
            modifier = Modifier
                .matchParentSize()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->

                        val tapAngle = (
                                -atan2(
                                    x = circleCenter.y - offset.y,
                                    y = circleCenter.x - offset.x
                                ) * (180f / PI).toFloat() - 90f
                                ).mod(360f)

                        val totalValue = inputList.sumOf {
                            it.value.toDouble()
                        }.toFloat()

                        val anglePerValue = 360f / totalValue

                        var currentAngle = 0f

                        inputList.forEach { slice ->

                            currentAngle += slice.value * anglePerValue

                            if (tapAngle < currentAngle) {

                                inputList = inputList.map {
                                    if (it.description == slice.description) {
                                        it.copy(isTapped = !it.isTapped)
                                    } else {
                                        it.copy(isTapped = false)
                                    }
                                }

                                return@detectTapGestures
                            }
                        }
                    }
                }
        ) {

            val width = size.width
            val height = size.height

            circleCenter = Offset(
                width / 2f,
                height / 2f
            )

            val totalValue = inputList.sumOf {
                it.value.toDouble()
            }.toFloat()

            val anglePerValue = 360f / totalValue

            var startAngle = 0f

            inputList.forEach { slice ->

                val sweepAngle = slice.value * anglePerValue

                scale(
                    scaleX = if (slice.isTapped) 1.05f else 1f,
                    scaleY = if (slice.isTapped) 1.05f else 1f
                ) {

                    drawArc(
                        color = slice.color,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = true,
                        size = Size(
                            radius * 2,
                            radius * 2
                        ),
                        topLeft = Offset(
                            (width - radius * 2) / 2f,
                            (height - radius * 2) / 2f
                        )
                    )
                }

                val percentage =
                    ((slice.value / totalValue) * 100f).toInt()

                if (percentage > 3) {

                    val angle =
                        startAngle + sweepAngle / 2f

                    val x =
                        circleCenter.x +
                                (radius * 0.65f) *
                                kotlin.math.cos(
                                    Math.toRadians(angle.toDouble())
                                ).toFloat()

                    val y =
                        circleCenter.y +
                                (radius * 0.65f) *
                                kotlin.math.sin(
                                    Math.toRadians(angle.toDouble())
                                ).toFloat()

                    drawContext.canvas.nativeCanvas.drawText(
                        "$percentage%",
                        x,
                        y,
                        Paint().apply {
                            textSize = 32f
                            textAlign = Paint.Align.CENTER
                            color = Color.White.toArgb()
                            isFakeBoldText = true
                        }
                    )
                }

                startAngle += sweepAngle
            }

            drawCircle(
                color = Color.White,
                radius = innerRadius,
                center = circleCenter
            )
        }

        Text(
            text = centerText,
            modifier = Modifier.width(120.dp),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}