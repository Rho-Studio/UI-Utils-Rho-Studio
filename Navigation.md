<!--
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         Navigation.md
 * Author:       Rho Studio Engineering
 * Date:         2026-12-07
 * ============================================================================
-->

# Jetpack Navigation and Session Architecture Specification

## 1. Overview & Architecture Principles

Rho Studio UI utilizes **Jetpack Compose Navigation** structured around a **Single-Activity Architecture** (`MainActivity.kt`). The navigation model is engineered to support strict **Clean Architecture**, **Domain-Driven Design (DDD)**, and **Multi-Tier Dependency Injection** with Dagger 2.

### Core Principles

- **Single-Activity Host**: `MainActivity` serves as the single root host managing the global `NavController` and `NavHost`.
- **Type-Safe Route Contracts**: `AppRoute` in `:core:ui` defines serializable routes for login, home, profile, loan details, and balance. Navigation calls and backstack cleanup use route types rather than string literals.
- **Decoupled Composable Callbacks**: Feature Composables (`LoginScreen`, `HomeScreen`, `ProfileScreen`, `LoanDetailScreen`, `BalanceScreen`) never receive `NavController` directly. Instead, they expose explicit lambda callbacks such as `onProfileClick`, `onLoanClick`, `onBalanceClick`, `onBackClick`, and `onLogoutClick`, keeping navigation orchestration in the app host.
- **Session-Driven Routing**: Navigation between authentication boundaries is driven reactively by `SessionManager` and `SessionState` updates using `LaunchedEffect(isAuthenticated)`.
- **Tiered Dagger Scoping Integration**: ViewModels are provisioned dynamically based on the route scope (`AppScope` for pre-auth, `@UserScope` for authenticated flows).
- **Secure Memory Cleanup**: Logout teardown atomically destroys the `@UserScope` Dagger component to binary-purge Personally Identifiable Information (PII) from memory before navigating back to the login destination.

---

## 2. Navigation Graph & Destinations

The global navigation graph is defined in `MainActivity.kt` inside a Compose `NavHost` wrapped in a `Box` layout with frosted glass background overlays.

### Route Destinations Summary

| Route Contract | Destination Composable | Scope / DI Component | Access Level | Description |
| :--- | :--- | :--- | :--- | :--- |
| `OnboardingWelcomeRoute` | `OnboardingWelcomeScreen` | `AppComponent` (`@AppScope`) | Public / New User | Initial onboarding welcome screen featuring Rho Studio branding and entrance animations. |
| `ConsentNoticeRoute` | `ConsentNoticeRouteScreen` | `UserComponent` (`@UserScope`) | Public / New User | Privacy Notice & LFPDPPP express consent screen inside `RhoGlassCard` with dynamic `LazyColumn` scrolling. |
| `LoginRoute` | `LoginScreen` | `AppComponent` (`@AppScope`) | Public / Guest | Authentication entry point inside `RhoGlassCard` featuring email & password validation fields. |
| `KycFormRoute` | `KycFormRouteScreen` | `UserComponent` (`@UserScope`) | Authenticated / Pending Onboard | Identity Onboarding data collection form featuring inline Mexican RFC & CURP regex validation inside `RhoGlassCard`. |
| `KycSuccessRoute` | `KycSuccessScreen` | `UserComponent` (`@UserScope`) | Authenticated / Onboard Done | Onboarding completion confirmation screen presenting success badge inside `RhoGlassCard`. |
| `HomeRoute` | `HomeScreen` | `UserComponent` (`@UserScope`) | Authenticated | Primary landing dashboard. Hosts the header, frosted glass `TopNavigationBar` (Loans, Balance, Transfers, Cards), and `SelectedModuleView`. |
| `ProfileRoute` | `ProfileScreen` | `UserComponent` (`@UserScope`) | Authenticated | User profile management screen with avatar header, settings options, and logout trigger. |
| `LoanDetailRoute` | `LoanDetailScreen` | `UserComponent` (`@UserScope`) | Authenticated | Parameterized screen displaying specific loan contract details (`loanId`). |
| `BalanceRoute` | `BalanceScreen` | `UserComponent` (`@UserScope`) | Authenticated | Account balance overview screen displaying net liquidity, checking, and savings breakdowns. |

