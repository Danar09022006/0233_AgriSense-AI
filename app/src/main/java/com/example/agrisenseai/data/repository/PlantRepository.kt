package com.example.agrisenseai.data.repository

import android.content.Context
import android.net.Uri
import com.example.agrisenseai.R
import com.example.agrisenseai.data.local.LocalImageManager
import com.example.agrisenseai.data.remote.api.PlantApiService
import com.example.agrisenseai.data.remote.dto.PlantDto
import com.example.agrisenseai.data.remote.dto.PlantRequest
import com.example.agrisenseai.util.ApiErrorParser
import com.example.agrisenseai.util.Resource

class PlantRepository(
    private val context: Context,
    private val plantApiService: PlantApiService,
    private val localImageManager: LocalImageManager
) {

    suspend fun getPlants(search: String? = null): Resource<List<PlantDto>> {
        return try {
            val query = search?.trim()?.takeIf { it.isNotEmpty() }
            val response = plantApiService.getPlants(query)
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

    suspend fun getPlantById(id: String): Resource<PlantDto> {
        return try {
            val response = plantApiService.getPlantById(id)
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

    suspend fun createPlant(
        plantName: String,
        species: String,
        location: String,
        imageUri: Uri?
    ): Resource<PlantDto> {
        return try {
            val savedLocalPath = if (imageUri != null) {
                localImageManager.saveImageToInternalStorage(imageUri)
                    ?: return Resource.Error(context.getString(R.string.err_image_save_failed))
            } else {
                null
            }

            val response = plantApiService.createPlant(
                PlantRequest(
                    plantName = plantName.trim(),
                    species = species.trim(),
                    location = location.trim(),
                    localImagePath = savedLocalPath
                )
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Resource.Success(data = body.data, message = body.message)
            } else {
                // Rollback berkas lokal jika request ke server gagal
                localImageManager.deleteLocalImage(savedLocalPath)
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

    suspend fun updatePlant(
        id: String,
        plantName: String,
        species: String,
        location: String,
        newImageUri: Uri?,
        previousLocalImagePath: String?
    ): Resource<PlantDto> {
        return try {
            val nextLocalPath = if (newImageUri != null) {
                localImageManager.saveImageToInternalStorage(newImageUri)
                    ?: return Resource.Error(context.getString(R.string.err_image_save_failed))
            } else {
                previousLocalImagePath
            }

            val response = plantApiService.updatePlant(
                id = id,
                request = PlantRequest(
                    plantName = plantName.trim(),
                    species = species.trim(),
                    location = location.trim(),
                    localImagePath = nextLocalPath
                )
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                // Hapus berkas foto lama jika pengguna mengganti foto
                if (newImageUri != null && previousLocalImagePath != nextLocalPath) {
                    localImageManager.deleteLocalImage(previousLocalImagePath)
                }
                Resource.Success(data = body.data, message = body.message)
            } else {
                if (newImageUri != null) {
                    localImageManager.deleteLocalImage(nextLocalPath)
                }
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

    suspend fun deletePlant(id: String, localImagePath: String?): Resource<Unit> {
        return try {
            val response = plantApiService.deletePlant(id)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                // Hapus berkas foto lokal terkait (REQ-09)
                localImageManager.deleteLocalImage(localImagePath)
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