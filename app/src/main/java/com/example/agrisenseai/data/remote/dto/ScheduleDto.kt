package com.example.agrisenseai.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ScheduleDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("plant_id")
    val plantId: String,
    @SerializedName("plant_name")
    val plantName: String? = null,
    @SerializedName("species")
    val species: String? = null,
    @SerializedName("action_type")
    val actionType: String,
    @SerializedName("schedule_date")
    val scheduleDate: String,
    @SerializedName("is_completed")
    val isCompleted: Boolean = false,
    @SerializedName("notes")
    val notes: String? = null
)

data class CreateScheduleRequest(
    @SerializedName("plant_id")
    val plantId: String,
    @SerializedName("action_type")
    val actionType: String,
    @SerializedName("schedule_date")
    val scheduleDate: String,
    @SerializedName("is_completed")
    val isCompleted: Boolean = false,
    @SerializedName("notes")
    val notes: String? = null
)

data class UpdateScheduleRequest(
    @SerializedName("action_type")
    val actionType: String? = null,
    @SerializedName("schedule_date")
    val scheduleDate: String? = null,
    @SerializedName("is_completed")
    val isCompleted: Boolean? = null,
    @SerializedName("notes")
    val notes: String? = null
)