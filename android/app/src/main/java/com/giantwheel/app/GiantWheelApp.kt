package com.giantwheel.app

import androidx.compose.ui.platform.LocalDensity

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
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

private val Purple = Color(0xFF35205F)
private val Background = Color(0xFFF7F3FF)
private val WheelColors = listOf(
    Color(0xFFE94B75),
    Color(0xFFFFB703),
    Color(0xFF06D6A0),
    Color(0xFF118AB2),
    Color(0xFF9B5DE5),
    Color(0xFFF15BB5),
    Color(0xFF70C1B3)
)

private val Prizes = listOf(
    "₹1", "₹50", "₹100", "₹1", "₹50", "₹100", "₹1"
)

@Composable
fun GiantWheelApp() {
    var page by remember { mutableStateOf("login") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    val participants = remember { mutableStateListOf<String>() }
    val history = remember { mutableStateListOf<String>() }

    var selectedWinner by remember { mutableStateOf("") }
    var progress by remember { mutableIntStateOf(0) }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Background
        ) {
            when (page) {
                "login" -> LoginScreen(
                    onLogin = { name, userEmail ->
                        username = name
                        email = userEmail
                        page = "home"
                    }
                )

                "home" -> HomeScreen(
                    username = username,
                    progress = progress,
                    onNavigate = { page = it }
                )

                "wheel" -> WheelPage(
                    onBack = { page = "home" },
                    onWinner = { prize ->
                        selectedWinner = prize
                        history.add(0, prize)
                        page = "winner"
                    }
                )

                "participation" -> ParticipationScreen(
                    participants = participants,
                    progress = progress,
                    onAdd = { name ->
                        participants.add(name)
                        progress = (participants.size * 100).coerceAtMost(1000)
                    },
                    onBack = { page = "home" }
                )

                "winner" -> WinnerScreen(
                    winner = selectedWinner,
                    onContinue = { page = "home" },
                    onSpinAgain = { page = "wheel" }
                )

                "history" -> HistoryScreen(
                    history = history,
                    onBack = { page = "home" }
                )

                "profile" -> ProfileScreen(
                    username = username,
                    email = email,
                    onBack = { page = "home" },
                    onLogout = {
                        username = ""
                        email = ""
                        page = "login"
                    }
                )
            }
        }
    }
}

