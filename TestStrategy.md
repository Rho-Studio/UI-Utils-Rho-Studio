<!--
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         TestStrategy.md
 * Author:       Rho Studio Engineering
 * Date:         2026-12-08
 * Project:      Rho Studio UI Android Application
 * ============================================================================
-->

# Enterprise Fintech Test Strategy 
*Quality Assurance and Testing Architecture Specification*

| Field | Details |
| :--- | :--- |
| **Project** | **Rho Studio UI** |
| **Architecture** | Clean Architecture + MVVM + Multi-Tier Dagger DI + Jetpack Compose |
| **Document Version** | **v1.0 (Enterprise Fintech Edition)** |
| **Author** | Rho Studio Engineering (`alexis.tercero@rho.studio`) |
| **Status** | **Approved , Active** |

---

## 1. Executive Summary and Testing Philosophy

Fintech applications demand **extreme transactional integrity, deterministic session isolation, zero PII data leakage, and fluid UI performance**. Mocking every single dependency creates fragile tests that verify implementation details rather than real system behaviors.

The Rho Studio UI testing strategy adopts a **State-Driven test strategy**:
1. **Fakes over Mocks for State & Repositories**: Real stateful fake repositories (`FakeSessionRepository`, `FakeAuthRepository`) are used instead of fragile method-stubbing. This enables testing real state transitions, concurrency, and persistence without mocking every return value.
2. **Behavioral Mocks for External System Boundaries**: Third-party platform SDKs (e.g., Firebase Auth, System Android Services) are isolated using MockK at boundary contracts.
3. **Binary-Level Memory Teardown Verification**: Dedicated tests audit the `@UserScope` Dagger graph to guarantee that user PII (Personally Identifiable Information) is purged from memory on logout.
4. **End-to-End Type Safety & Visual Integrity**: Tests validate Compose layouts, glassmorphic theme specularity, and type-safe `AppRoute` navigation contracts (`Kotlinx Serialization`).

---

## 2. Testing Pyramid and Module Coverage Matrix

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
    subgraph Pyramid["Rho Studio Testing Pyramid"]
        E2E["Level 4: End-to-End & UI Journeys (Device / Firebase Emulator)"]
        Visual["Level 3: Visual & Screenshot Regression (Roborazzi / Paparazzi)"]
        Integration["Level 2: Compose UI & Navigation Integration (Robolectric / Instrumented)"]
        Unit["Level 1: Domain, ViewModel, & State Unit Tests (JVM + Fakes)"]
    end

    Unit --> Integration
    Integration --> Visual
    Visual --> E2E

    linkStyle default stroke:#D32F2F,stroke-width:2px

    classDef rhoNode fill:#D32F2F,stroke:#FFFFFF,color:#FFFFFF,stroke-width:1.5px
    classDef darkNode fill:#333333,stroke:#D32F2F,color:#FFFFFF
    classDef featureNode fill:#4A4A4A,stroke:#D32F2F,color:#FFFFFF

    class Unit rhoNode
    class Integration,Visual darkNode
    class E2E featureNode

    style Pyramid fill:#1E1E1E,stroke:#D32F2F,color:#FFFFFF
