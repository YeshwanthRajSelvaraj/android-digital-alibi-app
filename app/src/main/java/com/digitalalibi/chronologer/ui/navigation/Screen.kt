package com.digitalalibi.chronologer.ui.navigation

sealed class Screen(val route: String, val title: String) {
    object Dashboard : Screen("dashboard", "Dashboard")
    object Investigations : Screen("investigations", "Investigations")
    object Scanner : Screen("scanner", "Gallery Scanner")
    object Timeline : Screen("timeline", "Evidence Timeline")
    object Results : Screen("results", "Analysis Results")
    object Reports : Screen("reports", "Forensic Reports")
    object EvidenceDetail : Screen("evidence_detail/{evidenceId}", "Evidence Detail") {
        fun createRoute(evidenceId: String) = "evidence_detail/$evidenceId"
    }
}