### 2.1 NavGraph Concept & Compose Architecture

In Jetpack Compose, the `NavHost` composable initializes and manages an internal **`NavGraph`** data structure. The trailing lambda passed to `NavHost { ... }` executes in the scope of `NavGraphBuilder`, which programmatically registers each `NavDestination` node into the root `NavGraph` object:

- **Host (`NavHost`)**: Container displaying the current active `NavDestination`.
- **Graph (`NavGraph`)**: Data structure holding all `NavDestination` nodes and their transitions (`navController.graph`).
- **Controller (`NavController`)**: Central coordinator orchestrating backstack manipulation and navigation calls.
- **Destinations (`NavDestination`)**: Nodes created by `composable<AppRoute.X> { ... }`.
- **Route (`AppRoute`)**: `@Serializable` type-safe contracts identifying destinations.

### 2.2 Navigation Destination Scoping vs. Reusable UI Composables

Following official Google Android Architecture recommendations ("Use ViewModels at screen level / destinations or graphs when using Jetpack Navigation; do not use ViewModels in reusable pieces of UI"), screens in Rho Studio UI follow a strict two-layer composable separation:

1. **Navigation Destination (`composable<AppRoute.X>`)**:
   The call site inside `MainActivity.kt` `NavHost` where the `ViewModel` is retrieved using the scoped Dagger factory (`ComponentManager.createUserComponent().viewModelFactory()`).

2. **Stateful Route Collector (`KycFormRouteScreen` / `ScreenRoute`)**:
   The screen-level state holder positioned at the navigation destination boundary. It collects UI state from the `ViewModel` via `collectAsStateWithLifecycle()` and handles navigation callback wiring.

3. **Stateless UI Composable (`KycFormScreen` / `Screen`)**:
   The pure UI layout rendering composable. It accepts raw state data (`uiState`) and event lambdas (`onSubmitKyc`) and contains zero references to ViewModels, Dagger components, or background coroutine scopes.

#### Architectural Benefits

- **Performance & Recomposition**: Stateless composables are marked as skippable by the Compose compiler, preventing unnecessary recompositions when state parameters remain unchanged.
- **Isolated Testability**: Stateless UI composables can be unit tested directly in JVM / `ComposeTestRule` by passing test state parameters without requiring ViewModels, Dagger graphs, or mock dispatchers.
- **IDE Preview Support**: Stateless composables can be rendered instantly in Android Studio `@Preview` for multiple UI states (`Initial`, `Loading`, `Error`) without triggering framework lifecycle exceptions.

---

## 3. High-Level Navigation Architecture

The diagram below illustrates how `MainActivity` coordinates session states, route destinations, Dagger component factories, and navigation callbacks, styled according to the **Rho Studio Design System**:

