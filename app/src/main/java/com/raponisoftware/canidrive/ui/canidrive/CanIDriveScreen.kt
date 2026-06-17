package com.raponisoftware.canidrive.ui.canidrive

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raponisoftware.canidrive.domain.model.BevandaModel
import com.raponisoftware.canidrive.domain.model.enums.LivelloBac
import com.raponisoftware.canidrive.domain.model.enums.TipoTest
import com.raponisoftware.canidrive.ui.baseline.TestCard
import com.raponisoftware.canidrive.ui.theme.AppPalette
import com.raponisoftware.canidrive.ui.theme.LocalAppColors
import kotlinx.coroutines.launch

private fun bacColor(pal: AppPalette, livello: LivelloBac?) = when (livello) {
    LivelloBac.SICURO     -> pal.success
    LivelloBac.ATTENZIONE -> pal.warning
    else                  -> pal.danger
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CanIDriveScreen(
    utenteId: Int,
    viewModel: CanIDriveViewModel,
    onNavigaTest: (TipoTest, Int) -> Unit,
    onFine: () -> Unit
) {
    val step            by viewModel.step.collectAsState()
    val sessioneId      by viewModel.sessioneId.collectAsState()
    val bevandeScelti   by viewModel.bevandeScelti.collectAsState()
    val bacRisultato    by viewModel.bacRisultato.collectAsState()
    val testCompletati  by viewModel.testCompletati.collectAsState()
    val tuttiCompletati by viewModel.tuttiTestCompletati.collectAsState()
    val risultatoFinale by viewModel.risultatoFinale.collectAsState()
    val bevande         by viewModel.bevande.collectAsState()
    val scope           = rememberCoroutineScope()
    val pal = LocalAppColors.current

    LaunchedEffect(utenteId) { viewModel.inizializza(utenteId) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(pal.bgDeep, pal.bgMid, pal.bgDeep)))
    ) {
        when (step) {

            // ══════════════════════════════════════════════════════════════
            // STEP 1 — BEVANDE
            // ══════════════════════════════════════════════════════════════
            CanIDriveStep.BEVANDE -> {
                var ricerca by remember { mutableStateOf("") }
                val bevandeFiltrate = bevande.filter { it.nome.contains(ricerca, ignoreCase = true) }
                val colore = bacColor(pal, bacRisultato?.livello)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                        .padding(horizontal = 24.dp)
                ) {
                    Spacer(Modifier.height(32.dp))

                    // Header
                    Text("Cosa hai bevuto?", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = pal.textPri)
                    Spacer(Modifier.height(4.dp))
                    Text("Aggiungi le bevande consumate", fontSize = 13.sp, color = pal.textSec)

                    Spacer(Modifier.height(20.dp))

                    // Live BAC badge
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(pal.surface1)
                            .border(1.dp, colore.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("BAC stimato", fontSize = 11.sp, color = pal.textHint, letterSpacing = 0.8.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "${"%.2f".format(bacRisultato?.bacPermille ?: 0.0)}‰",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colore
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colore.copy(alpha = 0.15f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = when (bacRisultato?.livello) {
                                        LivelloBac.SICURO     -> "Sicuro"
                                        LivelloBac.ATTENZIONE -> "Attenzione"
                                        LivelloBac.LIMITE     -> "Al limite"
                                        LivelloBac.PERICOLOSO -> "Pericoloso"
                                        null                  -> "—"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colore
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Selected drinks
                    if (bevandeScelti.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(pal.surface1)
                                .border(1.dp, pal.surface3, RoundedCornerShape(16.dp))
                                .padding(16.dp)
                        ) {
                            Column {
                                Text("Selezionate", fontSize = 11.sp, color = pal.textHint, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
                                Spacer(Modifier.height(10.dp))
                                bevandeScelti.forEachIndexed { i, sb ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(pal.accent.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("${sb.quantita}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = pal.accent)
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Text(sb.bevanda.nome, modifier = Modifier.weight(1f), color = pal.textPri, fontSize = 14.sp)
                                        IconButton(
                                            onClick = { viewModel.rimuoviBevanda(i) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = null, tint = pal.danger, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    // Search field
                    OutlinedTextField(
                        value = ricerca,
                        onValueChange = { ricerca = it },
                        label = { Text("Cerca bevanda", fontSize = 13.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = pal.textHint, modifier = Modifier.size(20.dp)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = pal.textPri, unfocusedTextColor = pal.textPri,
                            focusedBorderColor = pal.accent, unfocusedBorderColor = pal.surface3,
                            focusedLabelColor = pal.accent, unfocusedLabelColor = pal.textHint,
                            cursorColor = pal.accent, focusedContainerColor = pal.surface2,
                            unfocusedContainerColor = pal.surface1
                        )
                    )

                    Spacer(Modifier.height(12.dp))

                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(bevandeFiltrate) { bevanda ->
                            BevandaItem(bevanda = bevanda, onAggiungi = { viewModel.aggiungiBevanda(bevanda, 1) })
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    GradientButton(label = "Continua", onClick = { viewModel.confermaBevande() })
                    Spacer(Modifier.height(24.dp))
                }
            }

            // ══════════════════════════════════════════════════════════════
            // STEP 2 — CONFERMA BAC
            // ══════════════════════════════════════════════════════════════
            CanIDriveStep.CONFERMA_BAC -> {
                val bac = bacRisultato
                val colore = bacColor(pal, bac?.livello)

                val (icona, titolo, messaggio) = when (bac?.livello) {
                    LivelloBac.SICURO     -> Triple(Icons.Default.CheckCircle, "BAC nella norma", "I valori sono nei limiti. Procedi con i test.")
                    LivelloBac.ATTENZIONE -> Triple(Icons.Default.Warning, "Zona di attenzione", "Il tuo BAC è elevato. Vuoi comunque fare i test?")
                    else                  -> Triple(Icons.Default.Dangerous, "BAC elevato", "Potresti già superare il limite legale. Vuoi proseguire?")
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Icon ring
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(colore.copy(alpha = 0.12f))
                                .border(1.dp, colore.copy(alpha = 0.3f), CircleShape)
                        )
                        Icon(icona, contentDescription = null, tint = colore, modifier = Modifier.size(44.dp))
                    }

                    Spacer(Modifier.height(24.dp))

                    Text(titolo, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = colore)

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "${"%.2f".format(bac?.bacPermille ?: 0.0)}‰",
                        fontSize = 64.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = colore,
                        letterSpacing = (-2).sp
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(messaggio, fontSize = 15.sp, textAlign = TextAlign.Center, color = pal.textSec, lineHeight = 22.sp)

                    Spacer(Modifier.height(40.dp))

                    // Procedi
                    Button(
                        onClick = { viewModel.confermaEProcedi() },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colore, contentColor = pal.bgDeep)
                    ) {
                        Text("Procedi con i test", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    Spacer(Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { viewModel.reset(); onFine() },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(18.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, pal.surface3),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = pal.textSec)
                    ) {
                        Text("Torna alla dashboard", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // ══════════════════════════════════════════════════════════════
            // STEP 3 — TESTS
            // ══════════════════════════════════════════════════════════════
            CanIDriveStep.TESTS -> {
                val completati = testCompletati.size
                val totale     = TipoTest.entries.size

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                        .padding(horizontal = 24.dp)
                ) {
                    Spacer(Modifier.height(32.dp))

                    Text("Esegui i test", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = pal.textPri)
                    Spacer(Modifier.height(4.dp))
                    Text("Completa tutti i test per il risultato", fontSize = 13.sp, color = pal.textSec)

                    Spacer(Modifier.height(20.dp))

                    // Mini progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(pal.surface3)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(completati.toFloat() / totale.toFloat())
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(pal.accent, pal.accentDim)))
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                        TipoTest.entries.forEach { tipo ->
                            TestCard(
                                tipo = tipo,
                                completato = tipo in testCompletati,
                                onClick = { sessioneId?.let { sid -> onNavigaTest(tipo, sid) } }
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    GradientButton(
                        label = "Calcola risultato",
                        onClick = { scope.launch { viewModel.calcolaRisultatoFinale() } },
                        enabled = tuttiCompletati
                    )

                    Spacer(Modifier.height(24.dp))
                }
            }

            // ══════════════════════════════════════════════════════════════
            // STEP 4 — RISULTATO
            // ══════════════════════════════════════════════════════════════
            CanIDriveStep.RISULTATO -> {
                val r = risultatoFinale ?: return@Box
                val colore = if (r.canIDrive) pal.success else pal.danger

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 32.dp)
                ) {
                    // Hero verdict
                    item {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(
                                    modifier = Modifier
                                        .size(110.dp)
                                        .clip(CircleShape)
                                        .background(colore.copy(alpha = 0.12f))
                                        .border(1.dp, colore.copy(alpha = 0.3f), CircleShape)
                                )
                                Icon(
                                    if (r.canIDrive) Icons.Rounded.DirectionsCar else Icons.Default.Block,
                                    contentDescription = null,
                                    tint = colore,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                            Spacer(Modifier.height(20.dp))
                            Text(
                                text = if (r.canIDrive) "Puoi guidare" else "Non guidare",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colore
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                InfoPill("BAC ${"%.2f".format(r.bacPermille)}‰", colore)
                                InfoPill("Score ${r.punteggioFinale.toInt()}/100", pal.accent)
                            }
                        }
                    }

                    // Comparison table
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(pal.surface1)
                                .border(1.dp, pal.surface3, RoundedCornerShape(20.dp))
                                .padding(20.dp)
                        ) {
                            Column {
                                Text("CONFRONTO CON BASELINE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = pal.textHint, letterSpacing = 1.1.sp)
                                Spacer(Modifier.height(16.dp))

                                // Header row
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Text("Test", modifier = Modifier.weight(1.5f), fontSize = 12.sp, color = pal.textHint, fontWeight = FontWeight.SemiBold)
                                    Text("Baseline", modifier = Modifier.weight(1f), fontSize = 12.sp, color = pal.textHint, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                                    Text("Ora", modifier = Modifier.weight(1f), fontSize = 12.sp, color = pal.textHint, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
                                }

                                HorizontalDivider(color = pal.surface3, modifier = Modifier.padding(vertical = 12.dp))

                                r.dettagli.forEach { (tipo, scores) ->
                                    val label = when (tipo) {
                                        TipoTest.STABILITA -> "Stabilità"
                                        TipoTest.REAZIONE  -> "Reazione"
                                        TipoTest.BERSAGLI  -> "Bersagli"
                                        TipoTest.PERCORSO  -> "Percorso"
                                        TipoTest.CAMMINATA -> "Camminata"
                                    }
                                    val delta = scores.second - scores.first
                                    val deltaColor = when {
                                        delta >= 0     -> pal.success
                                        delta >= -15   -> pal.warning
                                        else           -> pal.danger
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(label, modifier = Modifier.weight(1.5f), fontSize = 13.sp, color = pal.textPri)
                                        Text("${scores.first.toInt()}", modifier = Modifier.weight(1f), fontSize = 13.sp, color = pal.textSec, textAlign = TextAlign.Center)
                                        Text("${scores.second.toInt()}", modifier = Modifier.weight(1f), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = deltaColor, textAlign = TextAlign.End)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        GradientButton(label = "Torna alla dashboard", onClick = { viewModel.reset(); onFine() })
                    }
                }
            }
        }
    }
}

// ─── Helpers ──────────────────────────────────────────────────────────────────
@Composable
private fun InfoPill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun GradientButton(label: String, onClick: () -> Unit, enabled: Boolean = true) {
    val pal = LocalAppColors.current
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = pal.accent, contentColor = pal.bgDeep,
            disabledContainerColor = pal.surface2, disabledContentColor = pal.textHint
        )
    ) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

// ─── Bevanda item ─────────────────────────────────────────────────────────────
@Composable
fun BevandaItem(bevanda: BevandaModel, onAggiungi: () -> Unit) {
    val pal = LocalAppColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(pal.surface1)
            .border(1.dp, pal.surface3, RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(bevanda.nome, fontWeight = FontWeight.SemiBold, color = pal.textPri, fontSize = 14.sp)
                Text(
                    "${bevanda.gradazioneAlcolica}% • ${bevanda.volumeStandardMl}ml",
                    fontSize = 12.sp,
                    color = pal.textSec
                )
            }
            IconButton(
                onClick = onAggiungi,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(pal.accent.copy(alpha = 0.15f))
            ) {
                Icon(Icons.Default.Add, contentDescription = "Aggiungi", tint = pal.accent, modifier = Modifier.size(18.dp))
            }
        }
    }
}