@Composable
private fun LoginScreen(
    onLogin: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var register by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🎡", fontSize = 65.sp)
        Text(
            "GIANT WHEEL",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Purple
        )
        Text("Spin. Play. Win!", color = Color.Gray)

        Spacer(Modifier.height(35.dp))

        Text(
            if (register) "Create your account" else "Welcome back!",
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Your name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email address") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(15.dp))

        if (error.isNotBlank()) {
            Text(error, color = Color.Red)
        }

        Button(
            onClick = {
                if (name.isBlank() || !email.contains("@")) {
                    error = "Enter your name and a valid email."
                } else {
                    error = ""
                    onLogin(name.trim(), email.trim())
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (register) "REGISTER (DEMO)" else "LOGIN (DEMO)")
        }

        TextButton(
            onClick = {
                register = !register
                error = ""
            }
        ) {
            Text(
                if (register) "Already have an account? Login"
                else "New user? Register"
            )
        }

        Text(
            "Demo login only. No real account is created.",
            color = Color.Gray,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun HomeScreen(
    username: String,
    progress: Int,
    onNavigate: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            "GIANT WHEEL 🎡",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = Purple
        )

        Spacer(Modifier.height(8.dp))

        Text("Hello, $username!", fontSize = 21.sp)
        Text("Welcome to your dashboard.", color = Color.Gray)

        Spacer(Modifier.height(25.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Purple),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("Your progress", color = Color.White)
                Text(
                    "$progress / 1000",
                    color = Color.White,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = progress / 1000f,
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFFFFB703),
                    trackColor = Color.White.copy(alpha = 0.3f)
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    "Demo progress based on added entries.",
                    color = Color.White,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(Modifier.height(25.dp))

        HomeButton("🎡  Open Giant Wheel") {
            onNavigate("wheel")
        }

        HomeButton("👥  Add Participation Entries") {
            onNavigate("participation")
        }

        HomeButton("🏆  Winner and Results") {
            onNavigate("history")
        }

        HomeButton("👤  My Profile") {
            onNavigate("profile")
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "Seven sections • Demo version",
            color = Color.Gray,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun HomeButton(
    title: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(title, modifier = Modifier.padding(7.dp))
    }
}

@Composable
private fun WheelPage(
    onBack: () -> Unit,
    onWinner: (String) -> Unit
) {
    val rotation = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    var spinning by remember { mutableStateOf(false) }
    var spinJob by remember { mutableStateOf<Job?>(null) }

    val section = 360f / 7f

    fun winnerIndex(): Int {
        val angle = ((-rotation.value % 360f) + 360f) % 360f
        return (angle / section).toInt().coerceIn(0, 6)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "GIANT WHEEL",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = Purple
        )

        Text("Spin and try your luck!", color = Color.Gray)

        Spacer(Modifier.height(15.dp))

        Text("▼", fontSize = 30.sp, color = Purple)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f

                rotate(rotation.value) {
                    WheelColors.forEachIndexed { index, color ->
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
                            Color.White,
                            center,
                            end,
                            strokeWidth = 5f
                        )
                    }
                }

                drawCircle(
                    Purple,
                    radius - 3f,
                    style = Stroke(width = 8f)
                )
                drawCircle(Color.White, radius * 0.14f)
                drawCircle(Purple, radius * 0.075f)
            }

            BoxWithConstraints(Modifier.fillMaxSize()) {
                val density = LocalDensity.current.density
                Prizes.forEachIndexed { index, prize ->
                    val angle = Math.toRadians(
                        (index * section + section / 2f - 90f).toDouble()
                    )
                    val x = constraints.maxWidth / density / 2f + constraints.maxWidth / density * 0.32f * cos(angle).toFloat()
                    val y = constraints.maxHeight / density / 2f + constraints.maxHeight / density * 0.32f * sin(angle).toFloat()

                    Text(
                        prize,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.offset(
                            x = (x - 20f).dp,
                            y = (y - 12f).dp
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(15.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                enabled = !spinning,
                onClick = {
                    spinning = true
                    spinJob = scope.launch {
                        try {
                            rotation.animateTo(
                                rotation.value + 2160f + Random.nextInt(0, 360),
                                animationSpec = tween(5000)
                            )
                            onWinner(Prizes[winnerIndex()])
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
                    onWinner(Prizes[winnerIndex()])
                    spinning = false
                }
            ) {
                Text("STOP")
            }
        }

        Spacer(Modifier.height(15.dp))

        TextButton(onClick = onBack) {
            Text("Back to Home")
        }

        Text(
            "Demo wheel. Final results must be verified by the server.",
            color = Color.Gray,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun ParticipationScreen(
    participants: SnapshotStateList<String>,
    progress: Int,
    onAdd: (String) -> Unit,
    onBack: () -> Unit
) {
    var participantName by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            "PARTICIPATION",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Purple
        )

        Text("Add and manage demo entries.")

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = participantName,
            onValueChange = { participantName = it },
            label = { Text("Participant name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = {
                if (participantName.isNotBlank()) {
                    onAdd(participantName.trim())
                    participantName = ""
                    message = "Entry added successfully."
                } else {
                    message = "Please enter a participant name."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("ADD ENTRY")
        }

        Text(message, color = Purple)

        Spacer(Modifier.height(20.dp))

        Text(
            "Progress: $progress / 1000",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        LinearProgressIndicator(
            progress = progress / 1000f,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            "Demo rule: each entry adds 100 progress points. This is not payment verification.",
            color = Color.Gray,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(20.dp))

        Text(
            "Participants (${participants.size})",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

        if (participants.isEmpty()) {
            Text("No participants added yet.")
        } else {
            participants.forEachIndexed { index, name ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        "${index + 1}. $name",
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        TextButton(onClick = onBack) {
            Text("Back to Home")
        }
    }
}

@Composable
private fun WinnerScreen(
    winner: String,
    onContinue: () -> Unit,
    onSpinAgain: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🏆", fontSize = 85.sp)

        Text(
            "CONGRATULATIONS!",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = Purple
        )

        Spacer(Modifier.height(20.dp))

        Text("Your demo result:", color = Color.Gray)

        Text(
            "You won $winner!",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFE94B75)
        )

        Spacer(Modifier.height(30.dp))

        Button(
            onClick = onSpinAgain,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("SPIN AGAIN")
        }

        OutlinedButton(
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("GO TO HOME")
        }

        Text(
            "Demo result only. No real prize is awarded.",
            color = Color.Gray,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun HistoryScreen(
    history: List<String>,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            "SPIN HISTORY",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Purple
        )

        Spacer(Modifier.height(20.dp))

        if (history.isEmpty()) {
            Text("No spin history available. Play the wheel first.")
        } else {
            history.forEachIndexed { index, result ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                ) {
                    Text(
                        "Spin ${history.size - index}: $result",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        TextButton(onClick = onBack) {
            Text("Back to Home")
        }
    }
}

@Composable
private fun ProfileScreen(
    username: String,
    email: String,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("👤", fontSize = 75.sp)

        Text(
            "MY PROFILE",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = Purple
        )

        Spacer(Modifier.height(25.dp))

        Text("Name", color = Color.Gray)
        Text(username, fontSize = 21.sp)

        Spacer(Modifier.height(15.dp))

        Text("Email", color = Color.Gray)
        Text(email, fontSize = 17.sp)

        Spacer(Modifier.height(30.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("LOGOUT")
        }

        TextButton(onClick = onBack) {
            Text("Back to Home")
        }
    }
}


