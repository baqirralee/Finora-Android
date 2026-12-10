# Security & Compliance Matrix (`com.finora.app`)

| Control Area | Implementation in Finora Mobile | ISO/IEC 27001:2022 | OWASP MASVS | Verification |
| :--- | :--- | :--- | :--- | :--- |
| **Data at Rest** | `SecureSessionStore` + Tink `AES256_GCM` + Android Keystore master key | A.8.24 | MASVS-STORAGE-1 | Detekt blocks `getSharedPreferences` |
| **Backup Exclusion** | `android:allowBackup="false"`, `data_extraction_rules.xml`, `backup_rules.xml` | A.8.24 | MASVS-STORAGE-2 | `lintDebug` (`DataExtractionRules`) |
| **Transport Security** | `usesCleartextTraffic="false"`, `network_security_config.xml` (TLS system CAs) | A.8.20 | MASVS-NETWORK-1 | Manifest & XML inspection |
| **Token Lifecycle** | 15m JWT + 7d rotating refresh via single-flight `TokenAuthenticator` | A.8.5 | MASVS-AUTH-1 | `TokenAuthenticatorTest` |
| **Biometric Auth** | `BiometricCryptoManager` (`BIOMETRIC_STRONG` + Keystore `CryptoObject`) | A.8.5, A.8.24 | MASVS-AUTH-2 | `BiometricCryptoManager` |
| **Logging & PII** | `HttpLoggingInterceptor.Level.NONE` in release; `ReleaseSafetyTree` redacts Bearer/emails | A.8.15 | MASVS-STORAGE-1 | `ObservabilityTest` |
| **Component Exposure** | `FinoraBootReceiver` `android:exported="false"`; `FLAG_SECURE` on release `MainActivity` | A.8.26 | MASVS-PLATFORM-1 | Manifest & `MainActivity` |
| **Binary Resilience** | R8 `isMinifyEnabled = true`, `isShrinkResources = true`, `Log.d/v/i` stripped | A.8.28 | MASVS-RESILIENCE | `app/build.gradle.kts` & `proguard-rules.pro` |
| **SDLC & Static Analysis** | Detekt (`maxIssues: 0`), Lint (`warningsAsErrors = true`), Konsist, GitHub Actions CI | A.8.25, A.8.29 | MASVS-CODE | `.github/workflows/android-ci.yml` |
