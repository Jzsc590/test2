package com.palmettodentalstudio.smile.core.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.palmettodentalstudio.smile.feature.appointments.AppointmentDetailScreen
import com.palmettodentalstudio.smile.feature.appointments.AppointmentsListScreen
import com.palmettodentalstudio.smile.feature.assessment.AppointmentRequestScreen
import com.palmettodentalstudio.smile.feature.assessment.AssessmentStartScreen
import com.palmettodentalstudio.smile.feature.assessment.AssessmentViewModel
import com.palmettodentalstudio.smile.feature.assessment.ConcernsScreen
import com.palmettodentalstudio.smile.feature.assessment.ConfirmationScreen
import com.palmettodentalstudio.smile.feature.assessment.ContactScreen
import com.palmettodentalstudio.smile.feature.assessment.GoalsScreen
import com.palmettodentalstudio.smile.feature.assessment.HistoryScreen
import com.palmettodentalstudio.smile.feature.assessment.OptionsScreen
import com.palmettodentalstudio.smile.feature.assessment.PreviewScreen
import com.palmettodentalstudio.smile.feature.assessment.ReviewScreen
import com.palmettodentalstudio.smile.feature.assessment.photos.PhotosScreen
import com.palmettodentalstudio.smile.feature.assessment.pricing.PricingScreen
import com.palmettodentalstudio.smile.feature.emergency.EmergencyQuestionsScreen
import com.palmettodentalstudio.smile.feature.emergency.EmergencyResultScreen
import com.palmettodentalstudio.smile.feature.emergency.EmergencyStartScreen
import com.palmettodentalstudio.smile.feature.emergency.EmergencyViewModel
import com.palmettodentalstudio.smile.feature.home.HomeRoute
import com.palmettodentalstudio.smile.feature.onboarding.OnboardingRoute
import com.palmettodentalstudio.smile.feature.services.ArticleDetailScreen
import com.palmettodentalstudio.smile.feature.services.ExploreScreen
import com.palmettodentalstudio.smile.feature.services.ServiceDetailScreen
import com.palmettodentalstudio.smile.feature.settings.AccessibilityScreen
import com.palmettodentalstudio.smile.feature.settings.LanguageScreen
import com.palmettodentalstudio.smile.feature.settings.PrivacyScreen
import com.palmettodentalstudio.smile.feature.settings.SettingsScreen
import com.palmettodentalstudio.smile.feature.settings.TermsScreen
import com.palmettodentalstudio.smile.feature.splash.SplashRoute
import com.palmettodentalstudio.smile.feature.staff.StaffDashboardScreen
import com.palmettodentalstudio.smile.feature.staff.StaffDashboardViewModel
import com.palmettodentalstudio.smile.feature.staff.StaffLeadDetailScreen
import com.palmettodentalstudio.smile.feature.staff.StaffLeadsScreen
import com.palmettodentalstudio.smile.feature.staff.StaffLoginScreen
import com.palmettodentalstudio.smile.feature.staff.StaffPreviewsScreen
import com.palmettodentalstudio.smile.feature.staff.StaffSettingsScreen
import com.palmettodentalstudio.smile.feature.staff.StaffTasksScreen

private const val ASSESSMENT_GRAPH_ROUTE = "assessment_graph"
private const val EMERGENCY_GRAPH_ROUTE = "emergency_graph"

