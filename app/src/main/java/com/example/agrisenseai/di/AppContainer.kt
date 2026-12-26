package com.example.agrisenseai.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.agrisenseai.data.local.LocalImageManager
import com.example.agrisenseai.data.local.SessionManager
import com.example.agrisenseai.data.remote.RetrofitClient
import com.example.agrisenseai.data.remote.api.AuthApiService
import com.example.agrisenseai.data.remote.api.PlantApiService
import com.example.agrisenseai.data.repository.AuthRepository
import com.example.agrisenseai.data.repository.PlantRepository
import com.example.agrisenseai.ui.auth.AuthViewModel
import com.example.agrisenseai.ui.plants.PlantViewModel
import retrofit2.Retrofit

class AppContainer(private val appContext: Context) {

    val sessionManager: SessionManager by lazy {
        SessionManager(appContext)
    }

    val localImageManager: LocalImageManager by lazy {
        LocalImageManager(appContext)
    }

    val retrofit: Retrofit by lazy {
        RetrofitClient.createRetrofit(sessionManager)
    }

    private val authApiService: AuthApiService by lazy {
        retrofit.create(AuthApiService::class.java)
    }

    private val plantApiService: PlantApiService by lazy {
        retrofit.create(PlantApiService::class.java)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(
            context = appContext,
            authApiService = authApiService,
            sessionManager = sessionManager
        )
    }

    val plantRepository: PlantRepository by lazy {
        PlantRepository(
            context = appContext,
            plantApiService = plantApiService,
            localImageManager = localImageManager
        )
    }

    val viewModelFactory: ViewModelProvider.Factory by lazy {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return when {
                    modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                        AuthViewModel(authRepository) as T
                    }
                    modelClass.isAssignableFrom(PlantViewModel::class.java) -> {
                        PlantViewModel(plantRepository) as T
                    }
                    else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
                }
            }
        }
    }
}