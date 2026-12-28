package com.example.agrisenseai.data.repository

import android.content.Context
import android.net.Uri
import com.example.agrisenseai.R
import com.example.agrisenseai.data.local.LocalImageManager
import com.example.agrisenseai.data.remote.api.DiagnosisApiService
import com.example.agrisenseai.data.remote.dto.DiagnosisDto
import com.example.agrisenseai.data.remote.dto.ScanDiagnosisRequest
import com.example.agrisenseai.data.remote.dto.VerifyDiagnosisRequest
import com.example.agrisenseai.util.ApiErrorParser
import com.example.agrisenseai.util.Resource

data class DiagnosisListPayload(
    val items: List<DiagnosisDto>,
    val disclaimer: String?
)

data class ScanDiagnosisPayload(
    val diagnosis: DiagnosisDto,
    val disclaimer: String?
)

class DiagnosisRepository(
    private val context: Context,
    private val diagnosisApiService: DiagnosisApiService,
    private val localImageManager: LocalImageManager
) {

    suspend fun getDiagnoses(
        search: String? = null,
        plantId: String? = null,
        verified: Boolean? = null
    ): Resource<DiagnosisListPayload> {
        return try {
            val query = search?.trim()?.takeIf { it.isNotEmpty() }
            val validPlantId = plantId?.trim()?.takeIf { it.isNotEmpty() }
            val response = diagnosisApiService.getDiagnoses(
                search = query,
                plantId = validPlantId,
                verified = verified
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Resource.Success(
                    data = DiagnosisListPayload(
                        items = body.data,
                        disclaimer = body.disclaimer
                    ),
                    message = body.message
                )
            } else {
                Resource.Error(
                    message = ApiErrorParser.parseError(
                        response = response,
                        fallbackMessage = context.getString(R.string.error_generic)
                    ),
                    code = response.code()
                )
            }
        } catch (e: Exception) {
            Resource.Error(
                message = ApiErrorParser.parseException(
                    throwable = e,
                    networkFallback = context.getString(R.string.error_network),
                    genericFallback = context.getString(R.string.error_generic)
                )
            )
        }
    }

    suspend fun scanPlantDisease(
        plantId: String,
        imageUri: Uri
    ): Resource<ScanDiagnosisPayload> {
        return try {
            val encoded = localImageManager.encodeUriToBase64(imageUri)
                ?: return Resource.Error(context.getString(R.string.err_image_save_failed))

            val (base64Data, mimeType) = encoded
            val response = diagnosisApiService.scanPlantDisease(
                ScanDiagnosisRequest(
                    plantId = plantId,
                    imageBase64 = base64Data,
                    mimeType = mimeType
                )
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Resource.Success(
                    data = ScanDiagnosisPayload(
                        diagnosis = body.data,
                        disclaimer = body.disclaimer
                    ),
                    message = body.message
                )
            } else {
                Resource.Error(
                    message = ApiErrorParser.parseError(
                        response = response,
                        fallbackMessage = context.getString(R.string.error_generic)
                    ),
                    code = response.code()
                )
            }
        } catch (e: Exception) {
            Resource.Error(
                message = ApiErrorParser.parseException(
                    throwable = e,
                    networkFallback = context.getString(R.string.error_network),
                    genericFallback = context.getString(R.string.error_generic)
                )
            )
        }
    }

    suspend fun verifyDiagnosis(
        diagnosisId: String,
        isVerified: Boolean,
        expertNotes: String?
    ): Resource<DiagnosisDto> {
        return try {
            val cleanedNotes = expertNotes?.trim()?.takeIf { it.isNotEmpty() }
            val response = diagnosisApiService.verifyDiagnosis(
                id = diagnosisId,
                request = VerifyDiagnosisRequest(
                    isVerifiedByExpert = isVerified,
                    expertNotes = cleanedNotes
                )
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Resource.Success(data = body.data, message = body.message)
            } else {
                Resource.Error(
                    message = ApiErrorParser.parseError(
                        response = response,
                        fallbackMessage = context.getString(R.string.error_generic)
                    ),
                    code = response.code()
                )
            }
        } catch (e: Exception) {
            Resource.Error(
                message = ApiErrorParser.parseException(
                    throwable = e,
                    networkFallback = context.getString(R.string.error_network),
                    genericFallback = context.getString(R.string.error_generic)
                )
            )
        }
    }

    suspend fun deleteDiagnosis(diagnosisId: String): Resource<Unit> {
        return try {
            val response = diagnosisApiService.deleteDiagnosis(diagnosisId)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Resource.Success(data = Unit, message = body.message)
            } else {
                Resource.Error(
                    message = ApiErrorParser.parseError(
                        response = response,
                        fallbackMessage = context.getString(R.string.error_generic)
                    ),
                    code = response.code()
                )
            }
        } catch (e: Exception) {
            Resource.Error(
                message = ApiErrorParser.parseException(
                    throwable = e,
                    networkFallback = context.getString(R.string.error_network),
                    genericFallback = context.getString(R.string.error_generic)
                )
            )
        }
    }
}