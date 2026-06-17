package com.raponisoftware.canidrive.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raponisoftware.canidrive.domain.model.SessioneModel
import com.raponisoftware.canidrive.ui.theme.LocalAppColors
import com.raponisoftware.canidrive.ui.theme.ThemeMode
import java.time.format.DateTimeFormatter

@Composable
fun DashboardScreen(
    utenteId: Int,
    themeMode: ThemeMode,
    onToggleTheme: () -> Unit,
    onCambiaUtente: () -> Unit,
    onRieseguiBaseline: () -> Unit,
    onCanIDrive: () -> Unit
) {
    val viewModel: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory)
    val utente  by viewModel.getUtente(utenteId).collectAsState()
    val sessioni by viewModel.getSessioniReali(utenteId).collectAsState()
    val pal = LocalAppColors.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pal.bgDeep)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── User header ───────────────────────────────────────────────
            item {
                UserHeader(
                    nome = utente?.nome ?: "",
                    peso = utente?.pesoKg,
                    altezza = utente?.altezzaCm,
                    eta = utente?.eta,
                    themeMode = themeMode,
                    onToggleTheme = onToggleTheme
                )
            }

            // ── Hero CTA ──────────────────────────────────────────────────
            item { HeroButton(onClick = onCanIDrive) }

            // ── Secondary actions ─────────────────────────────────────────
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SecondaryAction(
                        icon  = Icons.Default.SwitchAccount,
                        label = "Cambia utente",
                        onClick = onCambiaUtente,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryAction(
                        icon  = Icons.Default.Refresh,
                        label = "Riesegui baseline",
                        onClick = onRieseguiBaseline,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ── Section header ────────────────────────────────────────────
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text(
                        text = "STORICO SESSIONI",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = pal.textHint,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (sessioni.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(pal.surface2)
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                "${sessioni.size}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = pal.accent
                            )
                        }
                    }
                }
            }

            // ── Session list ──────────────────────────────────────────────
            if (sessioni.isEmpty()) {
                item { EmptySessioni() }
            } else {
                items(sessioni) { sessione ->
                    SessioneCard(sessione = sessione)
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

// ─── User header ──────────────────────────────────────────────────────────────
@Composable
private fun UserHeader(
    nome: String,
    peso: Double?,
    altezza: Int?,
    eta: Int?,
    themeMode: ThemeMode,
    onToggleTheme: () -> Unit
) {
    val pal = LocalAppColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        listOf(pal.accent.copy(alpha = 0.3f), pal.accentDim.copy(alpha = 0.15f))
                    )
                )
                .border(1.dp, pal.accent.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
        ) {
            Icon(Icons.Default.Person, contentDescription = null, tint = pal.accent, modifier = Modifier.size(26.dp))
        }

        Spacer(Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Ciao,",
                fontSize = 13.sp,
                color = pal.textSec
            )
            Text(
                text = nome,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = pal.textPri,
                letterSpacing = (-0.3).sp
            )
            if (peso != null && altezza != null && eta != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatChip("$eta anni")
                    StatChip("${peso}kg")
                    StatChip("${altezza}cm")
                }
            }
        }

        IconButton(
            onClick = onToggleTheme,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(pal.surface2)
        ) {
            val icon = when (themeMode) {
                ThemeMode.LIGHT -> Icons.Default.LightMode
                ThemeMode.DARK -> Icons.Default.DarkMode
                ThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
            }
            Icon(icon, contentDescription = "Cambia tema", tint = pal.accent, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun StatChip(text: String) {
    val pal = LocalAppColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(pal.surface2)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text, fontSize = 11.sp, color = pal.textSec, fontWeight = FontWeight.Medium)
    }
}

// ─── Hero button ──────────────────────────────────────────────────────────────
@Composable
private fun HeroButton(onClick: () -> Unit) {
    val pal = LocalAppColors.current
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(72.dp),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(containerColor = pal.accent, contentColor = pal.bgDeep)
    ) {
        Icon(Icons.Rounded.DirectionsCar, contentDescription = null, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(14.dp))
        Column {
            Text("Can I Drive?", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text("Inizia la valutazione", fontSize = 12.sp, color = pal.bgDeep.copy(alpha = 0.7f))
        }
    }
}

// ─── Secondary action ─────────────────────────────────────────────────────────
@Composable
private fun SecondaryAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pal = LocalAppColors.current
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, pal.surface3),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = pal.textSec),
        contentPadding = PaddingValues(horizontal = 12.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

// ─── Empty state ──────────────────────────────────────────────────────────────
@Composable
private fun EmptySessioni() {
    val pal = LocalAppColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(pal.surface1)
            .border(1.dp, pal.surface3, RoundedCornerShape(20.dp))
            .padding(40.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.History,
                contentDescription = null,
                tint = pal.textHint,
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Nessuna sessione ancora",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = pal.textSec
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Premi Can I Drive! per iniziare",
                fontSize = 13.sp,
                color = pal.textHint,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ─── Session card ─────────────────────────────────────────────────────────────
@Composable
fun SessioneCard(sessione: SessioneModel) {
    val pal = LocalAppColors.current
    val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy • HH:mm")

    val (bgColor, accentColor, label) = when (sessione.canIDrive) {
        true  -> Triple(pal.successBg, pal.success, "Puoi guidare")
        false -> Triple(pal.dangerBg,  pal.danger,  "Non guidare")
        null  -> Triple(pal.surface1,  pal.textSec, "In corso")
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
    ) {
        // Left accent stripe
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .align(Alignment.CenterStart)
                .background(accentColor, RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp))
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sessione.dataOra.format(formatter),
                    fontSize = 12.sp,
                    color = pal.textHint
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "BAC stimato: ${"%.2f".format(sessione.tassoAlcolemicoStimato)}‰",
                    fontSize = 14.sp,
                    color = pal.textSec
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
            }

            // Score
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${sessione.punteggioFinale?.toInt() ?: "--"}",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                    letterSpacing = (-1).sp
                )
                Text(
                    text = "/ 100",
                    fontSize = 12.sp,
                    color = accentColor.copy(alpha = 0.6f)
                )
            }
        }
    }
}