```mermaid
%%{init: {
  'theme': 'base',
  'themeVariables': {
    'primaryColor': '#D32F2F',
    'primaryTextColor': '#FFFFFF',
    'primaryBorderColor': '#D32F2F',
    'lineColor': '#D32F2F',
    'edgeLabelBackground': '#333333',
    'tertiaryColor': '#4A4A4A',
    'mainBkg': '#D32F2F',
    'nodeBorder': '#D32F2F',
    'clusterBkg': '#1E1E1E',
    'clusterBorder': '#D32F2F',
    'defaultLinkColor': '#D32F2F'
  }
}}%%
flowchart TD
    subgraph RootHost["MainActivity (Single Activity Host)"]
        SM["SessionManager (SSOT)"]
        LE["LaunchedEffect(isAuthenticated)"]
        NH["NavHost (startDestination)"]
    end

    subgraph PreAuthScope["AppScope (AppComponent)"]
        LoginVM["LoginViewModel"]
    end

    subgraph UserAuthScope["UserScope (UserComponent)"]
        HVM["HomeViewModel"]
        HeVM["HeaderViewModel"]
        PVM["ProfileViewModel"]
        LoanVM["LoanDetailViewModel"]
        BVM["BalanceViewModel"]
    end

    subgraph Destinations["Compose Destinations"]
        Login["AppRoute.LoginRoute<br/>(LoginScreen)"]
        Home["AppRoute.HomeRoute<br/>(HomeScreen)"]
        Profile["AppRoute.ProfileRoute<br/>(ProfileScreen)"]
        Loan["AppRoute.LoanDetailRoute(loanId)<br/>(LoanDetailScreen)"]
        Balance["AppRoute.BalanceRoute<br/>(BalanceScreen)"]
    end

    SM -->|"SessionState (Authenticated / Guest)"| LE
    LE -->|"navigate(HomeRoute) / navigate(LoginRoute)"| NH

    NH -->|"composable<LoginRoute>"| Login
    NH -->|"composable<HomeRoute>"| Home
    NH -->|"composable<ProfileRoute>"| Profile
    NH -->|"composable<LoanDetailRoute>"| Loan
    NH -->|"composable<BalanceRoute>"| Balance

    LoginVM -->|"Injected into"| Login
    HVM -->|"Injected into"| Home
    HeVM -->|"Injected into"| Home
    PVM -->|"Injected into"| Profile
    LoanVM -->|"Injected into"| Loan
    BVM -->|"Injected into"| Balance

    Home -->|"onProfileClick -> navigate(ProfileRoute)"| Profile
    Home -->|"onLoanClick(id) -> navigate(LoanDetailRoute(id))"| Loan
    Home -->|"onBalanceClick -> navigate(BalanceRoute)"| Balance
    Profile -->|"onBackClick () -> popBackStack()"| Home
    Profile -->|"onLogoutClick () -> profileViewModel.logout()"| SM

    %% Use contrasting shades from each source node class for readable arrows.
    linkStyle 0,1,2,3,4,5,6 stroke:#D32F2F,stroke-width:2px
    linkStyle 7,8,9,10,11,12 stroke:#9E9E9E,stroke-width:2px
    linkStyle 13,14,15,16,17 stroke:#BDBDBD,stroke-width:2px

    classDef rhoNode fill:#D32F2F,stroke:#FFFFFF,color:#FFFFFF,stroke-width:1.5px
    classDef darkNode fill:#333333,stroke:#D32F2F,color:#FFFFFF
    classDef featureNode fill:#4A4A4A,stroke:#D32F2F,color:#FFFFFF

    class SM,LE,NH rhoNode
    class LoginVM,LoanVM,HVM,HeVM,PVM,BVM darkNode
    class Login,Home,Profile,Loan,Balance featureNode

    style RootHost fill:#1E1E1E,stroke:#D32F2F,color:#FFFFFF
    style PreAuthScope fill:#2A2A2A,stroke:#D32F2F,color:#FFFFFF
    style UserAuthScope fill:#2A2A2A,stroke:#D32F2F,color:#FFFFFF
    style Destinations fill:#1E1E1E,stroke:#D32F2F,color:#FFFFFF
```

---

## 4. Navigation & Session Lifecycle Execution Flow

### 4.1 Reactive Side-Effect Navigation (`LaunchedEffect`)

In `MainActivity.kt`, a `LaunchedEffect` observes the `isAuthenticated` boolean state derived from `SessionManager.sessionState`. It navigates with serializable route objects and uses typed `popUpTo` destinations:

