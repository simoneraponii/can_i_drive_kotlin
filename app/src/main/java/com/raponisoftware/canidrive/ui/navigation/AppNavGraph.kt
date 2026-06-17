package com.raponisoftware.canidrive.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raponisoftware.canidrive.ui.theme.LocalAppColors
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.raponisoftware.canidrive.domain.model.enums.TipoTest
import com.raponisoftware.canidrive.ui.baseline.BaselineScreen
import com.raponisoftware.canidrive.ui.baseline.BaselineViewModel
import com.raponisoftware.canidrive.ui.canidrive.CanIDriveScreen
import com.raponisoftware.canidrive.ui.canidrive.CanIDriveViewModel
import com.raponisoftware.canidrive.ui.dashboard.DashboardScreen
import com.raponisoftware.canidrive.ui.profilepicker.ProfilePickerScreen
import com.raponisoftware.canidrive.ui.tests.bersagli.BersagliScreen
import com.raponisoftware.canidrive.ui.tests.camminata.CamminataScreen
import com.raponisoftware.canidrive.ui.tests.percorso.PercorsoScreen
import com.raponisoftware.canidrive.ui.tests.reazione.ReazioneScreen
import com.raponisoftware.canidrive.ui.tests.stabilita.StabilitaScreen
import com.raponisoftware.canidrive.ui.theme.ThemeMode

