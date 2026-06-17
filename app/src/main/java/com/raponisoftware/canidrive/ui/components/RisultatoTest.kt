package com.raponisoftware.canidrive.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raponisoftware.canidrive.ui.theme.LocalAppColors

@Composable
fun RisultatoTest(
    punteggio: Double,
    statistiche: List<Pair<String, String>>,
    onContinua: () -> Unit
) {
    val pal = LocalAppColors.current
    val scoreColor = when {
        punteggio >= 70 -> pal.success
        punteggio >= 40 -> pal.warning
        else            -> pal.danger
    }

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
            Spacer(Modifier.weight(1f))

            // ── Title ─────────────────────────────────────────────────────
            Text(
                text = "Test completato",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = pal.textHint,
                letterSpacing = 1.2.sp
            )

            Spacer(Modifier.height(28.dp))

            // ── Score gauge ───────────────────────────────────────────────
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(160.dp)) {
                Canvas(modifier = Modifier.size(160.dp)) {
                    val stroke = 14.dp.toPx()
                    // Background arc
                    drawArc(
                        color = pal.surface3,
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    // Score arc
                    val sweep = (punteggio / 100.0 * 270.0).toFloat()
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(scoreColor.copy(alpha = 0.6f), scoreColor),
                            center
                        ),
                        startAngle = 135f,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${punteggio.toInt()}",
                        fontSize = 52.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = scoreColor,
                        letterSpacing = (-1).sp
                    )
                    Text(
                        text = "/ 100",
                        fontSize = 14.sp,
                        color = pal.textHint,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            // ── Stats card ────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(pal.surface1)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "STATISTICHE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = pal.textHint,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    statistiche.forEachIndexed { i, (label, valore) ->
                        if (i > 0) {
                            HorizontalDivider(
                                color = pal.surface3,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label, fontSize = 14.sp, color = pal.textSec)
                            Text(
                                valore,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = pal.textPri
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // ── CTA ───────────────────────────────────────────────────────
            Button(
                onClick = onContinua,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = pal.accent, contentColor = pal.bgDeep)
            ) {
                Text("Continua", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}