@Composable
fun PalmettoNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashRoute(
                onNavigateToOnboarding = {
                    navController.navigate(Routes.ONBOARDING) { popUpTo(Routes.SPLASH) { inclusive = true } }
                },
                onNavigateToHome = {
                    navController.navigate(Routes.HOME) { popUpTo(Routes.SPLASH) { inclusive = true } }
                },
            )
        }

        composable(Routes.ONBOARDING) {
            OnboardingRoute(
                onFinished = {
                    navController.navigate(Routes.HOME) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
                },
            )
        }

        composable(Routes.HOME) {
            HomeRoute(
                onStartAssessment = { navController.navigate(Routes.ASSESSMENT_START) },
                onEmergency = { navController.navigate(Routes.EMERGENCY_START) },
                onRequestAppointment = { navController.navigate(Routes.APPOINTMENTS) },
                onExploreServices = { navController.navigate(Routes.EXPLORE) },
                onViewPricing = { navController.navigate(Routes.ASSESSMENT_PRICING) },
                onAskQuestion = { navController.navigate(Routes.ASSESSMENT_START) },
                onServiceSelected = { id -> navController.navigate(Routes.serviceDetail(id)) },
                onOpenLanguage = { navController.navigate(Routes.LANGUAGE) },
            )
        }

        composable(Routes.EXPLORE) {
            ExploreScreen(
                onServiceSelected = { id -> navController.navigate(Routes.serviceDetail(id)) },
                onArticleSelected = { id -> navController.navigate(Routes.articleDetail(id)) },
            )
        }

        composable(
            route = Routes.SERVICE_DETAIL,
            arguments = listOf(navArgument(Routes.ARG_SERVICE_ID) { type = NavType.StringType }),
        ) {
            ServiceDetailScreen(onStartAssessment = { navController.navigate(Routes.ASSESSMENT_START) })
        }

        composable(
            route = Routes.ARTICLE_DETAIL,
            arguments = listOf(navArgument(Routes.ARG_ARTICLE_ID) { type = NavType.StringType }),
        ) {
            ArticleDetailScreen()
        }

        composable(Routes.APPOINTMENTS) {
            AppointmentsListScreen(
                onAppointmentSelected = { id -> navController.navigate(Routes.appointmentDetail(id)) },
                onRequestAppointment = { navController.navigate(Routes.ASSESSMENT_START) },
            )
        }

        composable(
            route = Routes.APPOINTMENT_DETAIL,
            arguments = listOf(navArgument(Routes.ARG_APPOINTMENT_ID) { type = NavType.StringType }),
        ) {
            AppointmentDetailScreen()
        }

        composable(Routes.MORE) {
            SettingsScreen(
                onOpenLanguage = { navController.navigate(Routes.LANGUAGE) },
                onOpenPrivacy = { navController.navigate(Routes.PRIVACY) },
                onOpenTerms = { navController.navigate(Routes.TERMS) },
                onOpenAccessibility = { navController.navigate(Routes.ACCESSIBILITY) },
                onOpenStaffLogin = { navController.navigate(Routes.STAFF_LOGIN) },
            )
        }

        composable(Routes.LANGUAGE) { LanguageScreen() }
        composable(Routes.PRIVACY) { PrivacyScreen() }
        composable(Routes.TERMS) { TermsScreen() }
        composable(Routes.ACCESSIBILITY) { AccessibilityScreen() }

        // --- Smile assessment nested graph: one shared AssessmentViewModel for every step ---
        navigation(startDestination = Routes.ASSESSMENT_START, route = ASSESSMENT_GRAPH_ROUTE) {

            composable(Routes.ASSESSMENT_START) { entry ->
                val viewModel = entry.assessmentViewModel(navController)
                AssessmentStartScreen(viewModel = viewModel, onContinue = { navController.navigate(Routes.ASSESSMENT_CONCERNS) })
            }

            composable(Routes.ASSESSMENT_CONCERNS) { entry ->
                val viewModel = entry.assessmentViewModel(navController)
                ConcernsScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onContinue = { navController.navigate(Routes.ASSESSMENT_GOALS) },
                    onSaveAndExit = { navController.navigateAndClearAssessment(Routes.HOME) },
                )
            }

            composable(Routes.ASSESSMENT_GOALS) { entry ->
                val viewModel = entry.assessmentViewModel(navController)
                GoalsScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onContinue = { navController.navigate(Routes.ASSESSMENT_HISTORY) },
                    onSaveAndExit = { navController.navigateAndClearAssessment(Routes.HOME) },
                )
            }

            composable(Routes.ASSESSMENT_HISTORY) { entry ->
                val viewModel = entry.assessmentViewModel(navController)
                HistoryScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onContinue = { navController.navigate(Routes.ASSESSMENT_PHOTOS) },
                    onSaveAndExit = { navController.navigateAndClearAssessment(Routes.HOME) },
                )
            }

            composable(Routes.ASSESSMENT_PHOTOS) { entry ->
                val viewModel = entry.assessmentViewModel(navController)
                PhotosScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onContinue = { navController.navigate(Routes.ASSESSMENT_PREVIEW) },
                    onSaveAndExit = { navController.navigateAndClearAssessment(Routes.HOME) },
                    onOpenPrivacyNotice = { navController.navigate(Routes.PRIVACY) },
                )
            }

            composable(Routes.ASSESSMENT_PREVIEW) { entry ->
                val viewModel = entry.assessmentViewModel(navController)
                PreviewScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onContinue = { navController.navigate(Routes.ASSESSMENT_OPTIONS) },
                    onSaveAndExit = { navController.navigateAndClearAssessment(Routes.HOME) },
                )
            }

            composable(Routes.ASSESSMENT_OPTIONS) { entry ->
                val viewModel = entry.assessmentViewModel(navController)
                OptionsScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onContinue = { navController.navigate(Routes.ASSESSMENT_PRICING) },
                    onSaveAndExit = { navController.navigateAndClearAssessment(Routes.HOME) },
                )
            }

            composable(Routes.ASSESSMENT_PRICING) { entry ->
                val viewModel = entry.assessmentViewModel(navController)
                PricingScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onContinue = { navController.navigate(Routes.ASSESSMENT_CONTACT) },
                    onSaveAndExit = { navController.navigateAndClearAssessment(Routes.HOME) },
                )
            }

            composable(Routes.ASSESSMENT_CONTACT) { entry ->
                val viewModel = entry.assessmentViewModel(navController)
                ContactScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onContinue = { navController.navigate(Routes.ASSESSMENT_APPOINTMENT) },
                    onSaveAndExit = { navController.navigateAndClearAssessment(Routes.HOME) },
                )
            }

            composable(Routes.ASSESSMENT_APPOINTMENT) { entry ->
                val viewModel = entry.assessmentViewModel(navController)
                AppointmentRequestScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onContinue = { navController.navigate(Routes.ASSESSMENT_REVIEW) },
                    onSaveAndExit = { navController.navigateAndClearAssessment(Routes.HOME) },
                )
            }

            composable(Routes.ASSESSMENT_REVIEW) { entry ->
                val viewModel = entry.assessmentViewModel(navController)
                ReviewScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onSubmitted = { navController.navigate(Routes.ASSESSMENT_CONFIRMATION) },
                    onSaveAndExit = { navController.navigateAndClearAssessment(Routes.HOME) },
                    onEditStep = { step ->
                        val route = when (step) {
                            1 -> Routes.ASSESSMENT_CONCERNS
                            2 -> Routes.ASSESSMENT_GOALS
                            4 -> Routes.ASSESSMENT_PHOTOS
                            8 -> Routes.ASSESSMENT_CONTACT
                            else -> Routes.ASSESSMENT_CONCERNS
                        }
                        navController.navigate(route)
                    },
                )
            }

            composable(Routes.ASSESSMENT_CONFIRMATION) {
                ConfirmationScreen(onReturnHome = { navController.navigateAndClearAssessment(Routes.HOME) })
            }
        }

        // --- Emergency triage nested graph ---
        navigation(startDestination = Routes.EMERGENCY_START, route = EMERGENCY_GRAPH_ROUTE) {

            composable(Routes.EMERGENCY_START) { entry ->
                val viewModel = entry.emergencyViewModel(navController)
                EmergencyStartScreen(viewModel = viewModel, onContinue = { navController.navigate(Routes.EMERGENCY_QUESTIONS) })
            }

            composable(Routes.EMERGENCY_QUESTIONS) { entry ->
                val viewModel = entry.emergencyViewModel(navController)
                EmergencyQuestionsScreen(viewModel = viewModel, onContinue = { navController.navigate(Routes.EMERGENCY_RESULT) })
            }

            composable(Routes.EMERGENCY_RESULT) { entry ->
                val viewModel = entry.emergencyViewModel(navController)
                EmergencyResultScreen(
                    viewModel = viewModel,
                    onDone = {
                        navController.navigate(Routes.HOME) { popUpTo(EMERGENCY_GRAPH_ROUTE) { inclusive = true } }
                    },
                )
            }
        }

        // --- Staff area (authenticated) ---
        composable(Routes.STAFF_LOGIN) {
            StaffLoginScreen(
                onLoggedIn = {
                    navController.navigate(Routes.STAFF_DASHBOARD) { popUpTo(Routes.STAFF_LOGIN) { inclusive = true } }
                },
            )
        }

        composable(Routes.STAFF_DASHBOARD) {
            StaffAuthGate(navController) {
                StaffDashboardScreen(
                    onOpenLeads = { navController.navigate(Routes.STAFF_LEADS) },
                    onOpenTasks = { navController.navigate(Routes.STAFF_TASKS) },
                    onOpenPreviews = { navController.navigate(Routes.STAFF_PREVIEWS) },
                    onOpenSettings = { navController.navigate(Routes.STAFF_SETTINGS) },
                    onSignedOut = {
                        navController.navigate(Routes.STAFF_LOGIN) { popUpTo(Routes.STAFF_DASHBOARD) { inclusive = true } }
                    },
                )
            }
        }

        composable(Routes.STAFF_LEADS) {
            StaffAuthGate(navController) {
                StaffLeadsScreen(onLeadSelected = { id -> navController.navigate(Routes.staffLeadDetail(id)) })
            }
        }

        composable(
            route = Routes.STAFF_LEAD_DETAIL,
            arguments = listOf(navArgument(Routes.ARG_LEAD_ID) { type = NavType.StringType }),
        ) {
            StaffAuthGate(navController) { StaffLeadDetailScreen() }
        }

        composable(Routes.STAFF_TASKS) {
            StaffAuthGate(navController) { StaffTasksScreen() }
        }

        composable(Routes.STAFF_PREVIEWS) {
            StaffAuthGate(navController) { StaffPreviewsScreen() }
        }

        composable(Routes.STAFF_SETTINGS) {
            StaffAuthGate(navController) {
                StaffSettingsScreen(
                    onSignedOut = {
                        navController.navigate(Routes.STAFF_LOGIN) { popUpTo(Routes.STAFF_DASHBOARD) { inclusive = true } }
                    },
                )
            }
        }
    }
}

