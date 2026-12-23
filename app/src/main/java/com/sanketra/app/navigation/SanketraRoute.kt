package com.sanketra.app.navigation

/**
 * Navigation routes for the SANKETRA app.
 *
 * String routes keep navigation simple and easy to read in Phase 1.
 */
sealed class SanketraRoute(val route: String) {
    data object Home : SanketraRoute("home")
    data object Sos : SanketraRoute("sos")
    data object PrototypeStatus : SanketraRoute("prototype_status")
}
