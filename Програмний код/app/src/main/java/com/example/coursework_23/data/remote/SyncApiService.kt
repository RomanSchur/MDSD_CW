package com.example.coursework_23.data.remote

import com.example.coursework_23.data.remote.dto.HealthResponseDto
import com.example.coursework_23.data.remote.dto.ServerAnalyticsDto
import com.example.coursework_23.data.remote.dto.SyncRequestPayload
import com.example.coursework_23.data.remote.dto.SyncResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface SyncApiService {
    @GET("api/health")
    suspend fun checkHealth(): HealthResponseDto

    @POST("api/sync")
    suspend fun syncDevice(@Body payload: SyncRequestPayload): SyncResponseDto

    @GET("api/analytics/{deviceId}")
    suspend fun getAnalytics(@Path("deviceId") deviceId: String): ServerAnalyticsDto
}
