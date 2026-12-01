package com.ubersoftink.datingapp.di.modules

import com.google.gson.Gson
import com.ubersoftink.datingapp.network.TokenAuthenticator
import com.ubersoftink.datingapp.BuildConfig
import com.ubersoftink.datingapp.network.AuthInterceptor
import com.ubersoftink.datingapp.network.AuthServiceImpl
import com.ubersoftink.datingapp.network.CatApiServiceImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CatApi

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DatingApi

@Module
@InstallIn(SingletonComponent::class)
object ApiModule {

    private const val BASE_URL = BuildConfig.BASE_URL
    private const val API_KEY = BuildConfig.API_KEY
    private const val SERVER_URL = BuildConfig.SERVER_URL

    @Singleton
    @Provides
    fun providesGson(): Gson = Gson()

    @Singleton
    @Provides
    fun providesHttpLoggingInterceptor() =
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

    @CatApi
    @Singleton
    @Provides
    fun providesOkHttpClient(httpLoggingInterceptor: HttpLoggingInterceptor) =
        OkHttpClient.Builder()
            .addInterceptor{ chain ->
                val request = chain.request().newBuilder().addHeader("x-api-key", API_KEY).build()
                chain.proceed(request)
            }
            .addInterceptor(httpLoggingInterceptor)
            .build()

    @CatApi
    @Singleton
    @Provides
    fun providesCatRetrofit(@CatApi client: OkHttpClient) =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Singleton
    @Provides
    fun providesCatService(@CatApi retrofit: Retrofit) = retrofit.create(CatApiServiceImpl::class.java)

    @DatingApi
    @Singleton
    @Provides
    fun providesDatingOkHttpClient(
        httpLoggingInterceptor: HttpLoggingInterceptor,
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator
    ) =
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .addInterceptor(httpLoggingInterceptor)
            .build()

    @DatingApi
    @Singleton
    @Provides
    fun providesDatingRetrofit(@DatingApi client: OkHttpClient) =
        Retrofit.Builder()
            .baseUrl(SERVER_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Singleton
    @Provides
    fun providesAuthService(@DatingApi retrofit: Retrofit) = retrofit.create(AuthServiceImpl::class.java)
}