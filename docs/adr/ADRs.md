# Architecture Decision Records — Finora Mobile (`com.finora.app`)

## ADR-001: Single-Module Clean Architecture with Konsist Enforcement
- **Status**: Accepted
- **Decision**: Use a single `:app` module partitioned into `domain`, `data`, `presentation`, and `core` packages, with **Konsist** enforcing `domain.dependsOnNothing()` and blocking `data.remote`/`data.local` imports in `presentation`.
- **Consequences**: Faster Gradle builds than multi-module while maintaining strict Clean Architecture boundaries.

## ADR-002: Google Tink AEAD + Jetpack DataStore for Session Storage
- **Status**: Accepted
- **Decision**: Replace plaintext `SharedPreferences` with `SecureSessionStore` backed by Jetpack DataStore and Google Tink `AES256_GCM` (`AndroidKeysetManager` + `android-keystore://finora_master_key`).
- **Consequences**: Protects `accessToken`, `refreshToken`, and cached bootstrap config at rest (**OWASP MASVS-STORAGE-1**).

## ADR-003: Single-Flight `TokenAuthenticator` & `BigDecimal` Monetary Precision
- **Status**: Accepted
- **Decision**: Use `BigDecimal` + `BigDecimalSerializer` for all monetary fields, UUID `Idempotency-Key` headers for transactions, and a `Mutex`-guarded OkHttp `Authenticator` calling a dedicated `FinoraAuthApi`.
- **Consequences**: Eliminates IEEE-754 rounding drift and prevents concurrent 401s from triggering backend refresh-token reuse revocation.

## ADR-004: Android Credential Manager Replacing Firebase Auth
- **Status**: Accepted
- **Decision**: Remove `google-services.json`, `com.google.gms.google-services`, and deprecated `GoogleSignIn`; use `androidx.credentials.CredentialManager` to obtain Google ID tokens for `POST /api/v1/auth/google`.
- **Consequences**: Zero Firebase dependency footprint; client ID injected via `BuildConfig.FINORA_GOOGLE_WEB_CLIENT_ID`.

## ADR-005: Keystore `CryptoObject` Biometrics & Manifest/Release Hardening
- **Status**: Accepted
- **Decision**: Enforce `BIOMETRIC_STRONG` bound to an Android Keystore AES-GCM key (`setUserAuthenticationRequired(true)`, `setInvalidatedByBiometricEnrollment(true)`), `allowBackup="false"`, `dataExtractionRules`, `usesCleartextTraffic="false"`, `FinoraBootReceiver` `exported="false"`, `FLAG_SECURE` in release, and R8 `isMinifyEnabled = true`.
- **Consequences**: Mitigates backup extraction, cleartext MITM, UI-only biometric bypass, and screenshot/recents leakage.

## ADR-006: Online-First Repositories Consuming `/api/v1/config/bootstrap`
- **Status**: Accepted
- **Decision**: Remove hardcoded `DummyRepository` lists; fetch banks, plans, and currencies from `Finora.Api` `/api/v1/config/bootstrap` (managed by Finora Portal) with encrypted DataStore fallback.
- **Consequences**: Bank plans and currencies update dynamically without mobile app releases.
