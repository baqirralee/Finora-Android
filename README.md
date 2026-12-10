# Finora Mobile (`com.finora.app`)

Finora is an Android personal finance, savings profit, daily ledger, and scheduled payment application built with **Kotlin**, **Jetpack Compose**, **Hilt**, **Google Tink + DataStore**, and **Clean Architecture**, backed by the PostgreSQL **Finora.Api (`/api/v1/*`)**.

## Tech Stack
- **Language & Build**: Kotlin `2.2.10`, AGP `9.5.3`, Gradle `9.6.0`, `minSdk = 26`, `targetSdk = 37`, Java `11`
- **UI**: Jetpack Compose BOM `2026.02.01`, Material 3, Navigation / Tab Shell (`Emerald`, `Ocean Blue`, `Midnight Gold` themes)
- **DI & Async**: Hilt `2.60.1`, Kotlin Coroutines & `StateFlow`
- **Networking**: Retrofit `2.11.0`, OkHttp `4.12.0`, Kotlinx Serialization `BigDecimalSerializer`, `CorrelationIdInterceptor`, Single-Flight `TokenAuthenticator`
- **Security & Auth**: Google Tink `AES256_GCM` + Jetpack DataStore, Android Credential Manager (Google ID Token), Keystore `BiometricCryptoManager` (`BIOMETRIC_STRONG`), `FLAG_SECURE` in release
- **Quality Gates**: Detekt (`maxIssues: 0`), Android Lint (`warningsAsErrors = true`), Konsist Clean Architecture tests, JUnit 4 + MockK + Turbine

## Local Setup
1. Copy `local.properties.example` values into `local.properties` (keep your `sdk.dir=` line):
   ```properties
   FINORA_API_BASE_URL=[https://finora-api.runasp.net/](https://finora-api.runasp.net/)
   FINORA_GOOGLE_WEB_CLIENT_ID=<your-web-client-id>.apps.googleusercontent.com
   ```
2. Sync Gradle in Android Studio and run all quality gates:
   ```powershell
   .\gradlew.bat detekt lintDebug testDebugUnitTest assembleDebug
   ```

## Project Structure
```text
app/src/main/java/com/finora/app/
├── FinoraApplication.kt          # @HiltAndroidApp, Tink init, StrictMode (debug), ReleaseSafetyTree
├── core/                         # DispatcherProvider, NetworkMonitor, BiometricCryptoManager, ReleaseSafetyTree
├── di/                           # CoreModule, NetworkModule, RepositoryModule
├── domain/                       # Pure Kotlin: BigDecimal models, ProfitCalculator, UseCases, Repository interfaces
├── data/                         # FinoraApiService, FinoraAuthApi, FinoraConfigApi, Tink SecureSessionStore, Repositories
└── presentation/                 # MainActivity, Auth, Home, Ledger, Scheduler, Reports, Simulator, Settings
```
