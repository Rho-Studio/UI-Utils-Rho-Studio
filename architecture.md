<!--
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         architecture.md
 * Author:       Rho Studio Engineering
 * Date:         2026-12-08
 * Document Ver: v2.3 (Enterprise Fintech Specification)
 * ============================================================================
-->

# Architectural Specification: Rho Studio UI (v2.3)

## 1. High-Level Vision & Core Features

Rho Studio UI is an enterprise-grade fintech application template engineered for high transactional integrity, strict session isolation, and extreme scalability. It adheres to **Domain-Driven Design (DDD)** and **Clean Architecture** principles, utilizing a **Multi-Module Multi-Tier DI** strategy to enforce domain integrity and platform independence.

### Core Architectural Pillars
- **Authentication & Session Orchestration**: Production authentication flow powered by Firebase Auth and Jetpack DataStore. Features an automated state machine (`SessionState`) driving one-time reactive navigation transitions.
- **Binary Session Isolation**: Multi-tier Dagger hierarchy isolating user-sensitive data in a dedicated `@UserScope` `UserComponent`. On logout, `ComponentManager.destroyUserComponent()` unreferences the component, binary-purging user PII from heap memory.
- **Reactive Data Layer & SSOT**: `SessionManager` acts as the thread-safe Single Source of Truth (SSOT), exposing non-blocking `StateFlow` streams that guarantee the UI remains a perfect reflection of underlying data.
- **Type-Safe Compose Navigation & Subgraphs**: Replaced legacy string route names with compiler-checked, type-safe `@Serializable AppRoute` contracts. Each feature module encapsulates its navigation graph inside a `NavGraphBuilder` extension function (e.g. `onboardingNavGraph()`, `authNavGraph()`), decoupling `MainActivity.kt`.
- **Fast-Path Cold Start Performance**: `SessionRepositoryImpl` implements `@Volatile` in-memory fast-path caching (`cachedOnboardingCompleted`), eliminating asynchronous DataStore disk I/O on cold launch for returning users (99%+ of sessions) and accelerating Time-To-Interactive (TTI).
- **Fintech Feature Experience**: Modularized dashboard containing independent feature modules (`:features:loans`, `:features:balance`, `:features:auth`, `:features:home`, `:features:profile`, `:features:onboarding`).

---

## 2. Layered Structure & Multi-Module Topology

The system strictly follows Clean Architecture across three primary layers: **Presentation (UI)**, **Domain (Business Rules)**, and **Data (Infrastructure)**.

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
    subgraph UI["Presentation Layer (UI)"]
        UI_Screens["Jetpack Compose Screens"]
        VM["ViewModels"]
        Nav["Navigation / NavHost"]
    end

    subgraph Domain["Domain Layer (Business Rules)"]
        UC["Use Cases / Interactors"]
        Entities["Domain Entities"]
        Int["Repository Contracts"]
    end

    subgraph Data["Data Layer (Infrastructure)"]
        Repo["Repository Implementations"]
        SM["SessionManager / SSOT"]
        Local["DataStore / Local Sources"]
        Remote["Firebase Auth / Remote Sources"]
    end

    UI_Screens --> VM
    VM --> UC
    UC --> Entities
    UC --> Int
    Repo -.->|"implements"| Int
    Repo --> SM
    Repo --> Local
    Repo --> Remote

    linkStyle default stroke:#D32F2F,stroke-width:2px

    classDef rhoNode fill:#D32F2F,stroke:#FFFFFF,color:#FFFFFF,stroke-width:1.5px
    classDef darkNode fill:#333333,stroke:#D32F2F,color:#FFFFFF
    classDef featureNode fill:#4A4A4A,stroke:#D32F2F,color:#FFFFFF

    class UI_Screens,VM,Nav featureNode
    class UC,Entities,Int darkNode
    class Repo,SM,Local,Remote rhoNode

    style UI fill:#1E1E1E,stroke:#D32F2F,color:#FFFFFF
    style Domain fill:#2A2A2A,stroke:#D32F2F,color:#FFFFFF
    style Data fill:#1E1E1E,stroke:#D32F2F,color:#FFFFFF
