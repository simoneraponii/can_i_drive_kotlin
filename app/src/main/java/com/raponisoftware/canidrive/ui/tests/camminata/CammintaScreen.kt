package com.raponisoftware.canidrive.ui.tests.camminata

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsWalk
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
import com.raponisoftware.canidrive.ui.components.RisultatoTest
import com.raponisoftware.canidrive.ui.components.TestIntroScreen
import com.raponisoftware.canidrive.ui.theme.LocalAppColors
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun CamminataScreen(
    sessioneId: Int,
    onCompletato: (punteggio: Double) -> Unit
) {
    val pal = LocalAppColors.current
    val viewModel: CamminataViewModel = viewModel(factory = CamminataViewModel.Factory)
    val stato          by viewModel.stato.collectAsState()
    val secondiRimasti by viewModel.secondiRimasti.collectAsState()
    val accX           by viewModel.accX.collectAsState()
    val risultato      by viewModel.risultato.collectAsState()
    val scope          = rememberCoroutineScope()

    when (stato) {
        is CamminataStato.Attesa -> TestIntroScreen(
            titolo = "Test Camminata",
            descrizione = "Cammina in linea retta per ${CamminataViewModel.DURATA_SECONDI} secondi tenendo il telefono in verticale.",
            suggerimento = "Cerca di camminare il più dritto possibile.",
            icona = Icons.Default.DirectionsWalk,
            onInizia = { viewModel.iniziaTest() }
        )

        is CamminataStato.InCorso -> {
            val animatedX by animateFloatAsState(
                targetValue = accX,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "accX"
            )
            val bubbleColor = when {
                abs(animatedX) < 0.5f -> pal.success
                abs(animatedX) < 1.5f -> pal.warning
                else                  -> pal.danger
            }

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
                        "Cammina dritto!",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = pal.textPri
                    )

                    Spacer(Modifier.height(24.dp))

                    // Big countdown
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(130.dp)
                                .clip(CircleShape)
                                .background(pal.surface1)
                        )
                        Canvas(modifier = Modifier.size(130.dp)) {
                            val total = CamminataViewModel.DURATA_SECONDI.toFloat()
                            val prog  = secondiRimasti.toFloat() / total
                            drawArc(
                                color = pal.surface3,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(listOf(pal.accent, pal.accentDim), center),
                                startAngle = -90f,
                                sweepAngle = prog * 360f,
                                useCenter = false,
                                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "$secondiRimasti",
                                fontSize = 44.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = pal.accent,
                                letterSpacing = (-1).sp
                            )
                            Text("sec", fontSize = 12.sp, color = pal.textSec)
                        }
                    }

                    Spacer(Modifier.height(40.dp))

                    // Deviation indicator
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(pal.surface1)
                            .padding(16.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "Deviazione laterale",
                                fontSize = 11.sp,
                                color = pal.textHint,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(Modifier.height(12.dp))

                            Canvas(modifier = Modifier.fillMaxWidth().height(80.dp)) {
                                val cx = center.x
                                val cy = center.y

                                // Track
                                drawLine(
                                    color = pal.surface3,
                                    start = Offset(40f, cy),
                                    end   = Offset(size.width - 40f, cy),
                                    strokeWidth = 3f,
                                    cap = StrokeCap.Round
                                )
                                // Center zone highlight
                                drawLine(
                                    brush = Brush.horizontalGradient(
                                        listOf(Color.Transparent, pal.accent.copy(alpha = 0.15f), Color.Transparent),
                                        startX = cx - 50f, endX = cx + 50f
                                    ),
                                    start = Offset(cx - 50f, 0f),
                                    end   = Offset(cx - 50f, size.height),
                                    strokeWidth = 100f
                                )
                                // Center tick
                                drawLine(
                                    color = pal.accent.copy(alpha = 0.5f),
                                    start = Offset(cx, cy - 16f),
                                    end   = Offset(cx, cy + 16f),
                                    strokeWidth = 2f
                                )
                                // Moving bubble
                                val posX = (cx + animatedX * 50f).coerceIn(40f, size.width - 40f)
                                drawCircle(bubbleColor.copy(alpha = 0.25f), 28f, Offset(posX, cy))
                                drawCircle(bubbleColor, 16f, Offset(posX, cy))
                                drawCircle(Color.White.copy(alpha = 0.6f), 5f, Offset(posX, cy))
                            }

                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Mantieni l'indicatore al centro",
                                fontSize = 13.sp,
                                color = bubbleColor
                            )
                        }
                    }
                }
            }
        }

        is CamminataStato.Completato -> {
            val r = risultato!!
            RisultatoTest(
                punteggio = r.punteggio,
                statistiche = listOf(
                    "Deviazione traiettoria" to "${"%.3f".format(r.deviazioneTraiettoria)}",
                    "Passi contati" to "${r.passiContati}"
                ),
                onContinua = {
                    scope.launch { viewModel.salva(sessioneId); onCompletato(r.punteggio) }
                }
            )
        }
    }
}