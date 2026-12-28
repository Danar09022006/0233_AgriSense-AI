package com.example.agrisenseai.data.remote.api

import com.example.agrisenseai.data.remote.dto.ApiResponse
import com.example.agrisenseai.data.remote.dto.DiagnosisDto
import com.example.agrisenseai.data.remote.dto.ScanDiagnosisRequest
import com.example.agrisenseai.data.remote.dto.VerifyDiagnosisRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface DiagnosisApiService {

    @GET("diagnoses")
    suspend fun getDiagnoses(
        @Query("search") search: String? = null,
        @Query("plant_id") plantId: String? = null,
        @Query("verified") verified: Boolean? = null
    ): Response<ApiResponse<List<DiagnosisDto>>>

    @POST("diagnoses/scan")
    suspend fun scanPlantDisease(
        @Body request: ScanDiagnosisRequest
    ): Response<ApiResponse<DiagnosisDto>>

    @PATCH("diagnoses/{id}/verify")
    suspend fun verifyDiagnosis(
        @Path("id") id: String,
        @Body request: VerifyDiagnosisRequest
    ): Response<ApiResponse<DiagnosisDto>>

    @DELETE("diagnoses/{id}")
    suspend fun deleteDiagnosis(
        @Path("id") id: String
    ): Response<ApiResponse<Unit>>
}
