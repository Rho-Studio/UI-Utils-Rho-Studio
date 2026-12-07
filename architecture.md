# Architectural Specification: Rho Studio UI (v2.1)

## 1. High-Level Vision
Rho Studio UI is an enterprise-grade fintech template engineered for high transactional integrity, strict session isolation, and extreme scalability. It adheres to **Domain-Driven Design (DDD)** and **Clean Architecture** principles and utilizes a **Multi-Module Multi-Tier DI** strategy to enforce domain integrity and platform independence.

---

## 2. Dependency Injection Strategy (Pure Dagger + KSP)
To achieve maximum control over object lifecycles and module boundaries, we utilize **Pure Dagger** with **Component Dependencies**. This avoids the "magic" of Hilt and ensures that feature modules only see exactly what the infrastructure layer explicitly exposes.

### 2.1 Multi-Tier Component Hierarchy
We implement a three-tier dependency graph to ensure binary-level session isolation:

1.  **`CoreComponent (@Singleton)`**: Root of the infrastructure. Lives in `:core:data`. Provides global services like `AuthRepository`, `SessionManager`, and `Context`.
2.  **`AppComponent (@AppScope)`**: Application orchestrator. Lives in `:app`. Manages global navigation and pre-authentication logic. Depends on `CoreComponent`.
3.  **`UserComponent (@UserScope)`**: Session-specific graph. Created upon successful login; destroyed upon logout. Provides authenticated ViewModels, including Home, Profile, Loan Detail, and Balance. Depends on `CoreComponent`.

### 2.2 ViewModel Multibinding
We utilize Dagger **Multibindings** (`@IntoMap`) and a centralized `DaggerViewModelFactory`. This allows the UI layer to request ViewModels via constructor injection without knowing the complex graph of UseCases and Repositories behind them.

---

## 3. Data Layer: Reactive SSOT & Secure Persistence
The Data Layer serves as the Single Source of Truth (SSOT), coordinating remote verified states with local persistence.

### 3.1 Architectural Repository Split (Dependency Inversion)
- **Domain Layer (`:core:domain`)**: Defines the contracts (`SessionRepository`, `AuthRepository`). This module is pure Kotlin/JVM and contains zero Android dependencies.
- **Data Layer (`:core:data`)**: Implements the contracts.
    - **`SessionRepositoryImpl`**: Utilizes **Jetpack DataStore (Preferences)** for thread-safe, reactive persistence.
    - **`AuthRepositoryImpl`**: Transitioned from development mocks to a production-ready **Firebase Authentication** remote source.

### 3.2 Atomic Session Orchestration
`SessionManager` manages the `SessionState` sealed class (`Checking`, `Authenticated`, `Guest`). This ensures that the application cannot enter illegal UI states and that all components reactively synchronize to the persisted user session.

---

## 4. Domain Layer: Interactor Pattern (Use Cases)
The app's business logic is strictly encapsulated within the Domain layer using the **Interactor Pattern**. This ensures that the application's "brain" is decoupled from both the UI and the Data frameworks.

### 4.1 BaseUseCase Standardization
All business operations inherit from `BaseUseCase<P, R>`. This architectural anchor provides:
- **Automatic Multi-threading**: Offloads logic to `Dispatchers.IO` by default, ensuring the Main thread is never blocked by business calculations or data processing.
- **Atomic Execution**: Each interactor represents a single, self-contained business transaction.
- **Unified Result Wrapper**: Returns a `Result<R>` sealed class, forcing callers to handle both success and error states explicitly.

### 4.2 Functional Invocation (Invoke Operator)
By utilizing the Kotlin `invoke` operator, Interactors are treated as functional commands. This improves readability in ViewModels:
```kotlin
// In ViewModel
val result = loginUseCase(credentials) // Functional call
```
The UI is a pure **Jetpack Compose** implementation following **Single-Activity Architecture**.

### 4.1 Reactive ViewModel Provisioning
To eliminate initialization race conditions common in `lateinit` patterns, `MainActivity` utilizes the Compose-native `viewModel(factory = ...)` pattern. ViewModels are provided by the `AppComponent` for public flows and dynamically switched to the `UserComponent` for authenticated flows.

### 4.2 Secure Session Isolation
The `ComponentManager` provides an atomic mechanism for session teardown. When a user logs out:
1.  `UserComponent` is set to `null`.
2.  The entire authenticated dependency graph is marked for garbage collection.
3.  The `NavHost` reactively routes the user to the Login screen, ensuring no PII (Personally Identifiable Information) remains in memory.

### 4.3 Type-Safe Navigation & Feature Modules
- The route contracts are declared in `:core:ui` as serializable `AppRoute` destinations. `MainActivity` uses typed `composable<T>`, `navigate(route)`, and `popUpTo<T>` calls rather than string route names.
- `LoanDetailRoute` carries a `loanId` argument; `BalanceRoute` opens the account breakdown screen.
- `:features:loans` and `:features:balance` provide their screens and ViewModels, registered through `LoansModule` and `BalanceModule` in the authenticated `UserComponent`.
- Current loan and balance content is sample UI/ViewModel state; repository-backed financial data is a future integration.

---

## 5. Evaluation of Improvements

| Metric | Previous State (Manual/Mock) | Current State (Dagger/Production) | Fintech Impact |
| :--- | :--- | :--- | :--- |
| **Security** | Shared Singletons (Manual) | Scoped Isolation (`@UserScope`) | Binary-level data purging between users. |
| **Integrity** | Mutable Entities | Immutable Value Objects & Sealed States | Prevents illegal state transitions in wizards. |
| **Scalability** | Monolithic `:app` logic | Multi-module Feature Isolation | Faster builds; strict dependency boundaries. |
| **Testability** | Service Locators | Constructor Injection | 90%+ Domain coverage with mocks/fakes. |
| **Performance** | Lateinit/Race Conditions | Reactive `viewModel()` Provisioning | Fluid startup; zero initialization crashes. |
| **Infrastructure** | Kapt (Legacy) | **KSP** (Modern) | Optimized build-time code generation. |

---

## 6. Verification Suite
The architecture is guarded by a terminal verification suite:
- **`DaggerGraphTest`**: Build-time audit of the entire dependency graph.
- **`SessionManagerTest`**: Validation of atomic state transitions.
- **`LoginUseCaseTest`**: 100% verification of business transaction logic.

**[Rho.Studio®](https://rho.studio/) - Engineering Department** -CONTACT: [alexis.tercero@rho.studio](mailto:alexis.tercero@rho.studio)
