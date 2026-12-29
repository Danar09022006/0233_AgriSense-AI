package com.example.agrisenseai.data.repository

import android.content.Context
import com.example.agrisenseai.R
import com.example.agrisenseai.data.remote.api.ScheduleApiService
import com.example.agrisenseai.data.remote.dto.CreateScheduleRequest
import com.example.agrisenseai.data.remote.dto.ScheduleDto
import com.example.agrisenseai.data.remote.dto.UpdateScheduleRequest
import com.example.agrisenseai.util.ApiErrorParser
import com.example.agrisenseai.util.DateUtils
import com.example.agrisenseai.util.Resource

class ScheduleRepository(
    private val context: Context,
    private val scheduleApiService: ScheduleApiService
) {

    suspend fun getSchedules(
        search: String? = null,
        plantId: String? = null,
        actionType: String? = null,
        isCompleted: Boolean? = null
    ): Resource<List<ScheduleDto>> {
        return try {
            val response = scheduleApiService.getSchedules(
                search = search?.trim()?.takeIf { it.isNotEmpty() },
                plantId = plantId?.trim()?.takeIf { it.isNotEmpty() },
                actionType = actionType?.trim()?.takeIf { it.isNotEmpty() },
                isCompleted = isCompleted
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

    suspend fun createSchedule(
        plantId: String,
        actionType: String,
        scheduleDate: String,
        notes: String?
    ): Resource<ScheduleDto> {
        return try {
            val response = scheduleApiService.createSchedule(
                CreateScheduleRequest(
                    plantId = plantId,
                    actionType = actionType.trim(),
                    scheduleDate = DateUtils.normalizeToApiDate(scheduleDate),
                    isCompleted = false,
                    notes = notes?.trim()?.takeIf { it.isNotEmpty() }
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

    suspend fun updateSchedule(
        id: String,
        actionType: String? = null,
        scheduleDate: String? = null,
        isCompleted: Boolean? = null,
        notes: String? = null
    ): Resource<ScheduleDto> {
        return try {
            val normalizedDate = scheduleDate?.let { DateUtils.normalizeToApiDate(it) }
            val response = scheduleApiService.updateSchedule(
                id = id,
                request = UpdateScheduleRequest(
                    actionType = actionType?.trim(),
                    scheduleDate = normalizedDate,
                    isCompleted = isCompleted,
                    notes = notes?.trim()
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

    suspend fun deleteSchedule(id: String): Resource<Unit> {
        return try {
            val response = scheduleApiService.deleteSchedule(id)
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