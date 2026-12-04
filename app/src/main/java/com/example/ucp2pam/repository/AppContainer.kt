package com.example.ucp2pam.repository

import android.content.Context
import com.example.ucp2pam.datastore.TokenManager
import com.example.ucp2pam.network.AuthInterceptor
import com.example.ucp2pam.network.TernakApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

interface AppContainer {
    val ternakRepository: TernakRepository
}

class DefaultAppContainer(context: Context) : AppContainer {

    // 10.0.2.2 mengarah ke localhost komputer dari Emulator Android
    private val baseUrl = "http://10.0.2.2:3000/api/v1/"

    private val tokenManager = TokenManager(context)

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(tokenManager))
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val retrofitService: TernakApiService by lazy {
        retrofit.create(TernakApiService::class.java)
    }

    override val ternakRepository: TernakRepository by lazy {
        NetworkTernakRepository(retrofitService, tokenManager)
    }
}