```kotlin
LaunchedEffect(isAuthenticated) {
    if (isAuthenticated) {
        navController.navigate(AppRoute.HomeRoute) {
            popUpTo<AppRoute.LoginRoute> { inclusive = true }
        }
    } else {
        loginViewModel.resetForm()
        ComponentManager.destroyUserComponent()

        navController.navigate(AppRoute.LoginRoute) {
            popUpTo<AppRoute.HomeRoute> { inclusive = true }
        }
    }
}
```

### 4.2 Security & Backstack Guarantees
1. **Login Success (`isAuthenticated == true`)**:
   - Navigates to `AppRoute.HomeRoute`.
   - Clears `AppRoute.LoginRoute` from the backstack (`popUpTo<AppRoute.LoginRoute> { inclusive = true }`).
   - Prevents users from returning to the login screen using the hardware/gesture back button.
2. **Logout Teardown (`isAuthenticated == false`)**:
   - Resets input fields in `LoginViewModel`.
   - Calls `ComponentManager.destroyUserComponent()`, clearing the `@UserScope` Dagger graph and freeing sensitive objects for garbage collection.
   - Navigates to `AppRoute.LoginRoute` and pops `AppRoute.HomeRoute` (`popUpTo<AppRoute.HomeRoute> { inclusive = true }`), preventing post-logout access to authenticated screens via back navigation.

### 4.3 Onboarding Flow Backstack Guarantees
1. **Welcome to Privacy Consent (`OnboardingWelcomeRoute` -> `ConsentNoticeRoute`)**:
   - Navigates to `ConsentNoticeRoute` with `popUpTo<AppRoute.OnboardingWelcomeRoute> { inclusive = true }`, popping the Welcome screen.
2. **Consent to Identity Onboarding (`ConsentNoticeRoute` -> `KycFormRoute`)**:
   - Navigates to `KycFormRoute` with `popUpTo<AppRoute.ConsentNoticeRoute> { inclusive = true }`, popping the Consent screen.
3. **Form to Success (`KycFormRoute` -> `KycSuccessRoute`)**:
   - Submitting valid identity data navigates to `KycSuccessRoute` with `popUpTo<AppRoute.KycFormRoute> { inclusive = true }`. Pressing the system Back button on `KycSuccessScreen` will not return the user to the form.
4. **Success to Home Handoff (`KycSuccessRoute` -> `HomeRoute`)**:
   - Tapping "Ir al Inicio" completes onboarding, refreshes session status, and navigates to `HomeRoute` with `popUpTo<AppRoute.OnboardingWelcomeRoute> { inclusive = true }`, clearing all onboarding routes from the backstack.

---

## 5. Navigation & Logout Interaction Sequence

The sequence diagram below details the interaction between the user UI actions, `NavController`, `SessionManager`, and Dagger `ComponentManager`, styled using the **Rho Red theme**:

```mermaid
%%{init: {
  'theme': 'base',
  'themeVariables': {
    'primaryColor': '#D32F2F',
    'primaryTextColor': '#FFFFFF',
    'primaryBorderColor': '#FFFFFF',
    'lineColor': '#D32F2F',
    'secondaryColor': '#333333',
    'tertiaryColor': '#4A4A4A',
    'actorBkg': '#D32F2F',
    'actorBorder': '#FFFFFF',
    'actorTextColor': '#FFFFFF',
    'actorLineColor': '#D32F2F',
    'signalColor': '#D32F2F',
    'signalTextColor': '#FFFFFF',
    'labelBoxBkgColor': '#333333',
    'labelBoxBorderColor': '#D32F2F',
    'labelTextColor': '#FFFFFF',
    'loopTextColor': '#FFFFFF',
    'noteBorderColor': '#D32F2F',
    'noteBkgColor': '#4A4A4A',
    'noteTextColor': '#FFFFFF',
    'sequenceNumberColor': '#FFFFFF'
  }
}}%%
sequenceDiagram
    autonumber
    actor User
    participant Nav as NavController
    participant Home as HomeScreen
    participant Profile as ProfileScreen
    participant PVM as ProfileViewModel
    participant SM as SessionManager
    participant CM as ComponentManager
    participant Login as LoginScreen

    User->>Home: 1. Taps user avatar / profile in header
    Home->>Nav: 2. Executes onProfileClick callback -> navigate(ProfileRoute)
    Nav->>Profile: 3. Pushes ProfileRoute onto backstack & renders ProfileScreen
    User->>Profile: 4. Taps "Log Out" option in settings menu
    Profile->>PVM: 5. Triggers onLogoutClick callback -> profileViewModel.logout()
    PVM->>SM: 6. Executes LogoutUseCase -> SessionState.Guest
    SM-->>User: 7. SessionState updates (isAuthenticated = false)
    Note over Nav,CM: MainActivity LaunchedEffect(isAuthenticated) reacts to logout
    PVM->>CM: 8. ComponentManager.destroyUserComponent() (Purges @UserScope PII)
    Nav->>Login: 9. navigate(LoginRoute) { popUpTo<HomeRoute> { inclusive = true } }
    Nav-->>User: 10. Displays LoginScreen with empty backstack
```

