package com.raponisoftware.canidrive.ui.tests.reazione

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raponisoftware.canidrive.ui.components.TestIntroScreen
import com.raponisoftware.canidrive.ui.theme.LocalAppColors
import kotlinx.coroutines.launch

@Composable
fun ReazioneScreen(
    sessioneId: Int,
    onCompletato: (punteggio: Double) -> Unit
) {
    val viewModel: ReazioneViewModel = viewModel(factory = ReazioneViewModel.Factory)
    val stato       by viewModel.stato.collectAsState()
    val ripetizione by viewModel.ripetizionCorrente.collectAsState()
    val ultimoTempo by viewModel.ultimoTempoMs.collectAsState()
    val risultato   by viewModel.risultato.collectAsState()
    val scope       = rememberCoroutineScope()
    val pal = LocalAppColors.current

    when (stato) {
        is ReazioneStato.Attesa -> TestIntroScreen(
            titolo = "Tempo di reazione",
            descrizione = "Lo schermo diventerà verde. Toccalo appena cambia colore! Avrai ${ReazioneViewModel.RIPETIZIONI} tentativi.",
            suggerimento = "Non anticipare — aspetta il segnale verde!",
            icona = Icons.Default.Bolt,
            onInizia = { viewModel.iniziaTest() }
        )

        is ReazioneStato.Preparazione -> SchermataReazione(
            colore = pal.bgDeep,
            testo = "Preparati…",
            sottotesto = "${ripetizione + 1} / ${ReazioneViewModel.RIPETIZIONI}",
            accentColor = pal.accent.copy(alpha = 0.5f),
            onClick = {}
        )

        is ReazioneStato.InAttesa -> SchermataReazione(
            colore = pal.bgDeep,
            testo = "Aspetta…",
            sottotesto = "${ripetizione + 1} / ${ReazioneViewModel.RIPETIZIONI}",
            accentColor = pal.warning.copy(alpha = 0.6f),
            onClick = { viewModel.toccoPrematuro() }
        )

        is ReazioneStato.Reagisci -> SchermataReazione(
            colore = Color(0xFF0A2016),
            testo = "ORA!",
            sottotesto = "Tocca lo schermo!",
            accentColor = pal.success,
            onClick = { viewModel.toccoRilevato() }
        )

        is ReazioneStato.RisultatoParziale -> SchermataReazione(
            colore = pal.surface2,
            testo = "${ultimoTempo}ms",
            sottotesto = "$ripetizione / ${ReazioneViewModel.RIPETIZIONI} completati",
            accentColor = pal.accent,
            onClick = {}
        )

        is ReazioneStato.Penalita -> SchermataReazione(
            colore = Color(0xFF1A0008),
            testo = "Troppo presto!",
            sottotesto = "Aspetta il segnale verde…",
            accentColor = pal.danger,
            onClick = {}
        )

        is ReazioneStato.Completato -> {
            val r = risultato!!
            val scoreColor = when {
                r.punteggio >= 70 -> pal.success
                r.punteggio >= 40 -> pal.warning
                else              -> pal.danger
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
                    Text("Completato!", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = pal.textHint, letterSpacing = 1.2.sp)
                    Spacer(Modifier.height(20.dp))
                    Text(
                        "${r.punteggio.toInt()}",
                        fontSize = 80.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = scoreColor,
                        letterSpacing = (-2).sp
                    )
                    Text("/ 100", fontSize = 18.sp, color = pal.textHint)
                    Spacer(Modifier.height(32.dp))

                    // Stats
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(pal.surface1)
                            .border(1.dp, pal.surface3, RoundedCornerShape(20.dp))
                            .padding(20.dp)
                    ) {
                        Column {
                            Text("STATISTICHE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = pal.textHint, letterSpacing = 1.2.sp)
                            Spacer(Modifier.height(16.dp))
                            StatRow("Tempo medio", "${r.tempoMedioMs}ms")
                            HorizontalDivider(color = pal.surface3, modifier = Modifier.padding(vertical = 10.dp))
                            StatRow("Tempo minimo", "${r.tempoMinimoMs}ms")
                            HorizontalDivider(color = pal.surface3, modifier = Modifier.padding(vertical = 10.dp))
                            StatRow("Tempo massimo", "${r.tempoMassimoMs}ms")
                        }
                    }

                    Spacer(Modifier.height(32.dp))

                    // CTA
                    Button(
                        onClick = { scope.launch { viewModel.salva(sessioneId); onCompletato(r.punteggio) } },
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
fun SchermataReazione(
    colore: Color,
    testo: String,
    sottotesto: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colore)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        // Center glow
        Box(
            modifier = Modifier
                .size(280.dp)
                .background(
                    Brush.radialGradient(listOf(accentColor.copy(alpha = 0.12f), Color.Transparent))
                )
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = testo,
                fontSize = 52.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accentColor,
                textAlign = TextAlign.Center,
                letterSpacing = (-1).sp
            )
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(accentColor.copy(alpha = 0.15f))
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = sottotesto,
                    fontSize = 16.sp,
                    color = accentColor.copy(alpha = 0.9f),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun StatRow(label: String, valore: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 14.sp, color = Color(0xFF8892AA))
        Text(valore, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF0F4FF))
    }
}