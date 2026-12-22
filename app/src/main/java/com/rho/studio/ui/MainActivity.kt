/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ==========================================================================
 * File:         MainActivity.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-03
 * ==========================================================================
 * Description:
 *      The primary entry point for the RHO Studio application, migrated to 
 *      pure Jetpack Compose.
 *      Screen Assembly: Built LoginScreen, HomeScreen, and ProfileScreen.
 *      Main Entry Point: Migrated MainActivity to ComponentActivity.
 *      Navigation: Implemented NavHost for routing based on SessionManager state.
 *      Dagger Scoping: Orchestrates UserComponent lifecycle, ensuring data cleanup
 *      on logout via ComponentManager.
 *      State Management: Uses StateFlow with collectAsState() for Compose compatibility.
 * ==========================================================================
 */
package com.rho.studio.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.rho.studio.ui.core.data.manager.SessionManager
import com.rho.studio.ui.core.data.manager.ThemeManager
import com.rho.studio.ui.core.domain.model.SessionState
import com.rho.studio.ui.core.ui.navigation.AppRoute
import com.rho.studio.ui.core.ui.theme.UITheme
import com.rho.studio.ui.di.ComponentManager
import com.rho.studio.ui.features.auth.LoginScreen
import com.rho.studio.ui.features.auth.LoginViewModel
import com.rho.studio.ui.features.balance.BalanceScreen
import com.rho.studio.ui.features.balance.BalanceViewModel
import com.rho.studio.ui.features.home.HomeScreen
import com.rho.studio.ui.features.home.HomeViewModel
import com.rho.studio.ui.features.loans.LoanDetailScreen
import com.rho.studio.ui.features.loans.LoanDetailViewModel
import com.rho.studio.ui.features.onboarding.ConsentNoticeRouteScreen
import com.rho.studio.ui.features.onboarding.KycFormRouteScreen
import com.rho.studio.ui.features.onboarding.KycSuccessScreen
import com.rho.studio.ui.features.onboarding.OnboardingViewModel
import com.rho.studio.ui.features.onboarding.OnboardingWelcomeScreen
import com.rho.studio.ui.features.profile.ProfileScreen
import com.rho.studio.ui.features.profile.ProfileViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

class MainActivity : ComponentActivity() {

    /**
     * # Dependency Injection Integration
     * Field injection of SessionManager and ThemeManager.
     * Ensures the class is provisioned by the Dagger CoreComponent.
     */
    @Inject
    lateinit var sessionManager: SessionManager

    @Inject
    lateinit var themeManager: ThemeManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Bootstrapping: Connects the Activity to the Dagger dependency graph.
        ComponentManager.getAppComponent().inject(this)

        /**
         * # Reactive Error Feedback
         * Globally collects infrastructure errors and displays them as Toasts, 
         * regardless of the current navigation destination.
         */
        lifecycleScope.launch {
            sessionManager.error.collect { error ->
                error?.let {
                    Toast.makeText(this@MainActivity, it, Toast.LENGTH_LONG).show()
                    sessionManager.clearError()
                }
            }
        }