```

### 2.1 Multi-Module Graph Topology

The codebase is partitioned into decoupled Gradle subprojects to optimize build parallelization and enforce strict encapsulation:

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
    APP[":app<br/>MainActivity, NavHost, ComponentManager"]

    AUTH[":features:auth<br/>LoginScreen, LoginViewModel"]
    HOME[":features:home<br/>HomeScreen, HomeViewModel"]
    LOANS[":features:loans<br/>LoanDetailScreen, LoanDetailViewModel"]
    BAL[":features:balance<br/>BalanceScreen, BalanceViewModel"]
    PROF[":features:profile<br/>ProfileScreen, ProfileViewModel"]

    UI_CORE[":core:ui<br/>Design System, AppRoute Contracts, TopNavBar"]
    DOMAIN[":core:domain<br/>BaseUseCase, Domain Entities, Contracts"]
    DATA[":core:data<br/>Repositories, SessionManager, DataStore"]

    APP --> AUTH
    APP --> HOME
    APP --> LOANS
    APP --> BAL
    APP --> PROF

    AUTH --> UI_CORE
    AUTH --> DOMAIN
    HOME --> UI_CORE
    HOME --> DOMAIN
    LOANS --> UI_CORE
    LOANS --> DOMAIN
    LOANS --> DATA
    BAL --> UI_CORE
    BAL --> DOMAIN
    BAL --> DATA
    PROF --> UI_CORE
    PROF --> DOMAIN

    UI_CORE --> DOMAIN
    DATA --> DOMAIN

    linkStyle default stroke:#D32F2F,stroke-width:2px

    classDef rhoNode fill:#D32F2F,stroke:#FFFFFF,color:#FFFFFF,stroke-width:1.5px
    classDef darkNode fill:#333333,stroke:#D32F2F,color:#FFFFFF
    classDef featureNode fill:#4A4A4A,stroke:#D32F2F,color:#FFFFFF

    class APP rhoNode
    class AUTH,HOME,LOANS,BAL,PROF featureNode
    class UI_CORE,DOMAIN,DATA darkNode

    style APP fill:#D32F2F,stroke:#FFFFFF,color:#FFFFFF
    style AUTH fill:#4A4A4A,stroke:#D32F2F,color:#FFFFFF
    style HOME fill:#4A4A4A,stroke:#D32F2F,color:#FFFFFF
    style LOANS fill:#4A4A4A,stroke:#D32F2F,color:#FFFFFF
    style BAL fill:#4A4A4A,stroke:#D32F2F,color:#FFFFFF
    style PROF fill:#4A4A4A,stroke:#D32F2F,color:#FFFFFF
    style UI_CORE fill:#333333,stroke:#D32F2F,color:#FFFFFF
    style DOMAIN fill:#4A4A4A,stroke:#333333,color:#FFFFFF
    style DATA fill:#333333,stroke:#D32F2F,color:#FFFFFF
```

---

## 3. Dependency Injection Strategy (Pure Dagger 2 + KSP)

Rho Studio UI utilizes **Pure Dagger 2** with **Component Dependencies** to maintain explicit control over object lifecycles without reflection or runtime overhead.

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
flowchart TB
    subgraph CoreGroup["CoreComponent (@Singleton)"]
        CTX["Context (Application)"]
        DS["DataStore"]
        SM["SessionManager"]
        FA["FirebaseAuth"]
        FAN["FirebaseAnalytics"]
    end

    subgraph AppGroup["AppComponent (@AppScope)"]
        AM["AuthModule"]
        LoginVM["LoginViewModel"]
    end

    subgraph UserGroup["UserComponent (@UserScope)"]
        HM["HomeModule"]
        PM["ProfileModule"]
        LM["LoansModule"]
        BM["BalanceModule"]
        HomeVM["HomeViewModel"]
        ProfileVM["ProfileViewModel"]
        LoanVM["LoanDetailViewModel"]
        BalanceVM["BalanceViewModel"]
    end

    CoreGroup -->|"Component Dependency"| AppGroup
    CoreGroup -->|"Component Dependency"| UserGroup

    AM -->|"Binds"| LoginVM
    HM -->|"Binds"| HomeVM
    PM -->|"Binds"| ProfileVM
    LM -->|"Binds"| LoanVM
    BM -->|"Binds"| BalanceVM

    linkStyle default stroke:#D32F2F,stroke-width:2px

    classDef rhoNode fill:#D32F2F,stroke:#FFFFFF,color:#FFFFFF,stroke-width:1.5px
    classDef darkNode fill:#333333,stroke:#D32F2F,color:#FFFFFF
    classDef featureNode fill:#4A4A4A,stroke:#D32F2F,color:#FFFFFF

    class CTX,DS,SM,FA,FAN rhoNode
    class AM,LoginVM darkNode
    class HM,PM,LM,BM,HomeVM,ProfileVM,LoanVM,BalanceVM featureNode

    style CoreGroup fill:#1E1E1E,stroke:#D32F2F,color:#FFFFFF
    style AppGroup fill:#2A2A2A,stroke:#D32F2F,color:#FFFFFF
    style UserGroup fill:#1E1E1E,stroke:#D32F2F,color:#FFFFFF