---

## 6. In-Screen Navigation: Frosted Glass Capsule Tabs (`TopNavigationBar`)

In addition to destination-based routing, `HomeScreen` implements **in-screen tab navigation** using `TopNavigationBar.kt`.

### 6.1 Architectural Separation
- **Screen Destinations (`NavHost`)**: Used for app-level flows (`LoginRoute`, `HomeRoute`, `ProfileRoute`) and authenticated detail screens (`LoanDetailRoute`, `BalanceRoute`).
- **Module Tabs (`TopNavigationBar`)**: Used inside `HomeScreen` to switch active dashboard modules without altering the navigation backstack or destroying the home state.

`TopNavigationBar` does not navigate between `NavHost` destinations: its tab callback calls `HomeViewModel.selectTab(tabId)` and updates the content within `HomeScreen`. Screen-level navigation is owned by `MainActivity`, which uses the typed `AppRoute` contracts for destinations, callbacks, and backstack operations.

```mermaid
%%{init: {
  'theme': 'base',
  'themeVariables': {
    'primaryColor': '#D32F2F',
    'primaryTextColor': '#FFFFFF',
    'primaryBorderColor': '#D32F2F',
    'lineColor': '#D32F2F',
    'classText': '#FFFFFF',
    'classBorder': '#D32F2F',
    'classBackground': '#333333',
    'tertiaryColor': '#4A4A4A'
  }
}}%%
classDiagram
    direction TB

    class MainActivity {
        +NavController navController
        +typed NavHost
    }

    class AppRoute {
        <<sealed interface>>
    }

    class LoginRoute
    class HomeRoute
    class ProfileRoute
    class LoanDetailRoute {
        +loanId: String
    }
    class BalanceRoute

    class HomeScreen {
        +HomeViewModel homeViewModel
        +HeaderViewModel headerViewModel
        +ThemeManager themeManager
        +onProfileClick()
        +onLoanClick(loanId)
        +onBalanceClick()
    }

    class PageHeader {
        +onOpenThemePanel()
        +onProfileClick()
    }

    class TopNavigationBar {
        +items: TopNavItem list
        +selectedItemId: String
        +onTabSelected(tabId)
    }

    class SelectedModuleView {
        +selectedTabId: String
        +onLoanClick(loanId)
        +onBalanceClick()
    }

    class PageFooter {
        +onLogoutClick()
    }

    class ThemeSidePanel {
        +isOpen: Boolean
        +currentThemeMode: ThemeMode
    }

    class HomeViewModel {
        +selectedTabId: StateFlow
        +services: StateFlow
        +selectTab(tabId)
        +logout()
    }

    class HeaderViewModel
    class ThemeManager

    AppRoute <|.. LoginRoute
    AppRoute <|.. HomeRoute
    AppRoute <|.. ProfileRoute
    AppRoute <|.. LoanDetailRoute
    AppRoute <|.. BalanceRoute

    MainActivity ..> AppRoute : typed startDestination and backstack
    MainActivity ..> LoginRoute : composable<LoginRoute>
    MainActivity ..> HomeRoute : composable<HomeRoute>
    MainActivity ..> ProfileRoute : composable<ProfileRoute>
    MainActivity ..> LoanDetailRoute : composable<LoanDetailRoute>
    MainActivity ..> BalanceRoute : composable<BalanceRoute>
    MainActivity ..> HomeScreen : renders HomeRoute
    HomeScreen ..> MainActivity : profile, loan, and balance callbacks

    HomeScreen *-- PageHeader : composes
    HomeScreen *-- TopNavigationBar : composes
    HomeScreen *-- SelectedModuleView : composes
    HomeScreen *-- PageFooter : composes
    HomeScreen *-- ThemeSidePanel : overlays when open

    PageHeader ..> HeaderViewModel : reads header state
    PageHeader ..> ThemeManager : theme actions
    TopNavigationBar ..> HomeViewModel : selectTab(tabId)
    HomeViewModel ..> SelectedModuleView : publishes tab and service state
    PageFooter ..> HomeViewModel : logout()
    SelectedModuleView ..> HomeScreen : loan and balance callbacks

    style MainActivity fill:#D32F2F,stroke:#FFFFFF,color:#FFFFFF,stroke-width:1.5px
    style AppRoute fill:#333333,stroke:#D32F2F,color:#FFFFFF
    style LoginRoute fill:#333333,stroke:#D32F2F,color:#FFFFFF
    style HomeRoute fill:#333333,stroke:#D32F2F,color:#FFFFFF
    style ProfileRoute fill:#333333,stroke:#D32F2F,color:#FFFFFF
    style LoanDetailRoute fill:#333333,stroke:#D32F2F,color:#FFFFFF
    style BalanceRoute fill:#333333,stroke:#D32F2F,color:#FFFFFF
    style HomeScreen fill:#D32F2F,stroke:#FFFFFF,color:#FFFFFF,stroke-width:1.5px
    style PageHeader fill:#4A4A4A,stroke:#D32F2F,color:#FFFFFF
    style TopNavigationBar fill:#4A4A4A,stroke:#D32F2F,color:#FFFFFF
    style SelectedModuleView fill:#4A4A4A,stroke:#D32F2F,color:#FFFFFF
    style PageFooter fill:#4A4A4A,stroke:#D32F2F,color:#FFFFFF
    style ThemeSidePanel fill:#4A4A4A,stroke:#D32F2F,color:#FFFFFF
    style HomeViewModel fill:#333333,stroke:#D32F2F,color:#FFFFFF
    style HeaderViewModel fill:#333333,stroke:#D32F2F,color:#FFFFFF
    style ThemeManager fill:#333333,stroke:#D32F2F,color:#FFFFFF
```