        setContent {
            val themeMode by themeManager.themeMode.collectAsState()
            UITheme(themeMode = themeMode) {
                MainContent()
            }
        }
    }

    @Composable
    private fun MainContent() {
        val navController = rememberNavController()

        /**
         * # Sealed State Management
         * Uses a sealed class (SessionState) instead of simple booleans to prevent
         * illegal UI states and ensure the UI is always a reflection of the session truth.
         */
        val sessionState by sessionManager.sessionState.collectAsState()
        val isOnboardingCompleted by sessionManager.isOnboardingCompleted.collectAsState()
        val isLoading by sessionManager.isLoading.collectAsState()

        val isSessionChecked = sessionState !is SessionState.Uninitialized && sessionState !is SessionState.Checking
        val isAuthenticated = sessionState is SessionState.Authenticated

        if (!isSessionChecked) {
            LoadingScreen()
            return
        }

        val startDestination = if (isAuthenticated) AppRoute.HomeRoute else AppRoute.OnboardingWelcomeRoute

        /**
         * # Reactive ViewModel Provisioning
         * Utilizes Compose-native viewModel() pattern to avoid race conditions.
         * LoginViewModel is sourced from the persistent AppScope.
         */
        val appFactory = ComponentManager.getAppComponent().viewModelFactory()
        val loginViewModel: LoginViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = appFactory)

        /** side effect observer that executes navigation
         * and lifecycle logic in response to authentication state transitions.**/
        LaunchedEffect(isAuthenticated) {
            if (isAuthenticated) {
                if (!isOnboardingCompleted) {
                    navController.navigate(AppRoute.KycFormRoute) {
                        popUpTo<AppRoute.LoginRoute> { inclusive = true }
                    }
                } else {
                    navController.navigate(AppRoute.HomeRoute) {
                        popUpTo<AppRoute.LoginRoute> { inclusive = true }
                    }
                }
            } else {
                loginViewModel.resetForm()

                /**
                 * # Secure Session Isolation
                 * Atomically destroys the authenticated dependency graph on logout,
                 * ensuring PII (Personally Identifiable Information) is binary-purged from memory.
                 */
                ComponentManager.destroyUserComponent()

                navController.navigate(AppRoute.OnboardingWelcomeRoute) {
                    popUpTo<AppRoute.HomeRoute> { inclusive = true }
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = startDestination,
            ) { // <--- NavGraphBuilder scope constructing the NavGraph
                composable<AppRoute.LoginRoute> {
                    LoginScreen(viewModel = loginViewModel)
                }
                composable<AppRoute.HomeRoute> {
                    /**
                     * # Tiered DI Scoping
                     * ViewModels are provided by the dynamic UserComponent,
                     * which only exists while the user is actively authenticated.
                     */
                    val userFactory = ComponentManager.createUserComponent().viewModelFactory()
                    val homeViewModel: HomeViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = userFactory)
                    val headerViewModel: com.rho.studio.ui.core.ui.headers.HeaderViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = userFactory)

                    HomeScreen(
                        homeViewModel = homeViewModel,
                        headerViewModel = headerViewModel,
                        themeManager = themeManager,
                        onProfileClick = { navController.navigate(AppRoute.ProfileRoute) },
                        onLoanClick = { loanId ->
                            navController.navigate(AppRoute.LoanDetailRoute(loanId = loanId))
                        },
                        onBalanceClick = {
                            navController.navigate(AppRoute.BalanceRoute)
                        },
                    )
                }
                composable<AppRoute.ProfileRoute> {
                    val userFactory = ComponentManager.createUserComponent().viewModelFactory()
                    val profileViewModel: ProfileViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = userFactory)

                    ProfileScreen(
                        viewModel = profileViewModel,
                        onBackClick = { navController.popBackStack() },
                        onLogoutClick = { profileViewModel.logout() },
                    )
                }
                composable<AppRoute.LoanDetailRoute> { backStackEntry ->
                    val userFactory = ComponentManager.createUserComponent().viewModelFactory()
                    val loanViewModel: LoanDetailViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = userFactory)
                    val route: AppRoute.LoanDetailRoute = backStackEntry.toRoute()

                    LoanDetailScreen(
                        loanId = route.loanId,
                        viewModel = loanViewModel,
                        onBackClick = { navController.popBackStack() },
                    )
                }
                composable<AppRoute.BalanceRoute> {
                    val userFactory = ComponentManager.createUserComponent().viewModelFactory()
                    val balanceViewModel: BalanceViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = userFactory)

                    BalanceScreen(
                        viewModel = balanceViewModel,
                        onBackClick = { navController.popBackStack() },
                    )
                }
                composable<AppRoute.OnboardingWelcomeRoute> {
                    OnboardingWelcomeScreen(
                        onGetStartedClick = {
                            navController.navigate(AppRoute.ConsentNoticeRoute) {
                                popUpTo<AppRoute.OnboardingWelcomeRoute> { inclusive = true }
                            }
                        },
                    )
                }
                composable<AppRoute.ConsentNoticeRoute> {
                    val userFactory = ComponentManager.createUserComponent().viewModelFactory()
                    val onboardingViewModel: OnboardingViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = userFactory)

                    ConsentNoticeRouteScreen(
                        viewModel = onboardingViewModel,
                        onConsentGranted = {
                            navController.navigate(AppRoute.LoginRoute) {
                                popUpTo<AppRoute.ConsentNoticeRoute> { inclusive = true }
                            }
                        },
                    )
                }
                composable<AppRoute.KycFormRoute> {
                    val userFactory = ComponentManager.createUserComponent().viewModelFactory()
                    val onboardingViewModel: OnboardingViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = userFactory)

                    KycFormRouteScreen(
                        viewModel = onboardingViewModel,
                        onSubmitKycSuccess = {
                            navController.navigate(AppRoute.KycSuccessRoute) {
                                popUpTo<AppRoute.KycFormRoute> { inclusive = true }
                            }
                        },
                    )
                }
                composable<AppRoute.KycSuccessRoute> {
                    val userFactory = ComponentManager.createUserComponent().viewModelFactory()
                    val onboardingViewModel: OnboardingViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = userFactory)

                    KycSuccessScreen(
                        onCompleteOnboarding = {
                            onboardingViewModel.completeOnboarding()
                            sessionManager.refreshOnboardingStatus()
                            navController.navigate(AppRoute.HomeRoute) {
                                popUpTo<AppRoute.KycSuccessRoute> { inclusive = true }
                            }
                        },
                    )
                }
            }

            if (isLoading) {
                LoadingOverlay()
            }
        }
    }

    @Composable
    private fun LoadingScreen() {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }

    @Composable
    private fun LoadingOverlay() {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        sessionManager.cleanup()
    }
}