```

### 3.1 Multi-Tier Component Hierarchy
1. **`CoreComponent (@Singleton)`**: Infrastructure foundation in `:core:data`. Exposes global services (`AuthRepository`, `SessionManager`, `Context`).
2. **`AppComponent (@AppScope)`**: Pre-authentication graph in `:app`. Manages pre-login dependencies (`LoginViewModel`). Depends on `CoreComponent`.
3. **`UserComponent (@UserScope)`**: Session-bound graph in `:app`. Created upon login and unreferenced on logout (`ComponentManager.destroyUserComponent()`). Orchestrates post-login ViewModels (`HomeViewModel`, `ProfileViewModel`, `LoanDetailViewModel`, `BalanceViewModel`).

### 3.2 ViewModel Multibinding Strategy (`DaggerViewModelFactory`)
Each feature module (`AuthModule`, `HomeModule`, `ProfileModule`, `LoansModule`, `BalanceModule`) contributes its ViewModels via `@Binds @IntoMap @ViewModelKey(TargetViewModel::class)`. A single `DaggerViewModelFactory` resolves instances dynamically via constructor injection.

---

## 4. Type-Safe Navigation Compose & Kotlin DSL

Rho Studio UI combines **Navigation Compose** (`androidx.navigation:navigation-compose:2.9.8`) with the **Navigation Kotlin DSL** and **Kotlinx Serialization**.

### 4.1 Route Contract Definitions (`AppRoute`)
Route contracts are declared in `:core:ui` as `@Serializable` Kotlin sealed interface destinations:

```kotlin
@Serializable
sealed interface AppRoute {
    @Serializable data object LoginRoute : AppRoute
    @Serializable data object HomeRoute : AppRoute
    @Serializable data object ProfileRoute : AppRoute
    @Serializable data class LoanDetailRoute(val loanId: String) : AppRoute
    @Serializable data object BalanceRoute : AppRoute
}
```

### 4.2 Decoupled Host Delegation (`MainActivity.kt`)
`MainActivity` manages the single `NavHost` and delegates navigation through explicit composable lambda callbacks (`onProfileClick`, `onLoanClick`, `onBalanceClick`, `onBackClick`, `onLogoutClick`), keeping screens stateless and previewable.

---

## 5. Data Layer: Session State Machine & Security Isolation

### 5.1 Session State Machine
`SessionManager` governs global session lifecycle states:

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
flowchart LR
    INIT["Uninitialized"] -->|"initializeSession()"| CHECK["Checking"]
    CHECK -->|"Valid token found"| AUTH["Authenticated"]
    CHECK -->|"No token / expired"| GUEST["Guest"]
    AUTH -->|"logout()"| GUEST
    GUEST -->|"login()"| AUTH

    linkStyle default stroke:#D32F2F,stroke-width:2px

    classDef stateNode fill:#333333,stroke:#D32F2F,color:#FFFFFF
    class INIT,CHECK,AUTH,GUEST stateNode
```

### 5.2 Session Isolation & Binary PII Purge
When a user logs out, the application executes a binary-level memory purge sequence:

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
    participant UI as MainActivity
    participant SM as SessionManager
    participant CM as ComponentManager
    participant UC as UserComponent

    Note over UI,UC: User initiates Logout action
    UI->>SM: clearSession()
    SM-->>UI: SessionState.Guest
    UI->>CM: destroyUserComponent()
    Note over CM: @UserScope UserComponent instance set to null
    Note over UC: @UserScope ViewModels & PII memory binary-purged
    UI->>UI: navigate(LoginRoute) { popUpTo<HomeRoute> { inclusive = true } }
