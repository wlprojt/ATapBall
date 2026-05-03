package com.codepillars.tapball

import android.media.MediaPlayer
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun TapBallGame() {
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var isGameOver by remember { mutableStateOf(false) }

    var ballX by remember { mutableIntStateOf(120) }
    var ballY by remember { mutableIntStateOf(250) }
    var ballSize by remember { mutableIntStateOf(80) }

    val context = LocalContext.current
    val audio = MediaPlayer.create(context, R.raw.click)
    val waudio = MediaPlayer.create(context, R.raw.clk)

    LaunchedEffect(isGameOver) {
        if (!isGameOver) {
            while (timeLeft > 0) {
                delay(1000)
                timeLeft--
            }
            isGameOver = true
        }
    }

    fun moveBall() {
        ballX = Random.nextInt(20, 300)
        ballY = Random.nextInt(150, 500)
        ballSize = Random.nextInt(55, 95)
        audio.start()
    }

    fun restartGame() {
        score = 0
        timeLeft = 30
        isGameOver = false
        moveBall()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF101828),
                        Color(0xFF1D4ED8),
                        Color(0xFF06B6D4)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 20.dp)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Tap The Ball",
                color = Color.White,
                fontSize = 32.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                GameInfoCard(title = "Score", value = score.toString())
                GameInfoCard(title = "Time", value = "${timeLeft}s")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Color.White.copy(alpha = 0.12f),
                        RoundedCornerShape(28.dp)
                    )
            ) {
                if (!isGameOver) {
                    val animatedSize by animateDpAsState(
                        targetValue = ballSize.dp,
                        label = "ballSize"
                    )

                    Box(
                        modifier = Modifier
                            .offset(ballX.dp, ballY.dp)
                            .size(animatedSize)
                            .shadow(16.dp, CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        Color(0xFFFFF176),
                                        Color(0xFFFF9800),
                                        Color(0xFFE65100)
                                    )
                                ),
                                CircleShape
                            )
                            .clickable {
                                score++
                                moveBall()
                            }
                    )
                } else {
                    waudio.start()
                    GameOverView(
                        score = score,
                        onRestart = { restartGame() }
                    )
                }
            }
        }
    }
}

@Composable
fun GameInfoCard(title: String, value: String) {
    Column(
        modifier = Modifier
            .width(150.dp)
            .background(
                Color.White.copy(alpha = 0.18f),
                RoundedCornerShape(18.dp)
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, color = Color.White.copy(alpha = 0.8f))
        Text(text = value, color = Color.White, fontSize = 26.sp)
    }
}

@Composable
fun GameOverView(score: Int, onRestart: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Game Over", color = Color.White, fontSize = 36.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Text("Your Score: $score", color = Color.White, fontSize = 24.sp)

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onRestart,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = Color(0xFF1D4ED8)
            )
        ) {
            Text("Restart Game", fontSize = 18.sp)
        }
    }
}