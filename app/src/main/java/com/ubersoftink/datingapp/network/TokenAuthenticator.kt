package com.ubersoftink.datingapp.network

import com.ubersoftink.datingapp.BuildConfig
import com.ubersoftink.datingapp.data.local.TokenManager
import com.ubersoftink.datingapp.data.models.TokenPair
import jakarta.inject.Inject
import okhttp3.Authenticator
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.io.IOException
import java.util.concurrent.TimeUnit

class TokenAuthenticator @Inject constructor(
    private val tokenManager: TokenManager
) : Authenticator {

    private val lock = Any()

    private data class RefreshRequest(val refreshToken: String)

    private interface RefreshApi {
        @POST("/auth/refresh")
        fun refresh(@Body request: RefreshRequest): Call<TokenPair>
    }

    private val refreshApi: RefreshApi by lazy {
        val refreshClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(BuildConfig.SERVER_URL)
            .client(refreshClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RefreshApi::class.java)
    }

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) {
            tokenManager.clearTokens()
            return null
        }

        if (tokenManager.getRefreshToken() == null) {
            return null
        }

        synchronized(lock) {
            val latestAccessToken = tokenManager.getAccessToken()
            val requestAccessToken = extractBearerToken(response.request.header("Authorization"))

            // Другой поток уже обновил accessToken
            if (latestAccessToken != null && latestAccessToken != requestAccessToken) {
                return newRequestWithToken(response.request, latestAccessToken)
            }

            // Перечитываем refreshToken уже под блокировкой
            val refreshTokenToUse = tokenManager.getRefreshToken() ?: return null

            return try {
                val apiResponse = refreshApi.refresh(RefreshRequest(refreshTokenToUse)).execute()
                if (apiResponse.isSuccessful) {
                    val newTokens = apiResponse.body()
                    if (newTokens != null) {
                        tokenManager.saveTokens(newTokens.accessToken, newTokens.refreshToken)
                        newRequestWithToken(response.request, newTokens.accessToken)
                    } else {
                        null
                    }
                } else {
                    if (apiResponse.code() == 401 || apiResponse.code() == 403) {
                        tokenManager.clearTokens()
                    }
                    null
                }
            } catch (_: IOException) {
                // Сетевая ошибка: не затираем токены, сессия может быть ещё жива
                null
            }
        }
    }

    private fun extractBearerToken(header: String?): String? {
        if (header == null) return null
        return if (header.startsWith("Bearer ", ignoreCase = true)) {
            header.substring(7).trim()
        } else {
            header.trim()
        }
    }

    private fun newRequestWithToken(request: Request, token: String): Request {
        return request.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}