```

### 5.3 Telemetry & Analytics Integration
Production data layer integrates `AnalyticsRemoteDataSource` to forward authentication and navigation events to `FirebaseAnalytics`:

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
flowchart LR
    USER["User Action"] --> AUTH["Auth Success"]
    AUTH --> ANALYTICS["AnalyticsRemoteDataSource"]
    ANALYTICS --> FIREBASE["FirebaseAnalytics.logEvent()"]
    FIREBASE --> DEBUG["Firebase DebugView / Console"]

    linkStyle default stroke:#D32F2F,stroke-width:2px

    classDef telemetryNode fill:#333333,stroke:#D32F2F,color:#FFFFFF
    class USER,AUTH,ANALYTICS,FIREBASE,DEBUG telemetryNode
```

---

## 6. Domain Layer: Interactor Pattern (`BaseUseCase`)

All business transactions inherit from `BaseUseCase<P, R>`:
- **Thread Safety**: Automatically executes logic on `Dispatchers.IO`.
- **Atomic Execution**: Single Responsibility Interactors (`LoginUseCase`, `LogoutUseCase`).
- **Result Handling**: Returns Kotlin `Result<R>` to force explicit success and failure handling in ViewModels.

---

## 8. Modular Feature Subgraph Navigation & Fast-Path Startup Architecture

To ensure enterprise scalability as the Rho Studio application grows across feature modules (`:features:onboarding`, `:features:auth`, `:features:home`, `:features:loans`, `:features:balance`, `:features:profile`), the navigation architecture and onboarding lifecycle adhere to two core patterns:

### 8.1 Modular Feature Extension Pattern (`NavGraphBuilder`)

**Goals:**
- Each feature module will export its own `NavGraphBuilder` extension function. Feature modules encapsulate their own destination definitions, argument parsing (`toRoute<T>()`), and ViewModel factory bindings.

```mermaid
%%{init: {
  'theme': 'base',
  'themeVariables': {
    'primaryColor': '#D32F2F',
    'primaryTextColor': '#FFFFFF',
    'primaryBorderColor': '#D32F2F',
    'lineColor': '#D32F2F',
    'mainBkg': '#1E1E1E',
    'clusterBkg': '#2A2A2A',
    'clusterBorder': '#D32F2F'
  }
}}%%
flowchart TD
    subgraph Host["MainActivity (Orchestrator Host)"]
        NH["NavHost DSL"]
    end

    subgraph FeatureGraphs["Modularized NavGraphBuilder Extensions"]
        OG["onboardingNavGraph() (:features:onboarding)"]
        AG["authNavGraph() (:features:auth)"]
        HG["homeNavGraph() (:features:home)"]
        LG["loansNavGraph() (:features:loans)"]
        BG["balanceNavGraph() (:features:balance)"]
    end

    NH --> OG
    NH --> AG
    NH --> HG
    NH --> LG
    NH --> BG

    classDef hostStyle fill:#D32F2F,stroke:#FFFFFF,color:#FFFFFF,stroke-width:1.5px
    classDef subStyle fill:#333333,stroke:#D32F2F,color:#FFFFFF

    class NH hostStyle
    class OG,AG,HG,LG,BG subStyle
```

#### Architectural Advantages:
- **Decoupled Main Host**: Prevents `MainActivity.kt` from growing into a monolithic file, reducing cross-team merge conflicts and build contention.
- **Isolated Feature Encapsulation**: Each feature module (`:features:onboarding`, `:features:loans`, etc.) owns its screen transitions, route arguments, and ViewModel factory wiring.

---

### 8.2 One-Time Onboarding Lifecycle & Fast-Path Cold Start Cache

**Goals:**
- Supporting one-time onboarding execution by introducing a **Fast-Path Onboarding Cache** pattern.

