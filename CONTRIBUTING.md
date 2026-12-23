<!--
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         CONTRIBUTING.md
 * Author:       Rho Studio Engineering
 * Date:         2026-12-08
 * Project:      Rho Studio UI Android Application
 * ============================================================================
-->

# Architecture and Feature Contribution Guide: Rho Studio UI

Welcome to the Rho Studio UI engineering contribution guide. This document outlines the standards, workflow steps, and architectural requirements for adding new feature modules, screens, and business logic to the codebase.

---

## 1. Architectural Principles & Modular Vision

Rho Studio UI is built with **Jetpack Compose** following **Single-Activity Architecture**, **Clean Architecture**, and **Domain-Driven Design (DDD)**. 

### Key Architectural Guidelines
- **Multi-Module Feature Isolation**: Each screen/feature area lives in an independent subproject (`:features:auth`, `:features:home`, `:features:profile`, `:features:loans`, `:features:balance`, `:features:onboarding`).
- **Type-Safe Routing & Modular Subgraphs**: All navigation contracts are declared as `@Serializable AppRoute` types in `:core:ui`. String route literals are strictly prohibited. Each feature module exports a `NavGraphBuilder` extension function (e.g. `onboardingNavGraph()`, `authNavGraph()`), decoupling `MainActivity.kt`.
- **Two-Layer Composable Separation**: Following Google Android Architecture recommendations, screens are split into a **Stateful Route Collector** (`ScreenRouteScreen`) at the navigation destination boundary and a **Stateless UI Composable** (`Screen`) for high recomposition performance, JVM testability, and IDE `@Preview` support.
- **Fast-Path Cold Start Performance**: `SessionRepositoryImpl` implements an `@Volatile` in-memory `cachedOnboardingCompleted` fast-path memory cache, eliminating asynchronous DataStore disk I/O on cold launch for returning users and accelerating Time-To-Interactive (TTI).
- **Pure Dagger 2 Scoping**: Loose coupling using Component Dependencies (`CoreComponent` -> `AppComponent` / `@UserScope` `UserComponent`).
- **Unidirectional Data Flow (UDF)**: UI states are driven by `StateFlow` streams; user interactions flow upward via event callbacks.

---

## 2. Feature Implementation Workflow (Step-by-Step)

When adding a new feature (e.g. `Transfers` or `Cards`), follow this **Inside-Out Sequence**:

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
    subgraph Step1["Step 1: Route Contract (:core:ui)"]
        R["@Serializable object NewFeatureRoute : AppRoute"]
    end

    subgraph Step2["Step 2: Domain Layer (:core:domain)"]
        M["Domain Entities"]
        U["BaseUseCase<P, R> Interactor"]
    end

    subgraph Step3["Step 3: Feature Module (:features:newfeature)"]
        VM["NewFeatureViewModel : BaseViewModel"]
        MOD["NewFeatureModule (@IntoMap Dagger)"]
        SCR["NewFeatureRouteScreen (Stateful Collector)<br/>NewFeatureScreen (Stateless Composable)"]
    end

    subgraph Step4["Step 4: DI & Subgraph Host Integration (:app)"]
        UC["Register NewFeatureModule in UserComponent"]
        NAV["Export newFeatureNavGraph() & Register in NavHost"]
    end

    Step1 --> Step2
    Step2 --> Step3
    Step3 --> Step4

    linkStyle default stroke:#D32F2F,stroke-width:2px

    classDef rhoNode fill:#D32F2F,stroke:#FFFFFF,color:#FFFFFF,stroke-width:1.5px
    classDef darkNode fill:#333333,stroke:#D32F2F,color:#FFFFFF
    classDef featureNode fill:#4A4A4A,stroke:#D32F2F,color:#FFFFFF

    class R rhoNode
    class M,U,VM,MOD darkNode
    class SCR,UC,NAV featureNode

    style Step1 fill:#1E1E1E,stroke:#D32F2F,color:#FFFFFF
    style Step2 fill:#2A2A2A,stroke:#D32F2F,color:#FFFFFF
    style Step3 fill:#1E1E1E,stroke:#D32F2F,color:#FFFFFF
    style Step4 fill:#2A2A2A,stroke:#D32F2F,color:#FFFFFF