```

### Coverage and Strategy Summary Table

| Test Suite Level | Target Layer / Module | Frameworks & Tools | Double Taxonomy | 
| :--- | :--- | :--- | :--- |
| **Domain Logic** | `:core:domain` | JUnit 4, Kotlinx Coroutines Test | Pure Domain / Fakes |
| **Data & SSOT** | `:core:data` | JUnit 4, DataStore Test, MockK | Fakes (`FakeAuthRepository`) | 
| **Route Contracts** | `:core:ui` | JUnit 4, Kotlinx Serialization | Production Contracts | 
| **ViewModels** | `:features:*` | JUnit 4, Turbine, Coroutines Test | Fakes + MockK Interactors |
| **Compose UI** | `:app`, `:features:*` | Compose Test Rule, Robolectric | Fake ViewModels / State |
| **DI Graph Audit** | `:app` | JUnit 4, Dagger KSP Compiler | Production Components |
| **Screenshot (Roadmap)**| `:core:ui`, `:features:*`| Roborazzi / Paparazzi | Production Composables |
| **E2E Journey** | `:app` | AndroidX Test, Firebase Emulator | Local Firebase Fake Server |

---

## 3. Test Double Taxonomy: "Fake-First" Strategy

Instead of relying solely on `mockk<AuthRepository>()` where every method call must be stubbed, Rho Studio UI utilizes stateful **Fakes** in test harnesses:

### 3.1 `FakeSessionRepository` Implementation Pattern
```kotlin
class FakeSessionRepository : SessionRepository {
    private val _sessionState = MutableStateFlow<SessionState>(SessionState.Uninitialized)
    override val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    private var currentUser: User? = null

    fun setAuthenticatedUser(user: User) {
        currentUser = user
        _sessionState.value = SessionState.Authenticated(user)
    }

    fun setUnauthenticated() {
        currentUser = null
        _sessionState.value = SessionState.Guest
    }

    override fun getCurrentUser(): User? = currentUser
}
```

### 3.2 Benefits of State Fakes vs. Mocks
- **Deterministic State Transitions**: Test code mutates fake state (`setAuthenticatedUser`), allowing ViewModels and UI observers to react naturally as in production.
- **Race Condition Prevention**: Tests verify actual `StateFlow` collector behaviors rather than mock returns.
- **Refactoring Resilience**: Renaming or adding internal repository methods does not break ViewModel tests.

---

## 4. Layer-by-Layer Testing Specifications

### 4.1 Domain Layer Testing (`:core:domain`)
- **Target**: Interactors (`BaseUseCase` subclasses like `LoginUseCase`, `LogoutUseCase`).
- **Guarantees**:
  - Offloading logic to `Dispatchers.IO` by default.
  - Consistent returning of `Result.success(R)` or `Result.failure(Throwable)`.
  - Zero Android framework dependencies (`android.os.Bundle`, `Context`, etc.).

### 4.2 Data & Session Testing (`:core:data`)
- **Target**: `SessionManager`, `ThemeManager`, DataStore preferences.
- **Guarantees**:
  - Atomic transition from `SessionState.Uninitialized` -> `Checking` -> `Authenticated` / `Guest`.
  - Thread-safe error clearing (`clearError()`).
  - Reactive theme state updates (`DARK`, `LIGHT`, `SYSTEM`).

### 4.3 Presentation & ViewModel Testing (`:features:*`)
- **Target**: `LoginViewModel`, `HomeViewModel`, `ProfileViewModel`, `LoanDetailViewModel`, `BalanceViewModel`.
- **Guarantees**:
  - Inheritance from `BaseViewModel` providing `launchSafe` error interception.
  - Correct `isLoading` StateFlow transitions during asynchronous tasks.
  - Tab selection state flow updates in `HomeViewModel` (`"loans"`, `"balance"`, `"transfers"`, `"cards"`).

### 4.4 Type-Safe Navigation & Compose UI Testing (`:core:ui`, `:app`)
- **Target**: `RouteSerializationTest`, `TopNavigationBarIntegrationTest`, `HomeScreenIntegrationTest`.
- **Guarantees**:
  - `@Serializable` contract validation for `LoginRoute`, `HomeRoute`, `ProfileRoute`, `LoanDetailRoute`, and `BalanceRoute`.
  - Compose UI node assertions using `createComposeRule()` for top navigation bar tabs, frosted glass option cards, and layout visibility.

### 4.5 Multi-Tier Dagger Dependency Graph Audit (`:app`)
- **Target**: `DaggerGraphTest`, `UserComponent`, `AppComponent`.
- **Guarantees**:
  - Verifies build-time resolution of all `@IntoMap` ViewModel multibindings.
  - Validates that destroying `UserComponent` (`ComponentManager.destroyUserComponent()`) sets the component reference to `null`, ensuring memory binary-purging on logout.

---

## 5. Sequence Diagram: Full End-to-End Test Execution

The sequence diagram below details how the automated test suite executes across the architecture during continuous integration:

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
    actor CI as GitHub Actions Runner
    participant Gradle as Gradle Test Runner
    participant DomainTest as Domain & Data Unit Tests
    participant RouteTest as RouteSerializationTest
    participant ViewTest as ViewModel & Flow Tests
    participant UITest as Compose UI Integration Tests
    participant DaggerTest as DaggerGraphTest

    CI->>Gradle: 1. Triggers `./gradlew test connectedDebugAndroidTest`
    Gradle->>DomainTest: 2. Executes BaseUseCase & SessionManager tests
    DomainTest-->>Gradle: 3. Domain Logic PASS (100%)
    Gradle->>RouteTest: 4. Executes Kotlinx Serialization AppRoute tests
    RouteTest-->>Gradle: 5. Route Serialization PASS (100%)
    Gradle->>ViewTest: 6. Executes Home, Profile, Loans & Balance ViewModel tests
    ViewTest-->>Gradle: 7. ViewModel State PASS (100%)
    Gradle->>UITest: 8. Executes TopNavigationBar & HomeScreen Compose UI rules
    UITest-->>Gradle: 9. UI Layout & Navigation PASS
    Gradle->>DaggerTest: 10. Audits @AppScope & @UserScope Dagger Graph
    DaggerTest-->>Gradle: 11. DI Scoping & Memory Purge PASS
    Gradle-->>CI: 12. Build & Quality Gate SUCCESSFUL
```

