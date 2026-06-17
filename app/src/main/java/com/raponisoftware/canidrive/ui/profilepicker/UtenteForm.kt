package com.raponisoftware.canidrive.ui.profilepicker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Man
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Woman
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.raponisoftware.canidrive.ui.theme.LocalAppColors
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raponisoftware.canidrive.domain.model.UtenteModel
import com.raponisoftware.canidrive.domain.model.enums.Sesso
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy")

private val fieldColors @Composable get() = LocalAppColors.current.let { pal ->
    OutlinedTextFieldDefaults.colors(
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UtenteForm(
    utente: UtenteModel?,
    onConferma: (UtenteModel, String?) -> Unit,
    onAnnulla: () -> Unit
) {
    val pal = LocalAppColors.current
    val isNew = utente == null
    var nome             by remember { mutableStateOf(utente?.nome ?: "") }
    var cognome          by remember { mutableStateOf(utente?.cognome ?: "") }
    var dataNascita      by remember { mutableStateOf<LocalDate?>(utente?.dataNascita) }
    var sesso            by remember { mutableStateOf<Sesso?>(utente?.sesso) }
    var peso             by remember { mutableStateOf(utente?.pesoKg?.toString() ?: "") }
    var altezza          by remember { mutableStateOf(utente?.altezzaCm?.toString() ?: "") }
    var email            by remember { mutableStateOf(utente?.email ?: "") }
    var password         by remember { mutableStateOf("") }
    var confermaPassword by remember { mutableStateOf("") }
    var passVisible      by remember { mutableStateOf(false) }
    var showDatePicker   by remember { mutableStateOf(false) }

    val pesoVal     = peso.toDoubleOrNull() ?: 0.0
    val altezzaVal  = altezza.toIntOrNull() ?: 0
    val emailValida = email.contains("@") && email.contains(".")
    val passValida  = if (isNew) password.length >= 6 else password.isEmpty() || password.length >= 6
    val passMatch   = if (password.isNotEmpty()) password == confermaPassword else !isNew
    val formValido  = nome.isNotBlank() && cognome.isNotBlank()
            && dataNascita != null && sesso != null
            && pesoVal > 0.0 && altezzaVal > 0
            && emailValida && passValida && passMatch

    if (showDatePicker) {
        val pickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        dataNascita = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.of("UTC")).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("OK", color = pal.accent) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Annulla", color = pal.textSec)
                }
            },
            colors = DatePickerDefaults.colors(containerColor = pal.surface1)
        ) {
            DatePicker(
                state = pickerState,
                colors = DatePickerDefaults.colors(
                    containerColor           = pal.surface1,
                    titleContentColor        = pal.textSec,
                    headlineContentColor     = pal.textPri,
                    todayDateBorderColor     = pal.accent,
                    todayContentColor        = pal.accent,
                    selectedDayContainerColor = pal.accent,
                    selectedDayContentColor  = pal.bgDeep
                )
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp)
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(4.dp))

        // Header
        Column {
            Text(
                text = if (isNew) "Nuovo profilo" else "Modifica profilo",
                fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = pal.textPri
            )
            Text(
                text = if (isNew) "Inserisci i tuoi dati per iniziare" else "Aggiorna le informazioni del profilo",
                fontSize = 13.sp, color = pal.textSec
            )
        }

        // Nome + Cognome
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FormField(value = nome, onValueChange = { nome = it }, label = "Nome", modifier = Modifier.weight(1f))
            FormField(value = cognome, onValueChange = { cognome = it }, label = "Cognome", modifier = Modifier.weight(1f))
        }

        // Data di nascita
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(pal.surface1)
                .border(1.dp, pal.surface3, RoundedCornerShape(10.dp))
                .clickable { showDatePicker = true }
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.DateRange,
                    contentDescription = null,
                    tint = if (dataNascita != null) pal.accent else pal.textHint,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = dataNascita?.format(dateFormatter) ?: "Data di nascita",
                    fontSize = 15.sp,
                    color = if (dataNascita != null) pal.textPri else pal.textHint
                )
            }
        }

        // Sesso
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(Sesso.MASCHIO to "Maschio", Sesso.FEMMINA to "Femmina").forEach { (s, label) ->
                val selected = sesso == s
                val color = if (s == Sesso.MASCHIO) Color(0xFF3D7BD4) else Color(0xFFD44D8A)
                Surface(
                    onClick = { sesso = s },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) color.copy(alpha = 0.2f) else pal.surface1,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (selected) color else pal.surface3
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (s == Sesso.MASCHIO) Icons.Default.Man else Icons.Default.Woman,
                            contentDescription = null,
                            tint = if (selected) color else pal.textSec,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = label,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) color else pal.textSec
                        )
                    }
                }
            }
        }

        // Peso + Altezza
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FormField(value = peso, onValueChange = { peso = it }, label = "Peso (kg)", keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
            FormField(value = altezza, onValueChange = { altezza = it }, label = "Altezza (cm)", keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
        }

        // Email
        FormField(value = email, onValueChange = { email = it }, label = "Email", keyboardType = KeyboardType.Email, modifier = Modifier.fillMaxWidth())

        // Password
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text(if (isNew) "Password (min. 6 caratteri)" else "Nuova password (opzionale)") },
            singleLine = true, shape = RoundedCornerShape(10.dp), colors = fieldColors,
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

        if (password.isNotEmpty() || isNew) {
            OutlinedTextField(
                value = confermaPassword, onValueChange = { confermaPassword = it },
                label = { Text("Conferma password") },
                singleLine = true, shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor        = pal.textPri,
                    unfocusedTextColor      = pal.textPri,
                    focusedBorderColor      = if (!passMatch && confermaPassword.isNotEmpty()) pal.danger else pal.accent,
                    unfocusedBorderColor    = if (!passMatch && confermaPassword.isNotEmpty()) pal.danger else pal.surface3,
                    focusedLabelColor       = if (!passMatch && confermaPassword.isNotEmpty()) pal.danger else pal.accent,
                    unfocusedLabelColor     = pal.textHint,
                    cursorColor             = pal.accent,
                    focusedContainerColor   = pal.surface2,
                    unfocusedContainerColor = pal.surface1
                ),
                isError = !passMatch && confermaPassword.isNotEmpty(),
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
            if (!passMatch && confermaPassword.isNotEmpty()) {
                Text("Le password non coincidono", fontSize = 11.sp, color = pal.danger)
            }
        }

        // Buttons
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onAnnulla,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, pal.surface3),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = pal.textSec)
            ) {
                Text("Annulla", fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = {
                    onConferma(
                        UtenteModel(
                            id = utente?.id ?: 0,
                            nome = nome, cognome = cognome,
                            dataNascita = dataNascita!!, sesso = sesso!!,
                            pesoKg = pesoVal, altezzaCm = altezzaVal,
                            baselineCompletata = utente?.baselineCompletata ?: false,
                            email = email,
                            passwordHash = utente?.passwordHash ?: ""
                        ),
                        password.ifEmpty { null }
                    )
                },
                enabled = formValido,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = pal.accent, contentColor = pal.bgDeep,
                    disabledContainerColor = pal.surface2, disabledContentColor = pal.textHint
                )
            ) {
                Text("Conferma", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange,
        label = { Text(label, fontSize = 13.sp) },
        singleLine = true, shape = RoundedCornerShape(10.dp),
        colors = fieldColors,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier
    )
}
