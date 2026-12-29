package com.example.agrisenseai.data.remote.api

import com.example.agrisenseai.data.remote.dto.ApiResponse
import com.example.agrisenseai.data.remote.dto.CatalogDto
import com.example.agrisenseai.data.remote.dto.CatalogRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface CatalogApiService {

    @GET("catalog")
    suspend fun getCatalog(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<CatalogDto>>>

    @POST("catalog")
    suspend fun createCatalogEntry(
        @Body request: CatalogRequest
    ): Response<ApiResponse<CatalogDto>>

    @PUT("catalog/{id}")
    suspend fun updateCatalogEntry(
        @Path("id") id: String,
        @Body request: CatalogRequest
    ): Response<ApiResponse<CatalogDto>>

    @DELETE("catalog/{id}")
    suspend fun deleteCatalogEntry(
        @Path("id") id: String
    ): Response<ApiResponse<Unit>>
}