```

---

### Step 1: Declare Type-Safe Route Contract (`:core:ui`)
Add your feature destination to `AppRoute` in `com.rho.studio.ui.core.ui.navigation.Routes`:

```kotlin
@Serializable
data object NewFeatureRoute : AppRoute

// Or if passing parameters:
@Serializable
data class NewDetailRoute(val itemId: String) : AppRoute
```

---

### Step 2: Domain Layer (`:core:domain`)
1. **Define Entities**: Create immutable Kotlin data classes in `core:domain` (e.g. `Transfer.kt`).
2. **Define Repository Contracts**: Add an interface in `core:domain/repository`.
3. **Create Interactor**: Inherit from `BaseUseCase<P, R>`:
   ```kotlin
   class ProcessTransferUseCase @Inject constructor(
       private val repository: TransferRepository
   ) : BaseUseCase<TransferRequest, TransferResult>() {
       override suspend fun execute(parameters: TransferRequest): TransferResult {
           return repository.processTransfer(parameters)
       }
   }
   ```
   * **Rule**: Zero Android framework dependencies (`Context`, `Bundle`, etc.).
   * **Rule**: Must be unit-testable using Kotlinx Coroutines Test.

---

### Step 3: Feature Module Creation (`:features:newfeature`)
1. **Module Gradle Setup**: Add `include(":features:newfeature")` in `settings.gradle.kts` and create `features/newfeature/build.gradle.kts`.
2. **ViewModel**: Extend `BaseViewModel` and inject constructor parameters:
   ```kotlin
   class NewFeatureViewModel @Inject constructor(
       private val processTransferUseCase: ProcessTransferUseCase
   ) : BaseViewModel() {
       private val _state = MutableStateFlow<NewUiState>(NewUiState.Initial)
       val state: StateFlow<NewUiState> = _state.asStateFlow()
   }
   ```
3. **Dagger Multibinding**: Create a Dagger module binding the ViewModel:
   ```kotlin
   @Module
   abstract class NewFeatureModule {
       @Binds
       @IntoMap
       @ViewModelKey(NewFeatureViewModel::class)
       abstract fun bindNewFeatureViewModel(viewModel: NewFeatureViewModel): ViewModel
   }
   ```
4. **Two-Layer Composable Separation**:
   - **Stateless UI Composable (`NewFeatureScreen.kt`)**: Render UI components inside `RhoGlassCard` over `rhoGlassBackground()`. Accept immutable state parameters (`uiState`) and event lambdas (`onAction`). Contain zero references to ViewModels, Dagger components, or Coroutine scopes.
   - **Stateful Route Collector (`NewFeatureRouteScreen.kt`)**: Position at the destination boundary. Collect state from `NewFeatureViewModel` using `collectAsStateWithLifecycle()` and pass state down to the stateless composable.

---

### Step 4: DI & Feature Navigation Subgraph Integration (`:app` & `:features:newfeature`)
1. **Add Project Dependency**: Add `implementation(project(path = ":features:newfeature"))` to `app/build.gradle.kts`.
2. **UserComponent Binding**: Include `NewFeatureModule::class` in `@UserScope` `UserComponent.kt`:
   ```kotlin
   @UserScope
   @Component(
       dependencies = [CoreComponent::class],
       modules = [
           HomeModule::class, ProfileModule::class, LoansModule::class,
           BalanceModule::class, NewFeatureModule::class, UIModule::class
       ]
   )
   interface UserComponent
   ```
3. **Export Feature Navigation Subgraph (`:features:newfeature:navigation`)**:
   Create `NewFeatureNavGraph.kt` in your feature module exporting a `NavGraphBuilder` extension function:
   ```kotlin
   package com.rho.studio.ui.features.newfeature.navigation

   import androidx.lifecycle.ViewModelProvider
   import androidx.navigation.NavController
   import androidx.navigation.NavGraphBuilder
   import androidx.navigation.compose.composable
   import com.rho.studio.ui.core.ui.navigation.AppRoute
   import com.rho.studio.ui.features.newfeature.NewFeatureRouteScreen
   import com.rho.studio.ui.features.newfeature.NewFeatureViewModel

   /**
    * Encapsulates the New Feature navigation subgraph within :features:newfeature.
    */
   fun NavGraphBuilder.newFeatureNavGraph(
       navController: NavController,
       userFactoryProvider: () -> ViewModelProvider.Factory,
   ) {
       composable<AppRoute.NewFeatureRoute> {
           val viewModel: NewFeatureViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = userFactoryProvider())
           NewFeatureRouteScreen(
               viewModel = viewModel,
               onBackClick = { navController.popBackStack() },
           )
       }
   }
   ```
4. **Delegate Host Subgraph Registration (`MainActivity.kt`)**:
   Invoke your feature subgraph extension inside `MainActivity.kt` `NavHost`:
   ```kotlin
   NavHost(
       navController = navController,
       startDestination = startDestination,
   ) {
       ...
       newFeatureNavGraph(
           navController = navController,
           userFactoryProvider = { ComponentManager.createUserComponent().viewModelFactory() },
       )
   }
   ```
   ```

