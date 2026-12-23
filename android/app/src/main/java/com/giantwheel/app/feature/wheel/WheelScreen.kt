package com.giantwheel.app.feature.wheel

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun WheelScreen() {

    val colors = listOf(
        Color(0xFFE94B75),
        Color(0xFFFFB703),
        Color(0xFF06D6A0),
        Color(0xFF118AB2),
        Color(0xFF9B5DE5),
        Color(0xFFF15BB5),
        Color(0xFF70C1B3)
    )

    val prizes = listOf(
        "₹1", "₹50", "₹100",
        "₹1", "₹50", "₹100", "₹1"
    )

    val section = 360f / 7f
    val rotation = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    var spinning by remember { mutableStateOf(false) }
    var winner by remember { mutableStateOf("Ready to spin?") }
    var showWinnerDialog by remember { mutableStateOf(false) }
    var spinJob by remember { mutableStateOf<Job?>(null) }

    fun getWinnerIndex(): Int {
        val angle = ((-rotation.value % 360f) + 360f) % 360f
        return (angle / section).toInt().coerceIn(0, 6)
    }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFFF7F3FF)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Text(
                    "GIANT WHEEL",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF35205F)
                )

                Text(
                    "Spin. Play. Win!",
                    color = Color.Gray
                )

                Spacer(Modifier.height(15.dp))

                Text(
                    "▼",
                    fontSize = 30.sp,
                    color = Color(0xFF35205F)
                )

                Box(
                    modifier = Modifier.size(320.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Canvas(modifier = Modifier.fillMaxSize()) {

                        val center = Offset(
                            size.width / 2f,
                            size.height / 2f
                        )

                        val radius = size.minDimension / 2f

                        rotate(rotation.value) {

                            colors.forEachIndexed { index, color ->
                                drawArc(
                                    color = color,
                                    startAngle = index * section - 90f,
                                    sweepAngle = section,
                                    useCenter = true
                                )
                            }

                            for (index in 0 until 7) {

                                val angle = Math.toRadians(
                                    (index * section - 90f).toDouble()
                                )

                                val end = Offset(
                                    center.x + radius * cos(angle).toFloat(),
                                    center.y + radius * sin(angle).toFloat()
                                )

                                drawLine(
                                    color = Color.White,
                                    start = center,
                                    end = end,
                                    strokeWidth = 5f
                                )
                            }
                        }

                        drawCircle(
                            color = Color(0xFF35205F),
                            radius = radius - 3f,
                            style = Stroke(width = 8f)
                        )

                        drawCircle(
                            color = Color.White,
                            radius = radius * 0.14f
                        )

                        drawCircle(
                            color = Color(0xFF35205F),
                            radius = radius * 0.075f
                        )
                    }

                    Box(modifier = Modifier.fillMaxSize()) {

                        prizes.forEachIndexed { index, prize ->

                            val angle = Math.toRadians(
                                (index * section + section / 2f - 90f).toDouble()
                            )

                            val x = 160f + 105f * cos(angle).toFloat()
                            val y = 160f + 105f * sin(angle).toFloat()

                            Text(
                                text = prize,
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.offset(
                                    x = (x - 15f).dp,
                                    y = (y - 12f).dp
                                )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(25.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Button(
                        enabled = !spinning,
                        onClick = {
                            showWinnerDialog = false
                            spinning = true
                            winner = "Spinning..."

                            spinJob = scope.launch {
                                try {
                                    rotation.animateTo(
                                        rotation.value +
                                            2160f +
                                            Random.nextInt(0, 360),
                                        animationSpec = tween(5000)
                                    )

                                    val index = getWinnerIndex()
                                    winner = "You won ${prizes[index]}!"
                                    showWinnerDialog = true

                                } finally {
                                    spinning = false
                                }
                            }
                        }
                    ) {
                        Text("SPIN NOW")
                    }

                    Button(
                        enabled = spinning,
                        onClick = {
                            spinJob?.cancel()
                            val index = getWinnerIndex()
                            winner = "You won ${prizes[index]}!"
                            showWinnerDialog = true
                            spinning = false
                        }
                    ) {
                        Text("STOP")
                    }
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    winner,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF35205F)
                )

                Text(
                    "7 Sections | Demo Version",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        }
    }

    if (showWinnerDialog) {
        AlertDialog(
            onDismissRequest = {
                showWinnerDialog = false
            },
            title = {
                Text("Congratulations!")
            },
            text = {
                Text(winner)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWinnerDialog = false
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}