---

## 6. Future Test Suites and Infrastructure Setup Roadmap

To support future scale, multi-module expansion, and visual regression prevention, the following test infrastructure modules are scheduled for integration:

### 6.1 Fast Local JVM Compose UI Testing (Robolectric)
- **Goal**: Run Compose UI tests locally on the JVM without requiring physical Android devices or emulators, reducing UI test execution times from 15s to under 2s.
- **Setup**:
  ```kotlin
  testImplementation("org.robolectric:robolectric:4.14.1")
  testImplementation("androidx.compose.ui:ui-test-junit4")
  ```

### 6.2 Roborazzi / Paparazzi Visual Screenshot Testing
- **Goal**: Capture visual golden screenshots of frosted glass composables (`rhoGlassBackground()`, `TopNavigationBar`, `ThemeSidePanel`) across Dark, Light, and System theme modes to detect visual layout bugs or specular rendering shifts automatically.
- **Gradle Setup**:
  ```kotlin
  plugins {
      id("io.github.takahirom.roborazzi") version "1.36.0"
  }
  ```

### 6.3 End-to-End (E2E) Fixture Harness & Firebase Emulator
- **Goal**: Execute full user journeys (Launch -> Login -> Home Dashboard -> Loans / Balance -> Profile -> Logout) against local Firebase Authentication and DataStore emulators.

---

## 7. Execution & Verification Commands

Developers and CI runners must execute the following suite commands prior to opening or merging Pull Requests:

```bash
# 1. Run all JVM unit and serialization tests across all modules
./gradlew test

# 2. Run module-specific unit test suites
./gradlew :core:domain:test
./gradlew :core:data:test
./gradlew :core:ui:test
./gradlew :features:home:test
./gradlew :features:loans:test
./gradlew :features:balance:test

# 3. Run instrumented Compose UI integration tests on connected emulator
./gradlew :app:connectedDebugAndroidTest

# 4. Perform full production debug build compilation check
./gradlew :app:assembleDebug
```

---
**[Rho.Studio®](https://rho.studio/) Engineering Department**  - Contact [alexis.tercero@rho.studio](mailto:alexis.tercero@rho.studio)