### 6.2 TopNavigationBar Implementation Highlights
- **Frosted Glass Container**: Translucent tinted background (`rho_red` with alpha opacity) featuring glassmorphic specular borders and floating elevation shadow.
- **Capsule Tab Selection**: Pill-shaped capsule tabs with smooth color animation (`animateColorAsState`).
- **Unidirectional Callback**: Delegates tab clicks (`onTabSelected`) to `HomeViewModel.selectTab(tabId)`, which updates `selectedTabId` in `HomeViewModel`.

---

## 7. Testing & Verification

The navigation system is validated using both unit and instrumented integration test suites:

| Test Suite | Location | Target | Description |
| :--- | :--- | :--- | :--- |
| `RouteSerializationTest` | `:core:ui` | Route contracts | Verifies serialization/deserialization of all five `AppRoute` destinations, including the `loanId` payload. |
| `LoanDetailViewModelTest` | `:features:loans` | Loan detail state | Verifies the selected loan ID is exposed through state. |
| `BalanceViewModelTest` | `:features:balance` | Balance state | Verifies the sample total, checking, and savings state values. |
| `HomeScreenIntegrationTest` | `:features:home` | Navigation Integration | Validates state synchronization, tab selection, and header profile click propagation. |
| `TopNavigationBarIntegrationTest` | `:app` | Compose UI Integration | Tests rendering of top navigation bar tabs, touch interaction, and active tab color transitions. |
| `SessionManagerTest` | `:core:data` | Session & Auth Flow | Verifies atomic state transitions between `Checking`, `Authenticated`, and `Guest`. |

