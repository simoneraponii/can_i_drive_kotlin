package com.raponisoftware.canidrive.ui.baseline

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raponisoftware.canidrive.domain.model.enums.TipoTest
import com.raponisoftware.canidrive.ui.theme.LocalAppColors

// ─── Test metadata ────────────────────────────────────────────────────────────
private data class TestInfo(
    val label: String,
    val descrizione: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val gradStart: Color,
    val gradEnd: Color
)

private fun infoPerTipo(tipo: TipoTest) = when (tipo) {
    TipoTest.STABILITA  -> TestInfo("Stabilità",          "Equilibrio statico",       Icons.Default.SelfImprovement, Color(0xFF3D7BD4), Color(0xFF6C47DB))
    TipoTest.REAZIONE   -> TestInfo("Tempo di reazione",  "Prontezza dei riflessi",   Icons.Default.FlashOn,         Color(0xFF4ECDC4), Color(0xFF2196F3))
    TipoTest.BERSAGLI   -> TestInfo("Bersagli",           "Precisione motoria",        Icons.Default.GpsFixed,        Color(0xFFFF6B6B), Color(0xFFFF8E53))
    TipoTest.PERCORSO   -> TestInfo("Percorso",           "Coordinazione dinamica",   Icons.Default.Route,           Color(0xFFFFB347), Color(0xFFFF6B6B))
    TipoTest.CAMMINATA  -> TestInfo("Camminata",          "Andatura e ritmo",         Icons.Rounded.DirectionsRun,   Color(0xFF66BB6A), Color(0xFF26C6DA))
}

// ─── Screen ───────────────────────────────────────────────────────────────────
@Composable
fun BaselineScreen(
    utenteId: Int,
    viewModel: BaselineViewModel,
    onNavigaTest: (TipoTest, Int) -> Unit,
    onCompletata: () -> Unit
) {
    val testCompletati  by viewModel.testCompletati.collectAsState()
    val tuttiCompletati by viewModel.tuttiCompletati.collectAsState()
    val sessioneId      by viewModel.sessioneId.collectAsState()
    val pal = LocalAppColors.current

    LaunchedEffect(utenteId) { viewModel.inizializza(utenteId) }

    val completatiCount = testCompletati.size
    val totale          = TipoTest.entries.size
    val progresso       = completatiCount.toFloat() / totale.toFloat()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pal.bgDeep)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))

            // ── Header ─────────────────────────────────────────────────────
            BaselineHeader()

            Spacer(Modifier.height(32.dp))

            // ── Progress bar ───────────────────────────────────────────────
            ProgressSection(completati = completatiCount, totale = totale, progresso = progresso)

            Spacer(Modifier.height(28.dp))

            // ── Test list ──────────────────────────────────────────────────
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TipoTest.entries.forEach { tipo ->
                    val completato = tipo in testCompletati
                    TestCard(
                        tipo       = tipo,
                        completato = completato,
                        onClick    = {
                            sessioneId?.let { sid -> onNavigaTest(tipo, sid) }
                        }
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // ── CTA button ─────────────────────────────────────────────────
            CompletaButton(
                enabled = tuttiCompletati,
                onClick  = { viewModel.completaBaseline(utenteId, onCompletata) }
            )

            Spacer(Modifier.height(32.dp))
        }
    }
}

// ─── Header ───────────────────────────────────────────────────────────────────
@Composable
private fun BaselineHeader() {
    val pal = LocalAppColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Icon badge
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF3D7BD4), pal.accent),
                        start = Offset(0f, 0f),
                        end   = Offset(64f, 64f)
                    )
                )
        ) {
            Icon(
                Icons.Default.Tune,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Calibrazione profilo",
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color = pal.textPri,
            letterSpacing = (-0.3).sp
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Esegui i test da sobrio per stabilire\nla tua baseline personale.",
            fontSize = 14.sp,
            color = pal.textSec,
            lineHeight = 20.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

// ─── Progress section ─────────────────────────────────────────────────────────
@Composable
private fun ProgressSection(completati: Int, totale: Int, progresso: Float) {
    val pal = LocalAppColors.current
    val animProg by animateFloatAsState(
        targetValue = progresso,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "progress"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(pal.surface1)
            .border(1.dp, pal.surface3, RoundedCornerShape(16.dp))
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Progresso",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = pal.textHint,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "$completati / $totale",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (completati == totale) pal.success else pal.accent
                )
            }

            Spacer(Modifier.height(12.dp))

            // Track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(pal.surface3)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animProg)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(listOf(pal.accent, pal.accentDim))
                        )
                )
            }
        }
    }
}

// ─── Test card ────────────────────────────────────────────────────────────────
@Composable
fun TestCard(
    tipo: TipoTest,
    completato: Boolean,
    onClick: () -> Unit
) {
    val pal = LocalAppColors.current
    val info = infoPerTipo(tipo)

    Card(
        onClick = if (completato) ({}) else onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (completato) pal.successBg else pal.surface1
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (completato) pal.success.copy(alpha = 0.4f) else pal.surface3
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon avatar
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (completato)
                            Brush.linearGradient(listOf(pal.success.copy(alpha = 0.3f), pal.success.copy(alpha = 0.1f)))
                        else
                            Brush.linearGradient(
                                listOf(info.gradStart.copy(alpha = 0.25f), info.gradEnd.copy(alpha = 0.1f))
                            )
                    )
            ) {
                Icon(
                    imageVector = if (completato) Icons.Default.CheckCircle else info.icon,
                    contentDescription = null,
                    tint = if (completato) pal.success else info.gradStart,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(16.dp))

            // Labels
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = info.label,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (completato) pal.success else pal.textPri
                )
                Text(
                    text = info.descrizione,
                    fontSize = 12.sp,
                    color = if (completato) pal.success.copy(alpha = 0.7f) else pal.textSec
                )
            }

            // Status indicator
            if (completato) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(pal.success.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Fatto",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = pal.success
                    )
                }
            } else {
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = pal.textHint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ─── CTA button ───────────────────────────────────────────────────────────────
@Composable
private fun CompletaButton(enabled: Boolean, onClick: () -> Unit) {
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
        Icon(
            if (enabled) Icons.Default.CheckCircle else Icons.Default.Lock,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = if (enabled) "Completa calibrazione" else "Completa tutti i test",
            fontSize = 15.sp, fontWeight = FontWeight.Bold
        )
    }
}