package com.finora.app.data.local

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import com.google.crypto.tink.Aead
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream
import java.security.GeneralSecurityException
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class EncryptedSessionPayload(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val userId: String? = null,
    val email: String? = null,
    val displayName: String? = null,
    val biometricEnabled: Boolean = false,
    val cachedBootstrapJson: String? = null,
)

private class TinkSessionSerializer(
    private val aead: Aead,
    private val json: Json,
) : Serializer<EncryptedSessionPayload> {

    override val defaultValue: EncryptedSessionPayload = EncryptedSessionPayload()

    override suspend fun readFrom(input: InputStream): EncryptedSessionPayload {
        val cipherBytes = input.readBytes()
        if (cipherBytes.isEmpty()) return defaultValue
        return try {
            val plainBytes = aead.decrypt(cipherBytes, ASSOCIATED_DATA)
            json.decodeFromString(EncryptedSessionPayload.serializer(), plainBytes.decodeToString())
        } catch (ex: GeneralSecurityException) {
            throw CorruptionException("Unable to decrypt Finora session store.", ex)
        } catch (ex: SerializationException) {
            throw CorruptionException("Unable to parse Finora session store.", ex)
        }
    }

    override suspend fun writeTo(t: EncryptedSessionPayload, output: OutputStream) {
        val plainBytes = json.encodeToString(EncryptedSessionPayload.serializer(), t).encodeToByteArray()
        val cipherBytes = aead.encrypt(plainBytes, ASSOCIATED_DATA)
        output.write(cipherBytes)
    }

    private companion object {
        val ASSOCIATED_DATA = "finora_session_v1".encodeToByteArray()
    }
}

@Singleton
class SecureSessionStore @Inject constructor(
    @ApplicationContext context: Context,
    tinkAeadManager: TinkAeadManager,
    json: Json,
) {
    private val dataStore: DataStore<EncryptedSessionPayload> = DataStoreFactory.create(
        serializer = TinkSessionSerializer(tinkAeadManager.aead, json),
        corruptionHandler = ReplaceFileCorruptionHandler { EncryptedSessionPayload() },
        produceFile = { context.dataStoreFile(STORE_FILE_NAME) },
    )

    val sessionFlow: Flow<EncryptedSessionPayload> = dataStore.data

    suspend fun currentSession(): EncryptedSessionPayload = dataStore.data.first()

    suspend fun saveAuthTokens(
        accessToken: String,
        refreshToken: String,
        userId: String,
        email: String,
        displayName: String,
    ) {
        dataStore.updateData { current ->
            current.copy(
                accessToken = accessToken,
                refreshToken = refreshToken,
                userId = userId,
                email = email,
                displayName = displayName,
            )
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        dataStore.updateData { it.copy(biometricEnabled = enabled) }
    }

    suspend fun saveBootstrapCache(bootstrapJson: String) {
        dataStore.updateData { it.copy(cachedBootstrapJson = bootstrapJson) }
    }

    suspend fun clearSession() {
        dataStore.updateData { EncryptedSessionPayload() }
    }

    private companion object {
        const val STORE_FILE_NAME = "finora_secure_session.pb"
    }
}