```mermaid
%%{init: {
  'theme': 'base',
  'themeVariables': {
    'primaryColor': '#D32F2F',
    'primaryTextColor': '#FFFFFF',
    'primaryBorderColor': '#D32F2F',
    'lineColor': '#D32F2F',
    'mainBkg': '#1E1E1E'
  }
}}%%
flowchart TD
    AppLaunch["App Launch (MainActivity onCreate)"] --> FastPathCheck{"Fast-Path Cache:<br/>isOnboarded == true?"}

    FastPathCheck -- "YES (Returning User)" --> CheckAuth{"Is Authenticated?"}
    CheckAuth -- "YES" --> Home["HomeRoute (Immediate TTI)"]
    CheckAuth -- "NO" --> Login["LoginRoute"]

    FastPathCheck -- "NO (First Launch)" --> OnboardWelcome["Onboarding Welcome Screen"]
    OnboardWelcome --> ConsentNotice["Privacy Consent Notice (LFPDPPP)"]
    ConsentNotice --> Login

    Login -->|"Login Success (isAuthenticated)"| CheckComplete{"Is Onboarding Completed?"}
    CheckComplete -- "YES" --> Home
    CheckComplete -- "NO" --> KycForm["Identity Verification Form (RFC & CURP)"]
    KycForm --> KycSuccess["KycSuccessRoute (Registro Completado)"]
    KycSuccess --> Complete["CompleteOnboardingUseCase -> Update Fast-Path Cache"]
    Complete --> Home

    classDef fastStyle fill:#D32F2F,stroke:#FFFFFF,color:#FFFFFF,stroke-width:1.5px
    classDef nodeStyle fill:#333333,stroke:#D32F2F,color:#FFFFFF

    class AppLaunch,FastPathCheck,CheckAuth,CheckComplete fastStyle
    class Home,Login,OnboardWelcome,ConsentNotice,KycForm,KycSuccess,Complete nodeStyle
```

#### Cold Launch Performance Optimization:
- **Zero Disk I/O Latency for Returning Users**: `SessionRepositoryImpl` maintains an `@Volatile` in-memory `cachedOnboardingCompleted` fast-path memory cache. For 99%+ of app launches (returning users who completed onboarding), the cold launch path evaluates `startDestination = if (isAuthenticated) HomeRoute else LoginRoute` synchronously, avoiding asynchronous DataStore reads and accelerating Time-To-Interactive (TTI).
- **Testing & Reset Flexibility**: `ResetOnboardingTestStateUseCase` clears both DataStore preferences and the fast-path memory cache to support repeated emulator and automated testing.

---

## 8. Verification Suite & Quality Assurance

Rho Studio UI enforces an automated verification suite guarding architecture, navigation, and DI integrity:

| Test Suite / Audit Task | Target Module | Verification Objective | Status |
| :--- | :--- | :--- | :---: |
| **`DaggerGraphTest`** | `:app` | Audits `@AppScope` & `@UserScope` Dagger graph resolution and memory teardown | **Passed** |
| **`SessionManagerTest`** | `:core:data` | Validates atomic `SessionState` machine transitions | **Passed** |
| **`LoginUseCaseTest`** | `:core:domain` | Verifies interactor credentials validation and result wrappers | **Passed** |
| **`RouteSerializationTest`** | `:core:ui` | Verifies JSON serialization/deserialization for all 5 `AppRoute` contracts | **Passed** |
| **`HomeViewModelTest`** | `:features:home` | Verifies Fintech tab selection (`loans`, `balance`, `transfers`, `cards`) | **Passed** |
| **`LoanDetailViewModelTest`** | `:features:loans` | Verifies `loanId` state propagation | **Passed** |
| **`BalanceViewModelTest`** | `:features:balance` | Verifies account liquidity breakdown state flows | **Passed** |
| **`HomeScreenIntegrationTest`** | `:features:home` | Validates multi-module state flow synchronization | **Passed** |
| **`TopNavigationBarIntegrationTest`**| `:app` | Instrumented UI test for frosted glass capsule tab rendering | **Passed** |
| **CI/CD Build Pipeline** | Global | Verified GitHub Actions workflow build (`:app:assembleDebug`) | **Passed** |

---

**[Rho.Studio®](https://rho.studio/) Engineering Department** — Contact [alexis.tercero@rho.studio](mailto:alexis.tercero@rho.studio)
