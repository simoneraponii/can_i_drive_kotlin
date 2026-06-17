package com.raponisoftware.canidrive.ui.tests.stabilita

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raponisoftware.canidrive.ui.components.TestIntroScreen
import com.raponisoftware.canidrive.ui.theme.LocalAppColors
import kotlinx.coroutines.launch
import kotlin.math.sqrt

@Composable
fun StabilitaScreen(
    sessioneId: Int,
    onCompletato: (punteggio: Double, devAcc: Double, devGyro: Double) -> Unit
) {
    val viewModel      : StabilitaViewModel = viewModel(factory = StabilitaViewModel.Factory)
    val stato          by viewModel.statoTest.collectAsState()
    val secondiRimasti by viewModel.secondiRimasti.collectAsState()
    val risultato      by viewModel.risultato.collectAsState()
    val accX           by viewModel.accX.collectAsState()
    val accY           by viewModel.accY.collectAsState()
    val pal = LocalAppColors.current

    when (stato) {
        StabilitaStato.ATTESA -> TestIntroScreen(
            titolo = "Test Stabilità",
            descrizione = "Tieni il telefono fermo per 10 secondi. Misureremo la tua stabilità tramite accelerometro e giroscopio.",
            suggerimento = "Tieni il braccio più teso che puoi.",
            icona = Icons.Default.Sensors,
            onInizia = { viewModel.iniziaTest() }
        )

        StabilitaStato.IN_CORSO -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(pal.bgDeep, pal.bgMid, pal.bgDeep)))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Stai fermo!",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = pal.textPri
                    )

                    Spacer(Modifier.height(24.dp))

                    // Countdown ring
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(130.dp)
                                .clip(CircleShape)
                                .background(pal.surface1)
                        )
                        Canvas(modifier = Modifier.size(130.dp)) {
                            val total = 10f
                            val prog  = secondiRimasti.toFloat() / total
                            drawArc(color = pal.surface3, startAngle = -90f, sweepAngle = 360f, useCenter = false,
                                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round))
                            drawArc(brush = Brush.sweepGradient(listOf(pal.accent, pal.accentDim), center),
                                startAngle = -90f, sweepAngle = prog * 360f, useCenter = false,
                                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$secondiRimasti", fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, color = pal.accent, letterSpacing = (-1).sp)
                            Text("sec", fontSize = 12.sp, color = pal.textSec)
                        }
                    }

                    Spacer(Modifier.height(32.dp))

                    // Bubble container
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(pal.surface1)
                            .border(1.dp, pal.surface3, RoundedCornerShape(24.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        BollaStabilita(accX = accX, accY = accY)
                    }

                    Spacer(Modifier.height(16.dp))
                    Text("Tieni la bolla al centro", fontSize = 13.sp, color = pal.textSec)
                }
            }
        }

        StabilitaStato.COMPLETATO -> {
            val r      = risultato!!
            val score  = r.punteggio
            val scoreColor = when {
                score >= 70 -> pal.success
                score >= 40 -> pal.warning
                else        -> pal.danger
            }
            val scope = rememberCoroutineScope()

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(pal.bgDeep, pal.bgMid, pal.bgDeep)))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Test completato", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = pal.textHint, letterSpacing = 1.2.sp)
                    Spacer(Modifier.height(20.dp))
                    Text("${score.toInt()}", fontSize = 80.sp, fontWeight = FontWeight.ExtraBold, color = scoreColor, letterSpacing = (-2).sp)
                    Text("/ 100", fontSize = 18.sp, color = pal.textHint)
                    Spacer(Modifier.height(32.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(pal.surface1)
                            .border(1.dp, pal.surface3, RoundedCornerShape(20.dp))
                            .padding(20.dp)
                    ) {
                        Column {
                            Text("SENSORI", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = pal.textHint, letterSpacing = 1.2.sp)
                            Spacer(Modifier.height(16.dp))
                            SensorRow("Dev. accelerometro", "${"%.3f".format(r.deviazioneAccelerometro)}")
                            HorizontalDivider(color = pal.surface3, modifier = Modifier.padding(vertical = 10.dp))
                            SensorRow("Dev. giroscopio", "${"%.3f".format(r.deviazioneGiroscopio)}")
                        }
                    }

                    Spacer(Modifier.height(32.dp))

                    Button(
                        onClick = {
                            scope.launch {
                                viewModel.salvaESegnala(sessioneId)
                                onCompletato(r.punteggio, r.deviazioneAccelerometro, r.deviazioneGiroscopio)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = pal.accent, contentColor = pal.bgDeep)
                    ) {
                        Text("Continua", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun BollaStabilita(accX: Float, accY: Float) {
    val animatedX by animateFloatAsState(
        targetValue = accX,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "accX"
    )
    val animatedY by animateFloatAsState(
        targetValue = accY,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "accY"
    )

    Canvas(modifier = Modifier.size(220.dp)) {
        val radius = size.minDimension / 2f

        // Outer dark ring
        drawCircle(color = Color(0xFF1E2640), radius = radius)
        drawCircle(color = Color(0xFF252D45), radius = radius, style = Stroke(2f))

        // Zone rings
        drawCircle(color = Color(0xFF4ECDC4).copy(alpha = 0.08f), radius = radius * 0.5f)
        drawCircle(color = Color(0xFF4ECDC4).copy(alpha = 0.04f), radius = radius * 0.25f)

        // Target ring (inner safe zone)
        drawCircle(color = Color(0xFF4ECDC4).copy(alpha = 0.3f), radius = radius * 0.25f, style = Stroke(2f))

        // Crosshair
        drawLine(Color(0xFF252D45), Offset(0f, center.y), Offset(size.width, center.y), 1f)
        drawLine(Color(0xFF252D45), Offset(center.x, 0f), Offset(center.x, size.height), 1f)

        // Bubble position
        val bollaX = (center.x + animatedX * 18f).coerceIn(20f, size.width - 20f)
        val bollaY = (center.y + animatedY * 18f).coerceIn(20f, size.height - 20f)

        val dist = sqrt(
            ((bollaX - center.x).toDouble().pow(2) + (bollaY - center.y).toDouble().pow(2))
        ).toFloat()

        val colore = when {
            dist < radius * 0.25f -> Color(0xFF4CAF81)
            dist < radius * 0.5f  -> Color(0xFFFFB347)
            else                  -> Color(0xFFFF4D6D)
        }

        // Bubble glow
        drawCircle(colore.copy(alpha = 0.2f), 44f, Offset(bollaX, bollaY))
        drawCircle(colore.copy(alpha = 0.4f), 30f, Offset(bollaX, bollaY))
        drawCircle(colore,                    20f, Offset(bollaX, bollaY))
        drawCircle(Color.White.copy(alpha = 0.6f), 5f, Offset(bollaX - 6f, bollaY - 6f))
    }
}

private fun Double.pow(exp: Int): Double {
    var result = 1.0
    repeat(exp) { result *= this }
    return result
}

@Composable
private fun SensorRow(label: String, valore: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 14.sp, color = Color(0xFF8892AA))
        Text(valore, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF0F4FF))
    }
}