# Target Architecture — Finora Mobile (`com.finora.app`)

## Architectural Style
Finora uses **Single-Module Clean Architecture** with strict package-level dependency inversion enforced automatically by **Konsist** (`CleanArchitectureTest.kt`):

```mermaid
flowchart TB
    Presentation["presentation (Compose UI + Hilt ViewModels)"] --> Domain["domain (Pure Kotlin + BigDecimal + UseCases)"]
    Data["data (Retrofit v1 + Tink DataStore + Credential Manager)"] --> Domain
```

## Layer Responsibilities
1. **Domain (`com.finora.app.domain`)**
    - Zero Android, Retrofit, or DataStore dependencies (`domain.dependsOnNothing()`).
    - Monetary values and rates strictly use `java.math.BigDecimal` (verified by Konsist).
    - `ProfitCalculator` computes daily/monthly net profit, tax deductions, and `MAX_ACCOUNT_BALANCE` (`999,999,999.99`) cap deferrals.
    - `ActiveAccountHolder` coordinates active account and month selection across `Home`, `Ledger`, and `Reports`.
2. **Data (`com.finora.app.data`)**
    - `FinoraAuthApi`: Unauthenticated `/api/v1/auth/*` endpoints (`login`, `signup`, `google`, `refresh`).
    - `FinoraApiService`: Authenticated `/api/v1/accounts*` and `/api/v1/schedules*` endpoints with `Idempotency-Key` UUIDs.
    - `FinoraConfigApi`: `/api/v1/config/bootstrap` and `/api/v1/simulator/calculate`.
    - `TokenAuthenticator`: Mutex-guarded single-flight refresh on HTTP 401; clears `SecureSessionStore` if refresh is rejected.
    - `SecureSessionStore`: Jetpack DataStore encrypted via `TinkAeadManager` (`AES256_GCM` + Android Keystore master key).
3. **Presentation (`com.finora.app.presentation`)**
    - Screen-scoped Hilt ViewModels (`AuthViewModel`, `HomeViewModel`, `LedgerViewModel`, `SchedulerViewModel`, `SimulatorViewModel`, `SettingsViewModel`).
    - Blocked by Konsist from importing `retrofit2.*`, `okhttp3.*`, `androidx.datastore.*`, `com.google.crypto.tink.*`, `data.remote.*`, or `data.local.*`.