---

## 8. Future Work: Modularizing NavGraph Builder Across Feature Modules

As the Rho Studio application grows with additional feature modules (`:features:loans`, `:features:balance`, `:features:transfers`, `:features:cards`), the central `NavHost` builder in `MainActivity.kt` can be decoupled into feature-specific extension functions on **`NavGraphBuilder`**.

### 8.1 Feature Extension Pattern (`NavGraphBuilder`)

Each feature module exports its own `NavGraphBuilder` extension function, maintaining complete encapsulation over its destinations, ViewModel provisioning, and screen arguments.

#### Example: Loans Feature Extension (`:features:loans`)
```kotlin
package com.rho.studio.ui.features.loans.navigation

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.rho.studio.ui.core.ui.navigation.AppRoute
import com.rho.studio.ui.features.loans.LoanDetailScreen
import com.rho.studio.ui.features.loans.LoanDetailViewModel

/**
 * Encapsulates the Loans navigation subgraph within the :features:loans module.
 */
fun NavGraphBuilder.loansGraph(
    navController: NavController,
    userFactoryProvider: () -> ViewModelProvider.Factory,
) {
    composable<AppRoute.LoanDetailRoute> { backStackEntry ->
        val loanViewModel: LoanDetailViewModel = viewModel(factory = userFactoryProvider())
        val route: AppRoute.LoanDetailRoute = backStackEntry.toRoute()

        LoanDetailScreen(
            loanId = route.loanId,
            viewModel = loanViewModel,
            onBackClick = { navController.popBackStack() },
        )
    }
}
```

#### Example: Balance Feature Extension (`:features:balance`)
```kotlin
package com.rho.studio.ui.features.balance.navigation

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.rho.studio.ui.core.ui.navigation.AppRoute
import com.rho.studio.ui.features.balance.BalanceScreen
import com.rho.studio.ui.features.balance.BalanceViewModel

/**
 * Encapsulates the Balance navigation subgraph within the :features:balance module.
 */
fun NavGraphBuilder.balanceGraph(
    navController: NavController,
    userFactoryProvider: () -> ViewModelProvider.Factory,
) {
    composable<AppRoute.BalanceRoute> {
        val balanceViewModel: BalanceViewModel = viewModel(factory = userFactoryProvider())

        BalanceScreen(
            viewModel = balanceViewModel,
            onBackClick = { navController.popBackStack() },
        )
    }
}
```

### 8.2 Clean Host Delegation (`MainActivity.kt`)

With feature extensions in place, the root `NavHost` in `MainActivity.kt` becomes an expressive high-level orchestrator:

```kotlin
NavHost(
    navController = navController,
    startDestination = if (isAuthenticated) AppRoute.HomeRoute else AppRoute.LoginRoute,
) {
    authGraph(navController, appFactory)
    homeGraph(navController, userFactoryProvider = { ComponentManager.createUserComponent().viewModelFactory() })
    profileGraph(navController, userFactoryProvider = { ComponentManager.createUserComponent().viewModelFactory() })
    loansGraph(navController, userFactoryProvider = { ComponentManager.createUserComponent().viewModelFactory() })
    balanceGraph(navController, userFactoryProvider = { ComponentManager.createUserComponent().viewModelFactory() })
}
```

---
**[Rho.Studio®](https://rho.studio/) Engineering Department**  - Contact [alexis.tercero@rho.studio](mailto:alexis.tercero@rho.studio)