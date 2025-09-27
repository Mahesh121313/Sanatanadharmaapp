package com.srirudra.astrorudra.network

import retrofit2.http.Body
import retrofit2.http.POST

interface KundaliApi {
    @POST("api/kundali")
    suspend fun generateKundali(@Body req: KundaliRequest): KundaliResponse
}