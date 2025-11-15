package com.example.galaxyquestdemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.galaxyquestdemo.ui.theme.GalaxyQuestDemoTheme
import kotlinx.coroutines.delay
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GalaxyQuestDemoTheme {
                FlappyBallGame()
            }
        }
    }
}

@Composable
fun FlappyBallGame() {
    var screen by remember { mutableStateOf("menu") }

    when (screen) {
        "menu" -> StartScreen(onStart = { screen = "game" })
        "game" -> GameScreen(onGameOver = { screen = "gameover" })
        "gameover" -> GameOverScreen(
            onRestart = { screen = "game" },
            onMenu = { screen = "menu" }
        )
    }
}

@Composable
fun StartScreen(onStart: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF020B38)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "⭐ FLAPPY BALL ⭐",
                color = Color.White,
                style = MaterialTheme.typography.headlineLarge
            )
            Spacer(modifier = Modifier.height(40.dp))
            Button(onClick = onStart) {
                Text("INICIAR JUEGO")
            }
        }
    }
}

@Composable
fun GameScreen(onGameOver: () -> Unit) {
    val gravity = 2f
    val jumpForce = -30f
    val obstacleSpeed = 6f
    val obstacleWidth = 120f
    val gapHeight = 300f

    var ballY by remember { mutableStateOf(800f) }
    var ballVelocity by remember { mutableStateOf(0f) }

    var obstacles by remember {
        mutableStateOf(
            listOf(
                createObstacle(1200f, gapHeight),
                createObstacle(1700f, gapHeight)
            )
        )
    }

    // Estrellas lentas
    data class Star(var pos: Offset, var radius: Float, var alpha: Float, var deltaAlpha: Float)
    var stars by remember {
        mutableStateOf(
            List(150) {
                Star(
                    pos = Offset(Random.nextFloat() * 1080, Random.nextFloat() * 1920),
                    radius = Random.nextFloat() * 3 + 1,
                    alpha = Random.nextFloat(),
                    deltaAlpha = (Random.nextFloat() * 0.01f + 0.005f) * if (Random.nextBoolean()) 1 else -1
                )
            }
        )
    }

    var gameRunning by remember { mutableStateOf(true) }

    LaunchedEffect(gameRunning) {
        while (gameRunning) {
            delay(16)

            // Gravedad y movimiento de bola
            ballVelocity += gravity
            ballY += ballVelocity

            // Movimiento obstáculos
            obstacles = obstacles.map { it.copy(x = it.x - obstacleSpeed) }
            if (obstacles.first().x < -obstacleWidth) {
                obstacles = obstacles.drop(1) + createObstacle(1300f, gapHeight)
            }

            // Colisiones
            if (ballY <= 0f || ballY >= 1800f || checkCollision(ballY, obstacles, gapHeight, obstacleWidth)) {
                gameRunning = false
                onGameOver()
            }

            // Movimiento estrellas lento y parpadeo
            stars = stars.map {
                var newAlpha = it.alpha + it.deltaAlpha
                if (newAlpha > 1f) { newAlpha = 1f; it.deltaAlpha = -it.deltaAlpha }
                if (newAlpha < 0f) { newAlpha = 0f; it.deltaAlpha = -it.deltaAlpha }
                var newY = it.pos.y + 0.5f // estrellas más lentas
                if (newY > 1920f) newY = 0f
                Star(pos = Offset(it.pos.x, newY), radius = it.radius, alpha = newAlpha, deltaAlpha = it.deltaAlpha)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { ballVelocity = jumpForce } // Salto al tocar
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val ballX = canvasWidth / 2
            val ballRadius = 40f

            // Dibujar estrellas con parpadeo
            stars.forEach {
                drawCircle(Color.White.copy(alpha = it.alpha), radius = it.radius, center = it.pos)
            }

            // Dibujar bola
            drawCircle(Color.Cyan, radius = ballRadius, center = Offset(ballX, ballY))

            // Dibujar obstáculos
            obstacles.forEach { obs ->
                drawRect(Color.Magenta, topLeft = Offset(obs.x, 0f), size = Size(obstacleWidth, obs.gapStart))
                drawRect(
                    Color.Magenta,
                    topLeft = Offset(obs.x, obs.gapStart + gapHeight),
                    size = Size(obstacleWidth, canvasHeight - (obs.gapStart + gapHeight))
                )
            }
        }
    }
}

fun createObstacle(startX: Float, gapHeight: Float): Obstacle {
    val gapStart = Random.nextInt(200, 1200)
    return Obstacle(startX, gapStart.toFloat())
}

fun checkCollision(ballY: Float, obstacles: List<Obstacle>, gapHeight: Float, obstacleWidth: Float): Boolean {
    val ballX = 540f
    obstacles.forEach { obs ->
        if (ballX in obs.x..(obs.x + obstacleWidth)) {
            if (ballY < obs.gapStart || ballY > obs.gapStart + gapHeight) return true
        }
    }
    return false
}

data class Obstacle(val x: Float, val gapStart: Float)

@Composable
fun GameOverScreen(onRestart: () -> Unit, onMenu: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A001E)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "💀 GAME OVER 💀",
                color = Color.White,
                style = MaterialTheme.typography.headlineLarge
            )
            Spacer(modifier = Modifier.height(40.dp))
            Button(onClick = onRestart) { Text("REINICIAR") }
            Spacer(modifier = Modifier.height(20.dp))
            Button(onClick = onMenu) { Text("VOLVER AL MENÚ") }
        }
    }
}
