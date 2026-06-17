package com.raponisoftware.canidrive.ui.profilepicker

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raponisoftware.canidrive.R
import com.raponisoftware.canidrive.domain.model.UtenteModel
import com.raponisoftware.canidrive.domain.model.enums.Sesso
import com.raponisoftware.canidrive.ui.theme.LocalAppColors
import com.raponisoftware.canidrive.ui.theme.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilePickerScreen(
    onProfiloSelezionato: (UtenteModel) -> Unit,
    themeMode: ThemeMode,
    onToggleTheme: () -> Unit
) {
    val viewModel: ProfilePickerViewModel = viewModel()
    val profili      by viewModel.profili.collectAsState()
    val isLoading    by viewModel.isLoading.collectAsState()
    val showForm     by viewModel.showForm.collectAsState()
    val utenteInMod  by viewModel.utenteInModifica.collectAsState()
    val showAuth      by viewModel.showAuth.collectAsState()
    val utenteInAuth  by viewModel.utenteInAuth.collectAsState()
    val authError     by viewModel.authError.collectAsState()
    val pendingAzione by viewModel.pendingAzione.collectAsState()
    val pal = LocalAppColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pal.bgDeep)
            .systemBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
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

        Spacer(Modifier.height(8.dp))

        AppHeader()

        Spacer(Modifier.height(32.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "I TUOI PROFILI",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = pal.textHint,
                letterSpacing = 1.2.sp,
                modifier = Modifier.weight(1f)
            )
            if (profili.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = pal.surface2
                ) {
                    Text(
                        text = "${profili.size}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = pal.accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (isLoading) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = pal.accent)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                itemsIndexed(profili) { index, utente ->
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(250, delayMillis = index * 50)) +
                                slideInVertically(tween(250, delayMillis = index * 50)) { it / 4 }
                    ) {
                        ProfileCard(
                            utente   = utente,
                            onClick  = {
                                if (utente.passwordHash.isEmpty()) onProfiloSelezionato(utente)
                                else viewModel.avviaAuth(utente, AzionePost.SELEZIONA)
                            },
                            onEdit   = {
                                if (utente.passwordHash.isEmpty()) viewModel.apriFormModifica(utente)
                                else viewModel.avviaAuth(utente, AzionePost.MODIFICA)
                            },
                            onDelete = {
                                if (utente.passwordHash.isEmpty()) viewModel.elimina(utente)
                                else viewModel.avviaAuth(utente, AzionePost.ELIMINA)
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { viewModel.apriFormNuovo() },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = pal.accent, contentColor = pal.bgDeep)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Nuovo profilo", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(24.dp))
    }

    if (showForm) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.chiudiForm() },
            containerColor = pal.surface1,
            tonalElevation = 0.dp,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            dragHandle = {
                Box(
                    Modifier
                        .padding(top = 14.dp, bottom = 6.dp)
                        .size(width = 36.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(pal.surface3)
                )
            }
        ) {
            UtenteForm(
                utente     = utenteInMod,
                onConferma = { model, plain -> viewModel.salva(model, plain) },
                onAnnulla  = { viewModel.chiudiForm() }
            )
        }
    }

    if (showAuth && utenteInAuth != null) {
        AuthDialog(
            utente     = utenteInAuth!!,
            azione     = pendingAzione,
            error      = authError,
            onConferma = { email, password ->
                val ok = viewModel.verificaCredenziali(email, password)
                if (ok != null) onProfiloSelezionato(ok)
            },
            onAnnulla  = { viewModel.annullaAuth() }
        )
    }
}

@Composable
private fun AppHeader() {
    val pal = LocalAppColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(100.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(pal.surface2)
                .border(1.5.dp, pal.accent.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                .padding(16.dp)
        ) {
            androidx.compose.foundation.Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Can I Drive? logo",
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.height(16.dp))
        Text("Can I Drive?", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = pal.textPri)
        Spacer(Modifier.height(4.dp))
        Text("Seleziona il profilo per iniziare", fontSize = 14.sp, color = pal.textSec)
    }
}

