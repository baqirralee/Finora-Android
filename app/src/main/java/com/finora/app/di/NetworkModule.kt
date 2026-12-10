package com.finora.app.di

import com.finora.app.BuildConfig
import com.finora.app.data.remote.FinoraApiService
import com.finora.app.data.remote.FinoraAuthApi
import com.finora.app.data.remote.FinoraConfigApi
import com.finora.app.data.remote.interceptor.AuthInterceptor
import com.finora.app.data.remote.interceptor.TokenAuthenticator
import com.finora.app.data.remote.interceptor.CorrelationIdInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthOkHttp

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApiOkHttp

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val TIMEOUT_SECONDS = 30L

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BASIC
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    @Provides
    @Singleton
    @AuthOkHttp
    fun provideAuthOkHttpClient(
        correlationIdInterceptor: CorrelationIdInterceptor,
        loggingInterceptor: HttpLoggingInterceptor,
    ): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor(correlationIdInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    @Provides
    @Singleton
    fun provideFinoraAuthApi(
        @AuthOkHttp okHttpClient: OkHttpClient,
        json: Json,
    ): FinoraAuthApi = Retrofit.Builder().baseUrl(BuildConfig.FINORA_API_BASE_URL).client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType())).build()
        .create(FinoraAuthApi::class.java)

    @Provides
    @Singleton
    @ApiOkHttp
    fun provideApiOkHttpClient(
        correlationIdInterceptor: CorrelationIdInterceptor,
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator,
        loggingInterceptor: HttpLoggingInterceptor,
    ): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor(correlationIdInterceptor)
        .addInterceptor(authInterceptor)
        .authenticator(tokenAuthenticator)
        .addInterceptor(loggingInterceptor)
        .build()

    @Provides
    @Singleton
    fun provideFinoraApiService(
        @ApiOkHttp okHttpClient: OkHttpClient,
        json: Json,
    ): FinoraApiService = Retrofit.Builder().baseUrl(BuildConfig.FINORA_API_BASE_URL).client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType())).build()
        .create(FinoraApiService::class.java)

    @Provides
    @Singleton
    fun provideFinoraConfigApi(
        @ApiOkHttp okHttpClient: OkHttpClient,
        json: Json,
    ): FinoraConfigApi = Retrofit.Builder()
        .baseUrl(BuildConfig.FINORA_API_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(FinoraConfigApi::class.java)
}
