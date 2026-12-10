# Finora Mobile Operations & Release Runbook

## 1. GitHub Actions Secrets
Configure these secrets in **GitHub Repository → Settings → Secrets and variables → Actions**:
- `FINORA_API_BASE_URL`: Live `Finora.Api` base URL (e.g., `https://finora-api.runasp.net/`)
- `FINORA_GOOGLE_WEB_CLIENT_ID`: Google OAuth 2.0 Web Client ID matching `Finora.Api` `Authentication:Google:ClientId`
- *(Phase 10 Release Signing)*: `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`

## 2. Pre-Release Verification Commands
```powershell
.\gradlew.bat detekt lintDebug testDebugUnitTest assembleDebug
```
For release R8 verification (once signing is configured in Phase 10):
```powershell
.\gradlew.bat bundleRelease
```

## 3. Incident Triage (`X-Correlation-ID`)
1. Every API call from `Finora` includes an `X-Correlation-ID` UUID header via `CorrelationIdInterceptor`.
2. When investigating a failed request or HTTP 5xx, search `Finora.Api` Grafana/Serilog logs by `CorrelationId` or `TraceId`.
3. If users experience unexpected logouts, check `Finora.Api` logs for refresh-token reuse alerts (`TokenAuthenticator` automatically clears `SecureSessionStore` on HTTP 401 from `/api/v1/auth/refresh`).

## 4. Rollback Procedure
- **Play Store**: Halt staged rollout in Google Play Console and promote the previous stable AAB version code.
- **Configuration**: Update bank plans or currencies in **Finora Portal** (`/api/v1/config/bootstrap`) without requiring a mobile app hotfix.
