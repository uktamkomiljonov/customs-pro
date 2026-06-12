package com.vireon.customs.core.network.di

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.vireon.customs.core.datastore.AuthDataStore
import com.vireon.customs.core.network.interceptor.AuthInterceptor
import com.vireon.customs.core.network.interceptor.LoggingInterceptor
import com.vireon.customs.core.network.interceptor.RetryInterceptor
import com.vireon.customs.core.network.interceptor.UserAgentInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideGson(): Gson = GsonBuilder()
        .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
        .setLenient()
        .create()

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        userAgentInterceptor: UserAgentInterceptor,
        retryInterceptor: RetryInterceptor,
        loggingInterceptor: LoggingInterceptor
    ): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(userAgentInterceptor)
        .addInterceptor(authInterceptor)
        .addInterceptor(retryInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        gson: Gson
    ): Retrofit = Retrofit.Builder()
        .baseUrl("http://192.168.1.47/api/") // Будет переопределяться через BuildConfig
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    @Provides
    @Singleton
    fun provideAuthInterceptor(authDataStore: AuthDataStore): AuthInterceptor =
        AuthInterceptor(authDataStore)

    @Provides
    @Singleton
    fun provideUserAgentInterceptor(): UserAgentInterceptor =
        UserAgentInterceptor()

    @Provides
    @Singleton
    fun provideRetryInterceptor(): RetryInterceptor =
        RetryInterceptor(maxRetries = 3)

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): LoggingInterceptor =
        LoggingInterceptor()
}