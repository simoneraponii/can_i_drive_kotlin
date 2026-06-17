// ═══════════════════════════════════════════════════════════════════════════════
// BersagliScreen.kt
// ═══════════════════════════════════════════════════════════════════════════════
package com.raponisoftware.canidrive.ui.tests.bersagli

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GpsFixed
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
fun BersagliScreen(
    sessioneId: Int,
    onCompletato: (punteggio: Double) -> Unit
) {
    val pal = LocalAppColors.current
    val viewModel: BersagliViewModel = viewModel(factory = BersagliViewModel.Factory)
    val stato      by viewModel.stato.collectAsState()
    val bersaglio  by viewModel.bersaglioAttivo.collectAsState()
    val completati by viewModel.completati.collectAsState()
    val risultato  by viewModel.risultato.collectAsState()
    val scope      = rememberCoroutineScope()

    when (stato) {
        is BersagliStato.Attesa -> TestIntroScreen(
            titolo = "Test Bersagli",
            descrizione = "Tocca i cerchi che appaiono sullo schermo il più velocemente possibile. Alcuni si muoveranno!",
            suggerimento = "Cerca di toccare al centro del cerchio.",
            icona = Icons.Default.GpsFixed,
            onInizia = { viewModel.iniziaTest() }
        )

        is BersagliStato.InCorso -> {
            var canvasSize by remember { mutableStateOf(Offset(1f, 1f)) }

            Box(modifier = Modifier.fillMaxSize().background(pal.bgDeep)) {
                // Progress bar at top
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .align(Alignment.TopCenter)
                        .background(pal.surface3)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(completati.toFloat() / BersagliViewModel.NUMERO_BERSAGLI)
                            .fillMaxHeight()
                            .background(Brush.horizontalGradient(listOf(pal.accent, pal.accentDim)))
                    )
                }

                // Counter chip
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 16.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(pal.surface1)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        "$completati / ${BersagliViewModel.NUMERO_BERSAGLI}",
                        fontWeight = FontWeight.Bold,
                        color = pal.accent,
                        fontSize = 14.sp
                    )
                }

                Canvas(modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            viewModel.onTocco(offset, canvasSize.x, canvasSize.y)
                        }
                    }
                ) {
                    canvasSize = Offset(size.width, size.height)
                    bersaglio?.let { b ->
                        val cx = b.x * size.width
                        val cy = b.y * size.height
                        val colore = when (b.stato) {
                            StatoBersaglio.COLPITO -> pal.success
                            StatoBersaglio.MANCATO -> pal.danger
                            StatoBersaglio.ATTIVO  -> if (!b.inMovimento) pal.accent else pal.warning
                        }
                        // Outer glow ring
                        drawCircle(colore.copy(alpha = 0.15f), b.raggio * 1.4f, Offset(cx, cy))
                        // Target ring
                        drawCircle(Color.Transparent, b.raggio, Offset(cx, cy))
                        drawCircle(colore.copy(alpha = 0.35f), b.raggio, Offset(cx, cy),
                            style = Stroke(width = 3f, cap = StrokeCap.Round))
                        // Inner fill
                        drawCircle(colore.copy(alpha = 0.5f), b.raggio * 0.55f, Offset(cx, cy))
                        // Center dot
                        drawCircle(Color.White, 6f, Offset(cx, cy))
                    }
                }
            }
        }

        is BersagliStato.Completato -> {
            val r = risultato!!
            RisultatoTest(
                punteggio = r.punteggio,
                statistiche = listOf(
                    "Bersagli colpiti" to "${r.colpiTotali - r.colpiMancati} / ${r.colpiTotali}",
                    "Tempo medio" to "${r.tempoMedioMs}ms",
                    "Precisione media" to "${"%.1f".format(r.distanzaMediaPx)}px"
                ),
                onContinua = {
                    scope.launch { viewModel.salva(sessioneId); onCompletato(r.punteggio) }
                }
            )
        }
    }
}