/**
 * Scopes [AssessmentViewModel] to the assessment nested graph's own
 * back-stack entry (not the individual step's entry) so every step shares
 * one instance and its in-memory state, matching the multi-step wizard
 * described in the product spec.
 */
@Composable
private fun NavBackStackEntry.assessmentViewModel(navController: NavHostController): AssessmentViewModel {
    val parentEntry = remember(this) { navController.getBackStackEntry(ASSESSMENT_GRAPH_ROUTE) }
    return hiltViewModel(parentEntry)
}

@Composable
private fun NavBackStackEntry.emergencyViewModel(navController: NavHostController): EmergencyViewModel {
    val parentEntry = remember(this) { navController.getBackStackEntry(EMERGENCY_GRAPH_ROUTE) }
    return hiltViewModel(parentEntry)
}

private fun NavHostController.navigateAndClearAssessment(route: String) {
    navigate(route) { popUpTo(ASSESSMENT_GRAPH_ROUTE) { inclusive = true } }
}

/**
 * Route-level guard for every staff/* destination: routes here still exist
 * in the nav graph for a logged-out user, but render the login screen
 * instead of any patient data. The real access control is Postgres RLS
 * (see supabase/schema.sql) — this is a UX guard, not the security boundary.
 */
@Composable
private fun StaffAuthGate(
    navController: NavHostController,
    content: @Composable () -> Unit,
) {
    val dashboardViewModel: StaffDashboardViewModel = hiltViewModel()
    val session by dashboardViewModel.session.collectAsStateWithLifecycle()
    if (session == null) {
        StaffLoginScreen(
            onLoggedIn = {
                navController.navigate(Routes.STAFF_DASHBOARD) { popUpTo(Routes.STAFF_LOGIN) { inclusive = true } }
            },
        )
    } else {
        content()
    }
}
