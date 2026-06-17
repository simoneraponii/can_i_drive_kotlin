package com.raponisoftware.canidrive.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raponisoftware.canidrive.ui.theme.LocalAppColors

@Composable
fun TestIntroScreen(
    titolo: String,
    descrizione: String,
    suggerimento: String,
    icona: ImageVector? = null,
    iconaRes: Int? = null,
    onInizia: () -> Unit
) {
    val pal = LocalAppColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pal.bgDeep)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // ── Icon badge ────────────────────────────────────────────────
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(pal.accent.copy(alpha = 0.12f))
                    .border(1.dp, pal.accent.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
            ) {
                when {
                    iconaRes != null -> Image(
                        painter = painterResource(id = iconaRes),
                        contentDescription = titolo,
                        modifier = Modifier.size(44.dp)
                    )
                    icona != null -> Icon(
                        imageVector = icona,
                        contentDescription = titolo,
                        modifier = Modifier.size(40.dp),
                        tint = pal.accent
                    )
                    else -> Icon(
                        imageVector = Icons.Default.Science,
                        contentDescription = titolo,
                        modifier = Modifier.size(40.dp),
                        tint = pal.accent
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            // ── Title ─────────────────────────────────────────────────────
            Text(
                text = titolo,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = pal.textPri,
                textAlign = TextAlign.Center,
                letterSpacing = (-0.3).sp
            )

            Spacer(Modifier.height(12.dp))

            // ── Description ───────────────────────────────────────────────
            Text(
                text = descrizione,
                fontSize = 15.sp,
                color = pal.textSec,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(Modifier.height(24.dp))

            // ── Tip card ──────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(pal.surface1)
                    .border(1.dp, pal.accent.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = pal.accent,
                        modifier = Modifier.size(18.dp).padding(top = 1.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = suggerimento,
                        fontSize = 14.sp,
                        color = pal.accent.copy(alpha = 0.9f),
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(Modifier.height(48.dp))

            // ── CTA ───────────────────────────────────────────────────────
            Button(
                onClick = onInizia,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = pal.accent, contentColor = pal.bgDeep)
            ) {
                Text("Inizia il test", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}