@Composable
fun AppNavGraph(
    themeMode: ThemeMode,
    onToggleTheme: () -> Unit
) {
    val navController = rememberNavController()
    val pal = LocalAppColors.current

    // Opaque background behind the NavHost + plain cross-fade so no white frame
    // shows through during navigation transitions.
    Box(Modifier.fillMaxSize().background(pal.bgDeep)) {
    NavHost(
        navController = navController,
        startDestination = Screen.ProfilePicker.route,
        enterTransition = { fadeIn(tween(180)) },
        exitTransition = { fadeOut(tween(180)) },
        popEnterTransition = { fadeIn(tween(180)) },
        popExitTransition = { fadeOut(tween(180)) }
    ) {

        composable(Screen.ProfilePicker.route) {
            ProfilePickerScreen(
                onProfiloSelezionato = { utente ->
                    if (!utente.baselineCompletata)
                        navController.navigate(Screen.Baseline.createRoute(utente.id))
                    else
                        navController.navigate(Screen.Dashboard.createRoute(utente.id))
                },
                themeMode = themeMode,
                onToggleTheme = onToggleTheme
            )
        }

        composable(
            route = Screen.Baseline.route,
            arguments = listOf(navArgument("utenteId") { type = NavType.IntType })
        ) { backStackEntry ->
            val utenteId = backStackEntry.arguments?.getInt("utenteId") ?: return@composable
            // VM scopato a questo back-stack entry: ad ogni ingresso (cambio utente o
            // riesecuzione baseline) si ottiene un'istanza pulita, senza stato residuo.
            val baselineViewModel: BaselineViewModel =
                viewModel(viewModelStoreOwner = backStackEntry, factory = BaselineViewModel.Factory)
            BaselineScreen(
                utenteId = utenteId,
                viewModel = baselineViewModel,
                onNavigaTest = { tipo, sessioneId ->
                    navController.navigate(when (tipo) {
                        TipoTest.STABILITA -> Screen.TestStabilita.createRoute(sessioneId, "baseline")
                        TipoTest.REAZIONE -> Screen.TestReazione.createRoute(sessioneId, "baseline")
                        TipoTest.BERSAGLI -> Screen.TestBersagli.createRoute(sessioneId, "baseline")
                        TipoTest.PERCORSO -> Screen.TestPercorso.createRoute(sessioneId, "baseline")
                        TipoTest.CAMMINATA -> Screen.TestCamminata.createRoute(sessioneId, "baseline")
                    })
                },
                onCompletata = {
                    navController.navigate(Screen.Dashboard.createRoute(utenteId)) {
                        popUpTo(Screen.Baseline.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.Dashboard.route,
            arguments = listOf(navArgument("utenteId") { type = NavType.IntType })
        ) { backStackEntry ->
            val utenteId = backStackEntry.arguments?.getInt("utenteId") ?: return@composable
            DashboardScreen(
                utenteId = utenteId,
                themeMode = themeMode,
                onToggleTheme = onToggleTheme,
                onCambiaUtente = {
                    navController.navigate(Screen.ProfilePicker.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                },
                onRieseguiBaseline = {
                    navController.navigate(Screen.Baseline.createRoute(utenteId))
                },
                onCanIDrive = {
                    navController.navigate(Screen.CanIDrive.createRoute(utenteId))
                }
            )
        }

        composable(
            route = Screen.CanIDrive.route,
            arguments = listOf(navArgument("utenteId") { type = NavType.IntType })
        ) { backStackEntry ->
            val utenteId = backStackEntry.arguments?.getInt("utenteId") ?: return@composable
            // VM scopato a questo back-stack entry: ogni nuova prova "Can I Drive"
            // (anche dopo un cambio utente) parte da una sessione pulita.
            val canIDriveViewModel: CanIDriveViewModel =
                viewModel(viewModelStoreOwner = backStackEntry, factory = CanIDriveViewModel.Factory)
            CanIDriveScreen(
                utenteId = utenteId,
                viewModel = canIDriveViewModel,
                onNavigaTest = { tipo, sessioneId ->
                    navController.navigate(when (tipo) {
                        TipoTest.STABILITA -> Screen.TestStabilita.createRoute(sessioneId, "canidrive")
                        TipoTest.REAZIONE -> Screen.TestReazione.createRoute(sessioneId, "canidrive")
                        TipoTest.BERSAGLI -> Screen.TestBersagli.createRoute(sessioneId, "canidrive")
                        TipoTest.PERCORSO -> Screen.TestPercorso.createRoute(sessioneId, "canidrive")
                        TipoTest.CAMMINATA -> Screen.TestCamminata.createRoute(sessioneId, "canidrive")
                    })
                },
                onFine = {
                    navController.navigate(Screen.Dashboard.createRoute(utenteId)) {
                        popUpTo(Screen.CanIDrive.route) { inclusive = true }
                    }
                }
            )
        }

        // ===== TEST ROUTES =====
        composable(
            route = Screen.TestStabilita.route,
            arguments = listOf(
                navArgument("sessioneId") { type = NavType.IntType },
                navArgument("contesto") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val sessioneId = backStackEntry.arguments?.getInt("sessioneId") ?: return@composable
            val contesto = backStackEntry.arguments?.getString("contesto") ?: "baseline"
            val segna = rememberSegnaTestCompletato(navController, contesto, TipoTest.STABILITA)
            StabilitaScreen(sessioneId = sessioneId, onCompletato = { _, _, _ ->
                segna()
                navController.popBackStack()
            })
        }

        composable(
            route = Screen.TestReazione.route,
            arguments = listOf(
                navArgument("sessioneId") { type = NavType.IntType },
                navArgument("contesto") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val sessioneId = backStackEntry.arguments?.getInt("sessioneId") ?: return@composable
            val contesto = backStackEntry.arguments?.getString("contesto") ?: "baseline"
            val segna = rememberSegnaTestCompletato(navController, contesto, TipoTest.REAZIONE)
            ReazioneScreen(sessioneId = sessioneId, onCompletato = { _ ->
                segna()
                navController.popBackStack()
            })
        }

        composable(
            route = Screen.TestBersagli.route,
            arguments = listOf(
                navArgument("sessioneId") { type = NavType.IntType },
                navArgument("contesto") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val sessioneId = backStackEntry.arguments?.getInt("sessioneId") ?: return@composable
            val contesto = backStackEntry.arguments?.getString("contesto") ?: "baseline"
            val segna = rememberSegnaTestCompletato(navController, contesto, TipoTest.BERSAGLI)
            BersagliScreen(sessioneId = sessioneId, onCompletato = { _ ->
                segna()
                navController.popBackStack()
            })
        }

        composable(
            route = Screen.TestPercorso.route,
            arguments = listOf(
                navArgument("sessioneId") { type = NavType.IntType },
                navArgument("contesto") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val sessioneId = backStackEntry.arguments?.getInt("sessioneId") ?: return@composable
            val contesto = backStackEntry.arguments?.getString("contesto") ?: "baseline"
            val segna = rememberSegnaTestCompletato(navController, contesto, TipoTest.PERCORSO)
            PercorsoScreen(sessioneId = sessioneId, onCompletato = { _ ->
                segna()
                navController.popBackStack()
            })
        }

        composable(
            route = Screen.TestCamminata.route,
            arguments = listOf(
                navArgument("sessioneId") { type = NavType.IntType },
                navArgument("contesto") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val sessioneId = backStackEntry.arguments?.getInt("sessioneId") ?: return@composable
            val contesto = backStackEntry.arguments?.getString("contesto") ?: "baseline"
            val segna = rememberSegnaTestCompletato(navController, contesto, TipoTest.CAMMINATA)
            CamminataScreen(sessioneId = sessioneId, onCompletato = { _ ->
                segna()
                navController.popBackStack()
            })
        }
    }
    }
}

/**
 * Risolve il ViewModel condiviso del flusso corrente (baseline o can-i-drive) a partire
 * dal suo back-stack entry padre, così che i test richiamino la stessa istanza scopata
 * al flusso e non un singleton di Activity. Restituisce la callback di completamento.
 */
@Composable
private fun rememberSegnaTestCompletato(
    navController: NavHostController,
    contesto: String,
    tipo: TipoTest
): () -> Unit =
    if (contesto == "baseline") {
        val entry = remember(navController) { navController.getBackStackEntry(Screen.Baseline.route) }
        val vm: BaselineViewModel =
            viewModel(viewModelStoreOwner = entry, factory = BaselineViewModel.Factory)
        ({ vm.segnaCompletato(tipo) })
    } else {
        val entry = remember(navController) { navController.getBackStackEntry(Screen.CanIDrive.route) }
        val vm: CanIDriveViewModel =
            viewModel(viewModelStoreOwner = entry, factory = CanIDriveViewModel.Factory)
        ({ vm.segnaTestCompletato(tipo) })
    }