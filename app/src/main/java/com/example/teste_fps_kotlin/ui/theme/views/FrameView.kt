import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.lerp
import androidx.navigation.NavController

@Composable
fun FrameView(navController: NavController) {
    val coroutineScope = rememberCoroutineScope()
    var running by remember { mutableStateOf(false) }
    var fpsAvg by remember { mutableStateOf(0f) }

    val animationStates = remember {
        List(100) { Animatable(0f) }
    }

    var fpsMeasurementJob by remember { mutableStateOf<Job?>(null) }

    if (running) {
        LaunchedEffect(running) {
            val testDurationMillis = 10000L
            var frameCount = 0L
            var fpsSum = 0f
            var lastFrameTimeNanos = withFrameNanos { it }

            fpsMeasurementJob = launch {
                while (running) {
                    val currentFrameTimeNanos = withFrameNanos { it }

                    val deltaNanos = currentFrameTimeNanos - lastFrameTimeNanos
                    lastFrameTimeNanos = currentFrameTimeNanos

                    for (i in 0..500000) {
                        Math.sqrt(i.toDouble())
                    }

                    val deltaMillis = deltaNanos / 1_000_000f
                    val currentFps = 1000f / deltaMillis

                    fpsSum += currentFps
                    frameCount++

                    fpsAvg = (fpsSum / frameCount)
                }
            }

            delay(testDurationMillis)

            withContext(NonCancellable) {
                running = false
                fpsMeasurementJob?.cancel()
            }
        }
    }

    LaunchedEffect(running) {
        if (running) {
            animationStates.forEach { animatable ->
                launch {
                    animatable.animateTo(
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = keyframes {
                                durationMillis = 1000
                                0.0f at 0
                                1.0f at 500
                                0.0f at 1000
                            },
                            repeatMode = RepeatMode.Restart
                        )
                    )
                }
            }
        } else {
            animationStates.forEach { it.stop() }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(15.dp)
    ) {
        Text(
            text = "FPS: ${fpsAvg.roundToInt()}",
            color = Color.White,
            fontSize = 20.sp,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        Text(
            text = if (running) "Testando..." else "Iniciar Teste FPS",
            color = Color.White,
            modifier = Modifier.clickable(enabled = !running) {
                fpsAvg = 0f
                running = true
            }
        )

        Spacer(Modifier.height(10.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            repeat(10) { rowIndex ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    repeat(10) { colIndex ->
                        val index = rowIndex * 10 + colIndex
                        val animatable = animationStates[index]

                        val animatedColor = lerp(
                            start = Color.Red,
                            stop = Color.Yellow,
                            fraction = animatable.value
                        )

                        Box(
                            modifier = Modifier.padding(1.dp)
                                .size(20.dp)
                                .background(animatedColor)
                        )
                    }
                }
            }
        }
    }
}