@Composable
fun ProfileCard(
    utente: UtenteModel,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val pal = LocalAppColors.current
    val avatarColor = if (utente.sesso == Sesso.MASCHIO) Color(0xFF3D7BD4) else Color(0xFFD44D8A)

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = pal.surface1),
        border = androidx.compose.foundation.BorderStroke(1.dp, pal.surface3),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp, pressedElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(avatarColor.copy(alpha = 0.2f))
                    .border(1.dp, avatarColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = if (utente.sesso == Sesso.MASCHIO) Icons.Default.Man else Icons.Default.Woman,
                    contentDescription = null,
                    tint = avatarColor,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(utente.nomeCompleto, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = pal.textPri)
                Spacer(Modifier.height(3.dp))
                Text("${utente.eta} anni · ${utente.pesoKg} kg", fontSize = 12.sp, color = pal.textSec)
                if (!utente.baselineCompletata) {
                    Spacer(Modifier.height(4.dp))
                    Text("Baseline da completare", fontSize = 11.sp, color = pal.warning, fontWeight = FontWeight.Medium)
                }
            }

            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Modifica", tint = pal.textSec, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Elimina", tint = pal.danger, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthDialog(
    utente: UtenteModel,
    azione: AzionePost,
    error: String?,
    onConferma: (email: String, password: String) -> Unit,
    onAnnulla: () -> Unit
) {
    val pal = LocalAppColors.current
    var email       by remember { mutableStateOf("") }
    var password    by remember { mutableStateOf("") }
    var passVisible by remember { mutableStateOf(false) }

    val titolo = when (azione) {
        AzionePost.SELEZIONA -> "Accesso"
        AzionePost.MODIFICA  -> "Autorizza modifica"
        AzionePost.ELIMINA   -> "Autorizza eliminazione"
    }
    val confirmLabel = when (azione) {
        AzionePost.SELEZIONA -> "Accedi"
        AzionePost.MODIFICA  -> "Modifica"
        AzionePost.ELIMINA   -> "Elimina"
    }
    val confirmColor = if (azione == AzionePost.ELIMINA) pal.danger else pal.accent

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor        = pal.textPri,
        unfocusedTextColor      = pal.textPri,
        focusedBorderColor      = pal.accent,
        unfocusedBorderColor    = pal.surface3,
        focusedLabelColor       = pal.accent,
        unfocusedLabelColor     = pal.textHint,
        cursorColor             = pal.accent,
        focusedContainerColor   = pal.surface2,
        unfocusedContainerColor = pal.surface1
    )

    AlertDialog(
        onDismissRequest = onAnnulla,
        containerColor   = pal.surface1,
        shape            = RoundedCornerShape(20.dp),
        title = {
            Column {
                Text(titolo, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = pal.textPri)
                Text(utente.nomeCompleto, fontSize = 13.sp, color = pal.accent)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = email, onValueChange = { email = it },
                    label = { Text("Email") }, singleLine = true,
                    shape = RoundedCornerShape(10.dp), colors = fieldColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password, onValueChange = { password = it },
                    label = { Text("Password") }, singleLine = true,
                    shape = RoundedCornerShape(10.dp), colors = fieldColors,
                    visualTransformation = if (passVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { passVisible = !passVisible }) {
                            Icon(
                                if (passVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null, tint = pal.textHint
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(error, fontSize = 12.sp, color = pal.danger)
                }
            }
        },
        confirmButton = {
            Button(
                onClick  = { onConferma(email, password) },
                enabled  = email.isNotBlank() && password.isNotBlank(),
                colors   = ButtonDefaults.buttonColors(containerColor = confirmColor, contentColor = pal.bgDeep)
            ) {
                Text(confirmLabel, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onAnnulla) {
                Text("Annulla", color = pal.textSec)
            }
        }
    )
}
