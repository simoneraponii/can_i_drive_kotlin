package com.raponisoftware.canidrive.ui.navigation

sealed class Screen(val route: String) {
    object ProfilePicker : Screen("profile_picker")
    object Baseline : Screen("baseline/{utenteId}") {
        fun createRoute(utenteId: Int) = "baseline/$utenteId"
    }
    object Dashboard : Screen("dashboard/{utenteId}") {
        fun createRoute(utenteId: Int) = "dashboard/$utenteId"
    }
    object CanIDrive : Screen("can_i_drive/{utenteId}") {
        fun createRoute(utenteId: Int) = "can_i_drive/$utenteId"
    }
    object TestStabilita : Screen("test_stabilita/{sessioneId}/{contesto}") {
        fun createRoute(sessioneId: Int, contesto: String = "baseline") = "test_stabilita/$sessioneId/$contesto"
    }
    object TestReazione : Screen("test_reazione/{sessioneId}/{contesto}") {
        fun createRoute(sessioneId: Int, contesto: String = "baseline") = "test_reazione/$sessioneId/$contesto"
    }
    object TestBersagli : Screen("test_bersagli/{sessioneId}/{contesto}") {
        fun createRoute(sessioneId: Int, contesto: String = "baseline") = "test_bersagli/$sessioneId/$contesto"
    }
    object TestPercorso : Screen("test_percorso/{sessioneId}/{contesto}") {
        fun createRoute(sessioneId: Int, contesto: String = "baseline") = "test_percorso/$sessioneId/$contesto"
    }
    object TestCamminata : Screen("test_camminata/{sessioneId}/{contesto}") {
        fun createRoute(sessioneId: Int, contesto: String = "baseline") = "test_camminata/$sessioneId/$contesto"
    }
}