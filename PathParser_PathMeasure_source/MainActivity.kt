package upv_dap.sep_dic_25.itiid_76136.piu1.pathparserandpathmeasure

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.PathParser

/**
 * PathParser and Segments Demo
 *
 * Uses PathParser to create path from string and
 * PathMeasure to create segments of a Path.
 */

// MainActivity
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                PathMeasureDemoScreen()
            }
        }
    }
}

// Path Data - Tres figuras diferentes
object PathData {
    // Corazón automático mejorado (izquierda superior)
    // Diseño profesional con forma clásica de corazón
    const val HEART_AUTO = "M 160,220 C 160,200 140,180 115,180 C 85,180 60,205 60,235 C 60,275 85,305 160,365 C 235,305 260,275 260,235 C 260,205 235,180 205,180 C 180,180 160,200 160,220 Z"

    // Estrella automática (derecha superior)
    const val STAR_AUTO = "M 450,100 L 470,150 L 525,150 L 480,185 L 500,235 L 450,200 L 400,235 L 420,185 L 375,150 L 430,150 Z"

    // Corazón manual mejorado con slider (centro inferior)
    // Diseño profesional con forma clásica de corazón
    const val HEART_MANUAL = "M 310,520 C 310,500 290,480 265,480 C 235,480 210,505 210,535 C 210,575 235,605 310,665 C 385,605 410,575 410,535 C 410,505 385,480 355,480 C 330,480 310,500 310,520 Z"
}

@Composable
fun PathMeasureDemoScreen() {
    // Progreso manual controlado por el slider
    var targetProgress by remember { mutableFloatStateOf(0f) }

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 300),
        label = "PathProgressAnimation"
    )

    // Progreso automático que se reinicia cada 4 segundos
    var autoProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            // Animar de 0 a 1 en 4 segundos
            androidx.compose.animation.core.animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = tween(durationMillis = 4000, easing = androidx.compose.animation.core.LinearEasing)
            ) { value, _ ->
                autoProgress = value
            }
            // Reiniciar
            autoProgress = 0f
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.Start
    ) {
        // Title
        Text(
            text = "PathParser and Segments",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Description
        Text(
            text = buildAnnotatedString {
                append("Dos figuras ")
                withStyle(style = SpanStyle(color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)) {
                    append("automáticas")
                }
                append(" (cada 4s) y una ")
                withStyle(style = SpanStyle(color = Color(0xFF2196F3), fontWeight = FontWeight.Bold)) {
                    append("manual")
                }
                append(" con slider")
            },
            style = MaterialTheme.typography.bodyMedium,
            lineHeight = 20.sp,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Progress label
        Text(
            text = "Progreso Manual: ${(targetProgress * 100).toInt()}%",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Slider
        Slider(
            value = targetProgress,
            onValueChange = { targetProgress = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFF6200EE),
                activeTrackColor = Color(0xFF6200EE),
                inactiveTrackColor = Color(0xFFE0E0E0)
            )
        )

        // Canvas
        PathMeasureCanvas(
            manualProgress = animatedProgress,
            autoProgress = autoProgress,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}

@Composable
fun PathMeasureCanvas(
    manualProgress: Float,
    autoProgress: Float,
    modifier: Modifier = Modifier
) {
    // Crear paths usando PathParser oficial
    val heartAutoPath = remember {
        val androidPath = PathParser.createPathFromPathData(PathData.HEART_AUTO)
        androidPath.asComposePath()
    }

    val starAutoPath = remember {
        val androidPath = PathParser.createPathFromPathData(PathData.STAR_AUTO)
        androidPath.asComposePath()
    }

    val heartManualPath = remember {
        val androidPath = PathParser.createPathFromPathData(PathData.HEART_MANUAL)
        androidPath.asComposePath()
    }

    val pathMeasure = remember { PathMeasure() }

    Canvas(modifier = modifier) {
        // ========================================
        // FIGURA 1: CORAZÓN AUTOMÁTICO (Izquierda)
        // Color: Rojo con gradiente
        // ========================================
        pathMeasure.setPath(heartAutoPath, forceClosed = false)
        val heartLength = pathMeasure.length
        val heartStopLength = heartLength * autoProgress

        if (heartLength > 0f && autoProgress > 0f) {
            val heartSegment = Path()
            pathMeasure.getSegment(
                startDistance = 0f,
                stopDistance = heartStopLength,
                destination = heartSegment,
                startWithMoveTo = true
            )

            drawPath(
                path = heartSegment,
                color = Color(0xFFE91E63), // Rosa/Magenta
                style = Stroke(
                    width = 8.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }

        // ========================================
        // FIGURA 2: ESTRELLA AUTOMÁTICA (Derecha)
        // Color: Amarillo con gradiente
        // ========================================
        pathMeasure.setPath(starAutoPath, forceClosed = false)
        val starLength = pathMeasure.length
        val starStopLength = starLength * autoProgress

        if (starLength > 0f && autoProgress > 0f) {
            // Colores del gradiente: Amarillo -> Naranja -> Rojo
            val gradientColors = listOf(
                Color(0xFFFFEB3B), // Amarillo
                Color(0xFFFF9800), // Naranja
                Color(0xFFFF5722)  // Rojo
            )

            val numSegments = 30
            val step = starLength / numSegments

            for (i in 0 until numSegments) {
                val start = i * step
                val end = (i + 1) * step

                if (start < starStopLength) {
                    val segment = Path()
                    pathMeasure.getSegment(
                        startDistance = start,
                        stopDistance = end.coerceAtMost(starStopLength),
                        destination = segment,
                        startWithMoveTo = true
                    )

                    // Interpolar color basado en la posición
                    val colorProgress = i.toFloat() / numSegments
                    val colorIndex = (colorProgress * (gradientColors.size - 1)).toInt()
                    val nextColorIndex = (colorIndex + 1).coerceAtMost(gradientColors.size - 1)
                    val localProgress = (colorProgress * (gradientColors.size - 1)) - colorIndex

                    val interpolatedColor = androidx.compose.ui.graphics.lerp(
                        gradientColors[colorIndex],
                        gradientColors[nextColorIndex],
                        localProgress
                    )

                    drawPath(
                        path = segment,
                        color = interpolatedColor,
                        style = Stroke(
                            width = 8.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
        }

        // ========================================
        // FIGURA 3: CORAZÓN MANUAL (Centro Inferior)
        // Color: Azul - Controlado por slider
        // ========================================
        pathMeasure.setPath(heartManualPath, forceClosed = false)
        val manualHeartLength = pathMeasure.length
        val manualHeartStopLength = manualHeartLength * manualProgress

        if (manualHeartLength > 0f && manualProgress > 0f) {
            val manualSegment = Path()
            pathMeasure.getSegment(
                startDistance = 0f,
                stopDistance = manualHeartStopLength,
                destination = manualSegment,
                startWithMoveTo = true
            )

            drawPath(
                path = manualSegment,
                color = Color(0xFF2196F3), // Azul
                style = Stroke(
                    width = 8.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewPathMeasureDemo() {
    MaterialTheme {
        PathMeasureDemoScreen()
    }
}