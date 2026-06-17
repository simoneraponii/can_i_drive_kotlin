// ═══════════════════════════════════════════════════════════════════════════════
// PercorsoScreen.kt
// ═══════════════════════════════════════════════════════════════════════════════
package com.raponisoftware.canidrive.ui.tests.percorso

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raponisoftware.canidrive.ui.components.RisultatoTest
import com.raponisoftware.canidrive.ui.components.TestIntroScreen
import com.raponisoftware.canidrive.ui.theme.LocalAppColors
import kotlinx.coroutines.launch

@Composable
fun PercorsoScreen(
    sessioneId: Int,
    onCompletato: (punteggio: Double) -> Unit
) {
    val pal = LocalAppColors.current
    val viewModel: PercorsoViewModel = viewModel(factory = PercorsoViewModel.Factory)
    val stato       by viewModel.stato.collectAsState()
    val puntiSeguiti by viewModel.puntiSeguiti.collectAsState()
    val risultato   by viewModel.risultato.collectAsState()
    val scope       = rememberCoroutineScope()

    when (stato) {
        is PercorsoStato.Attesa -> TestIntroScreen(
            titolo = "Test Percorso",
            descrizione = "Segui il percorso con il dito da sinistra a destra, rimanendo il più vicino possibile alla linea.",
            suggerimento = "Inizia dal cerchio verde e raggiungi quello rosso.",
            icona = Icons.Default.Timeline,
            onInizia = { viewModel.iniziaTest() }
        )

        is PercorsoStato.InCorso -> {
            Box(modifier = Modifier.fillMaxSize().background(pal.bgDeep)) {
                Canvas(modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            viewModel.onPunto(change.position.x / size.width, change.position.y / size.height)
                        }
                    }
                ) {
                    val w = size.width; val h = size.height
                    val punti = PercorsoViewModel.PUNTI_PERCORSO

                    // Target path — glow lane
                    val pathTarget = Path()
                    punti.forEachIndexed { i, p ->
                        if (i == 0) pathTarget.moveTo(p.first * w, p.second * h)
                        else pathTarget.lineTo(p.first * w, p.second * h)
                    }
                    drawPath(pathTarget, pal.accent.copy(alpha = 0.08f), style = Stroke(60f, cap = StrokeCap.Round))
                    drawPath(pathTarget, pal.accent.copy(alpha = 0.18f), style = Stroke(30f, cap = StrokeCap.Round))
                    drawPath(pathTarget, pal.accent,                     style = Stroke(3f,  cap = StrokeCap.Round))

                    // Start/end circles
                    val start = punti.first()
                    val end   = punti.last()
                    drawCircle(pal.success.copy(alpha = 0.25f), 32f, Offset(start.first * w, start.second * h))
                    drawCircle(pal.success, 18f, Offset(start.first * w, start.second * h))
                    drawCircle(pal.danger.copy(alpha = 0.25f),  32f, Offset(end.first * w, end.second * h))
                    drawCircle(pal.danger,  18f, Offset(end.first * w, end.second * h))

                    // User trace
                    if (puntiSeguiti.size > 1) {
                        val pathUtente = Path()
                        puntiSeguiti.forEachIndexed { i, p ->
                            if (i == 0) pathUtente.moveTo(p.first * w, p.second * h)
                            else pathUtente.lineTo(p.first * w, p.second * h)
                        }
                        drawPath(pathUtente, pal.warning.copy(alpha = 0.9f), style = Stroke(5f, cap = StrokeCap.Round))
                        // Cursor dot at last point
                        val last = puntiSeguiti.last()
                        drawCircle(pal.warning, 10f, Offset(last.first * w, last.second * h))
                    }
                }

                // Instruction chip at bottom
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 48.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(pal.surface1)
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        "Segui la linea teal con il dito",
                        fontWeight = FontWeight.SemiBold,
                        color = pal.accent,
                        fontSize = 14.sp
                    )
                }
            }
        }

        is PercorsoStato.Completato -> {
            val r = risultato!!
            RisultatoTest(
                punteggio = r.punteggio,
                statistiche = listOf(
                    "Deviazione media" to "${"%.4f".format(r.deviazioneMedia)}",
                    "Tempo" to "${r.tempoCompletamentoMs / 1000.0}s"
                ),
                onContinua = {
                    scope.launch { viewModel.salva(sessioneId); onCompletato(r.punteggio) }
                }
            )
        }
    }
}