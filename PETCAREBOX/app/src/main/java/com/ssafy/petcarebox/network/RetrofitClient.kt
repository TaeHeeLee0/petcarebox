package com.ssafy.petcarebox.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // 에뮬레이터 IP: 10.0.2.2 / 실제 기기: PC의 IP 주소(예: 192.168.0.x)
    //private const val BASE_URL = "http://10.0.2.2:8080/"
    //태희
    //private const val BASE_URL = "http://192.168.33.119:8080/"
    //태희 집
    private const val BASE_URL = "http://192.168.35.210:8080/"
    //우택
    //private const val BASE_URL = "http://192.168.33.120:8080/"
    //우택 집
    //private const val BASE_URL = "http://192.168.35.89:8080/"

    private val okHttpClient by lazy {
        val logger = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY // 로그창에서 통신 내용 확인 가능
        }
        OkHttpClient.Builder()
            .addInterceptor(logger)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: ApplicationApi by lazy {
        retrofit.create(ApplicationApi::class.java)
    }
}