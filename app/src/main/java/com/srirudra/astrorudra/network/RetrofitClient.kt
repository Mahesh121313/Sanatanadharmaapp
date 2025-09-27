package com.srirudra.astrorudra.network

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.TimeZone
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // If you run on Android emulator set this true (emulator -> host machine = 10.0.2.2)
    private const val USE_EMULATOR = false

    // physical PC LAN IP (change to the IP your server showed). Must end with '/'
    // Example: "http://192.168.31.175:8000/"
    private const val LAN_BASE = "http://192.168.31.175:8000/"

    // emulator base
    private const val EMU_BASE = "http://10.0.2.2:8000/"

    private val BASE_URL = if (USE_EMULATOR) EMU_BASE else LAN_BASE

    /**
     * Interceptor that adds timezone offset (in minutes) to each request header:
     *   X-TZ-OFFSET: <offset_in_minutes>
     *
     * Server can read this header to convert local device time to UTC/julian calculations.
     */
    private val tzOffsetInterceptor = Interceptor { chain ->
        val tz = TimeZone.getDefault()
        val offsetMillis = tz.getOffset(System.currentTimeMillis())
        val offsetMinutes = offsetMillis / 60_000 // ms to minutes
        val original: Request = chain.request()
        val req = original.newBuilder()
            .header("X-TZ-OFFSET", offsetMinutes.toString())
            .build()
        chain.proceed(req)
    }

    private val client by lazy {
        val logger = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(logger)
            .addInterceptor(tzOffsetInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL) // must end with '/'
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: KundaliApi by lazy {
        retrofit.create(KundaliApi::class.java)
    }
}