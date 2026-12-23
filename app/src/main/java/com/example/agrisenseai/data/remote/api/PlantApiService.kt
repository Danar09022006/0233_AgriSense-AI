package com.example.agrisenseai.data.remote.api

import com.example.agrisenseai.data.remote.dto.ApiResponse
import com.example.agrisenseai.data.remote.dto.PlantDto
import com.example.agrisenseai.data.remote.dto.PlantRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface PlantApiService {

    @GET("plants")
    suspend fun getPlants(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<PlantDto>>>

    @GET("plants/{id}")
    suspend fun getPlantById(
        @Path("id") id: String
    ): Response<ApiResponse<PlantDto>>

    @POST("plants")
    suspend fun createPlant(
        @Body request: PlantRequest
    ): Response<ApiResponse<PlantDto>>

    @PUT("plants/{id}")
    suspend fun updatePlant(
        @Path("id") id: String,
        @Body request: PlantRequest
    ): Response<ApiResponse<PlantDto>>

    @DELETE("plants/{id}")
    suspend fun deletePlant(
        @Path("id") id: String
    ): Response<ApiResponse<Unit>>
}