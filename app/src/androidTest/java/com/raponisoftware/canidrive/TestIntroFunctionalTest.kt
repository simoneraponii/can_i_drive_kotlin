package com.raponisoftware.canidrive

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.raponisoftware.canidrive.ui.components.TestIntroScreen
import com.raponisoftware.canidrive.ui.theme.CanIDriveTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TestIntroFunctionalTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setIntro(onInizia: () -> Unit = {}) {
        composeTestRule.setContent {
            CanIDriveTheme(darkTheme = true) {
                TestIntroScreen(
                    titolo = "Test Percorso",
                    descrizione = "Segui il percorso con il dito",
                    suggerimento = "Parti dal cerchio verde",
                    icona = Icons.Default.PlayArrow,
                    onInizia = onInizia
                )
            }
        }
    }

    @Test
    fun mostraTitoloEDescrizione() {
        setIntro()
        composeTestRule.onNodeWithText("Test Percorso").assertIsDisplayed()
        composeTestRule.onNodeWithText("Segui il percorso con il dito").assertIsDisplayed()
    }

    @Test
    fun mostraSuggerimentoEBottone() {
        setIntro()
        composeTestRule.onNodeWithText("Parti dal cerchio verde").assertIsDisplayed()
        composeTestRule.onNodeWithText("Inizia il test").assertIsDisplayed()
    }

    @Test
    fun clickInizia_invocaCallback() {
        var avviato = false
        setIntro(onInizia = { avviato = true })
        composeTestRule.onNodeWithText("Inizia il test").performClick()
        assertTrue("onInizia dovrebbe essere stato invocato", avviato)
    }
}