---

## 3. Dependency Injection Standards (Pure Dagger 2)

Respect multi-tier component scope boundaries:
- **`CoreComponent` (@Singleton)**: Infrastructure (DataStore, Firebase, SessionManager).
- **`AppComponent` (@AppScope)**: Pre-authentication logic (`LoginViewModel`).
- **`UserComponent` (@UserScope)**: Authenticated session logic (`HomeVM`, `ProfileVM`, `LoanVM`, `BalanceVM`).

> [!WARNING]
> Never inject a `@UserScope` dependency into a `@Singleton` or `@AppScope` class. This violates session isolation and causes memory leaks.

---

## 4. UI Layer Guidelines

### 4.1 BaseViewModel
All ViewModels **must** extend `BaseViewModel`:
- `isLoading`: Built-in StateFlow for loading spinners.
- `launchWithLoading { ... }`: Executes suspend blocks with automated progress state toggles.
- `handleError(e)`: Standardized error state handling.

### 4.2 Decoupled Screen Callbacks
Do **not** pass `NavController` into feature screen composables. Screen composables accept explicit lambdas:
```kotlin
@Composable
fun NewFeatureScreen(
    viewModel: NewFeatureViewModel,
    onBackClick: () -> Unit,
    onItemClick: (String) -> Unit,
)
```

---

## 5. Security & PII Protection
- **Encrypted Persistence**: Any Personal Identifiable Information (PII) must be stored in encrypted storage or Tink DataStore.
- **Binary Teardown**: Logout actions must call `ComponentManager.destroyUserComponent()`, setting `@UserScope` instances to `null` to purge user data from memory.

---

## 6. Testing Requirements

Prior to submitting Pull Requests, ensure all quality gates pass:

1. **Stateful Fakes for Data/Domain**: Use `FakeSessionRepository` and `FakeAuthRepository` in test suites.
2. **Route Serialization**: Add test cases to `RouteSerializationTest.kt` for new `AppRoute` destinations.
3. **DI Graph Audit**: Ensure `DaggerGraphTest.kt` verifies your new ViewModel multibinding.
4. **Command Check**:
   ```bash
   # Run all unit test suites
   ./gradlew test

   # Verify full debug build compilation
   ./gradlew :app:assembleDebug
   ```

---

**[Rho.Studio®](https://rho.studio/) Engineering Department** — Contact [alexis.tercero@rho.studio](mailto:alexis.tercero@rho.studio)
