package com.example.agrisenseai.data.repository

import android.content.Context
import com.example.agrisenseai.R
import com.example.agrisenseai.data.remote.api.CatalogApiService
import com.example.agrisenseai.data.remote.dto.CatalogDto
import com.example.agrisenseai.data.remote.dto.CatalogRequest
import com.example.agrisenseai.util.ApiErrorParser
import com.example.agrisenseai.util.Resource

class CatalogRepository(
    private val context: Context,
    private val catalogApiService: CatalogApiService
) {

    suspend fun getCatalog(search: String? = null): Resource<List<CatalogDto>> {
        return try {
            val query = search?.trim()?.takeIf { it.isNotEmpty() }
            val response = catalogApiService.getCatalog(query)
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

    suspend fun createCatalogEntry(
        diseaseName: String,
        hostPlant: String,
        symptoms: String,
        treatmentGuide: String
    ): Resource<CatalogDto> {
        return try {
            val response = catalogApiService.createCatalogEntry(
                CatalogRequest(
                    diseaseName = diseaseName.trim(),
                    hostPlant = hostPlant.trim(),
                    symptoms = symptoms.trim(),
                    treatmentGuide = treatmentGuide.trim()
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

    suspend fun updateCatalogEntry(
        id: String,
        diseaseName: String,
        hostPlant: String,
        symptoms: String,
        treatmentGuide: String
    ): Resource<CatalogDto> {
        return try {
            val response = catalogApiService.updateCatalogEntry(
                id = id,
                request = CatalogRequest(
                    diseaseName = diseaseName.trim(),
                    hostPlant = hostPlant.trim(),
                    symptoms = symptoms.trim(),
                    treatmentGuide = treatmentGuide.trim()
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

    suspend fun deleteCatalogEntry(id: String): Resource<Unit> {
        return try {
            val response = catalogApiService.deleteCatalogEntry(id)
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