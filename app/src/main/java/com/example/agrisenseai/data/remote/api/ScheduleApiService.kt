package com.example.agrisenseai.data.remote.api

import com.example.agrisenseai.data.remote.dto.ApiResponse
import com.example.agrisenseai.data.remote.dto.CreateScheduleRequest
import com.example.agrisenseai.data.remote.dto.ScheduleDto
import com.example.agrisenseai.data.remote.dto.UpdateScheduleRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ScheduleApiService {

    @GET("schedules")
    suspend fun getSchedules(
        @Query("search") search: String? = null,
        @Query("plant_id") plantId: String? = null,
        @Query("action_type") actionType: String? = null,
        @Query("is_completed") isCompleted: Boolean? = null
    ): Response<ApiResponse<List<ScheduleDto>>>

    @POST("schedules")
    suspend fun createSchedule(
        @Body request: CreateScheduleRequest
    ): Response<ApiResponse<ScheduleDto>>

    @PATCH("schedules/{id}")
    suspend fun updateSchedule(
        @Path("id") id: String,
        @Body request: UpdateScheduleRequest
    ): Response<ApiResponse<ScheduleDto>>

    @DELETE("schedules/{id}")
    suspend fun deleteSchedule(
        @Path("id") id: String
    ): Response<ApiResponse<Unit>>
}