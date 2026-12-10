package com.finora.app.data.auth

import android.app.Activity
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.finora.app.BuildConfig
import com.finora.app.domain.common.AppResult
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import timber.log.Timber
import javax.inject.Inject

class GoogleCredentialHelper @Inject constructor() {

    suspend fun requestGoogleIdToken(activity: Activity): AppResult<String> {
        val webClientId = BuildConfig.FINORA_GOOGLE_WEB_CLIENT_ID
        if (webClientId.isBlank()) {
            return AppResult.Error("Google Sign-In is not configured for this build.")
        }

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        return try {
            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val googleCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
            AppResult.Success(googleCredential.idToken)
        } catch (ex: NoCredentialException) {
            Timber.w(ex, "No Google credentials available on device")
            AppResult.Error("No Google account found on this device.", cause = ex)
        } catch (ex: GetCredentialException) {
            Timber.w(ex, "Credential Manager sign-in cancelled or failed")
            AppResult.Error(ex.errorMessage?.toString() ?: "Google sign-in cancelled.", cause = ex)
        } catch (ex: GoogleIdTokenParsingException) {
            Timber.e(ex, "Invalid Google ID token format")
            AppResult.Error("Invalid Google credential received.", cause = ex)
        }
    }
}
