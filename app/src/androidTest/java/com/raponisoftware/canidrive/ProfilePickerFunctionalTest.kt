package com.raponisoftware.canidrive

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfilePickerFunctionalTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    // ── ProfilePicker display ──────────────────────────────────────────────────

    @Test
    fun schermataIniziale_mostraTitolo() {
        composeTestRule.onNodeWithText("Can I Drive?").assertIsDisplayed()
    }

    @Test
    fun schermataIniziale_mostraSottotitolo() {
        composeTestRule.onNodeWithText("Seleziona il profilo per iniziare").assertIsDisplayed()
    }

    @Test
    fun schermataIniziale_mostraBottoneNuovoProfilo() {
        composeTestRule.onNodeWithText("Nuovo profilo").assertIsDisplayed()
    }

    // ── Form apertura / chiusura ───────────────────────────────────────────────

    @Test
    fun clickNuovoProfilo_apriFormCreazione() {
        composeTestRule.onNodeWithText("Nuovo profilo").performClick()
        composeTestRule.onNodeWithText("Inserisci i tuoi dati per iniziare").assertIsDisplayed()
    }

    @Test
    fun formNuovoProfilo_annullaChiudeForm() {
        composeTestRule.onNodeWithText("Nuovo profilo").performClick()
        composeTestRule.onNodeWithText("Inserisci i tuoi dati per iniziare").assertIsDisplayed()
        composeTestRule.onNodeWithText("Annulla").performClick()
        composeTestRule.onNodeWithText("Inserisci i tuoi dati per iniziare").assertDoesNotExist()
    }

    // ── Validazione form ──────────────────────────────────────────────────────

    @Test
    fun formNuovoProfilo_confermaDisabilitatoSeVuoto() {
        composeTestRule.onNodeWithText("Nuovo profilo").performClick()
        composeTestRule.onNodeWithText("Conferma").assertIsNotEnabled()
    }

    @Test
    fun formNuovoProfilo_selezioneSessoMaschio_nonAbilitaConferma() {
        composeTestRule.onNodeWithText("Nuovo profilo").performClick()
        composeTestRule.onNodeWithText("Maschio").performClick()
        // Other required fields still empty
        composeTestRule.onNodeWithText("Conferma").assertIsNotEnabled()
    }

    @Test
    fun formNuovoProfilo_selezioneSessoFemmina_nonAbilitaConferma() {
        composeTestRule.onNodeWithText("Nuovo profilo").performClick()
        composeTestRule.onNodeWithText("Femmina").performClick()
        composeTestRule.onNodeWithText("Conferma").assertIsNotEnabled()
    }

    @Test
    fun formNuovoProfilo_compilazioneParziale_confermaRimaneDisabilitato() {
        composeTestRule.onNodeWithText("Nuovo profilo").performClick()

        // Form has 4 text fields in order: Nome, Cognome, Peso, Altezza
        val campi = composeTestRule.onAllNodes(hasSetTextAction())
        campi[0].performTextInput("Mario")   // Nome
        campi[1].performTextInput("Rossi")   // Cognome
        composeTestRule.onNodeWithText("Maschio").performClick()
        // Date, Peso, Altezza still missing → form invalid
        composeTestRule.onNodeWithText("Conferma").assertIsNotEnabled()
    }

    @Test
    fun formNuovoProfilo_peso_altezza_senzaDataESesso_confermaDisabilitato() {
        composeTestRule.onNodeWithText("Nuovo profilo").performClick()

        val campi = composeTestRule.onAllNodes(hasSetTextAction())
        campi[0].performTextInput("Mario")
        campi[1].performTextInput("Rossi")
        campi[2].performTextInput("70")    // Peso
        campi[3].performTextInput("175")   // Altezza
        // Date and sesso missing
        composeTestRule.onNodeWithText("Conferma").assertIsNotEnabled()
    }

    // ── Elementi form visibili ─────────────────────────────────────────────────

    @Test
    fun formNuovoProfilo_mostraSelettoreSesso() {
        composeTestRule.onNodeWithText("Nuovo profilo").performClick()
        composeTestRule.onNodeWithText("Maschio").assertIsDisplayed()
        composeTestRule.onNodeWithText("Femmina").assertIsDisplayed()
    }


}
