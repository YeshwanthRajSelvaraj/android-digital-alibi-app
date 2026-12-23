package com.digitalalibi.chronologer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.digitalalibi.chronologer.data.repository.ForensicRepository
import com.digitalalibi.chronologer.ui.dashboard.DashboardScreen
import com.digitalalibi.chronologer.ui.dashboard.DashboardViewModel
import com.digitalalibi.chronologer.ui.detail.EvidenceDetailScreen
import com.digitalalibi.chronologer.ui.detail.EvidenceDetailViewModel
import com.digitalalibi.chronologer.ui.investigation.InvestigationScreen
import com.digitalalibi.chronologer.ui.investigation.InvestigationViewModel
import com.digitalalibi.chronologer.ui.reports.ReportsScreen
import com.digitalalibi.chronologer.ui.reports.ReportsViewModel
import com.digitalalibi.chronologer.ui.results.InvestigationResultsScreen
import com.digitalalibi.chronologer.ui.results.InvestigationResultsViewModel
import com.digitalalibi.chronologer.ui.scanner.GalleryScannerScreen
import com.digitalalibi.chronologer.ui.scanner.GalleryScannerViewModel
import com.digitalalibi.chronologer.ui.timeline.EvidenceTimelineScreen
import com.digitalalibi.chronologer.ui.timeline.EvidenceTimelineViewModel

@Composable
fun AppNavGraph(
    navController: NavHostController,
    repository: ForensicRepository
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route
    ) {
        composable(Screen.Dashboard.route) {
            val viewModel = androidx.lifecycle.viewmodel.compose.viewModel {
                DashboardViewModel(repository)
            }
            DashboardScreen(
                viewModel = viewModel,
                onNavigateToInvestigations = { navController.navigate(Screen.Investigations.route) },
                onNavigateToScanner = { navController.navigate(Screen.Scanner.route) },
                onNavigateToTimeline = { navController.navigate(Screen.Timeline.route) },
                onNavigateToResults = { navController.navigate(Screen.Results.route) },
                onNavigateToReports = { navController.navigate(Screen.Reports.route) },
                onNavigateToDetail = { evidenceId ->
                    navController.navigate(Screen.EvidenceDetail.createRoute(evidenceId))
                }
            )
        }

        composable(Screen.Investigations.route) {
            val viewModel = androidx.lifecycle.viewmodel.compose.viewModel {
                InvestigationViewModel(repository)
            }
            InvestigationScreen(
                viewModel = viewModel,
                onSelectInvestigation = { id ->
                    // Return to dashboard with selected investigation
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Scanner.route) {
            val viewModel = androidx.lifecycle.viewmodel.compose.viewModel {
                GalleryScannerViewModel(repository)
            }
            GalleryScannerScreen(
                viewModel = viewModel,
                onNavigateToTimeline = {
                    navController.navigate(Screen.Timeline.route) {
                        popUpTo(Screen.Dashboard.route)
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Timeline.route) {
            val viewModel = androidx.lifecycle.viewmodel.compose.viewModel {
                EvidenceTimelineViewModel(repository)
            }
            EvidenceTimelineScreen(
                viewModel = viewModel,
                onNavigateToDetail = { evidenceId ->
                    navController.navigate(Screen.EvidenceDetail.createRoute(evidenceId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Results.route) {
            val viewModel = androidx.lifecycle.viewmodel.compose.viewModel {
                InvestigationResultsViewModel(repository)
            }
            InvestigationResultsScreen(
                viewModel = viewModel,
                onNavigateToDetail = { evidenceId ->
                    navController.navigate(Screen.EvidenceDetail.createRoute(evidenceId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Reports.route) {
            val context = androidx.compose.ui.platform.LocalContext.current
            val viewModel = androidx.lifecycle.viewmodel.compose.viewModel {
                ReportsViewModel(context, repository)
            }
            ReportsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EvidenceDetail.route,
            arguments = listOf(navArgument("evidenceId") { type = NavType.StringType })
        ) { backStackEntry ->
            val evidenceId = backStackEntry.arguments?.getString("evidenceId") ?: ""
            val viewModel = androidx.lifecycle.viewmodel.compose.viewModel(key = evidenceId) {
                EvidenceDetailViewModel(evidenceId, repository)
            }
            EvidenceDetailScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
