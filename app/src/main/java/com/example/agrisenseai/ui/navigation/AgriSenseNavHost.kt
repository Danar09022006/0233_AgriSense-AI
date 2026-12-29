package com.example.agrisenseai.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.agrisenseai.R
import com.example.agrisenseai.di.AppContainer
import com.example.agrisenseai.ui.auth.AuthViewModel
import com.example.agrisenseai.ui.auth.LoginScreen
import com.example.agrisenseai.ui.auth.RegisterScreen
import com.example.agrisenseai.ui.auth.SplashScreen
import com.example.agrisenseai.ui.catalog.CatalogDetailScreen
import com.example.agrisenseai.ui.catalog.CatalogFormScreen
import com.example.agrisenseai.ui.catalog.CatalogListScreen
import com.example.agrisenseai.ui.catalog.CatalogViewModel
import com.example.agrisenseai.ui.components.AgriBottomBar
import com.example.agrisenseai.ui.diagnosis.DiagnosisDetailScreen
import com.example.agrisenseai.ui.diagnosis.DiagnosisHistoryScreen
import com.example.agrisenseai.ui.diagnosis.DiagnosisViewModel
import com.example.agrisenseai.ui.diagnosis.ScanAiScreen
import com.example.agrisenseai.ui.plants.PlantDetailScreen
import com.example.agrisenseai.ui.plants.PlantFormScreen
import com.example.agrisenseai.ui.plants.PlantListScreen
import com.example.agrisenseai.ui.plants.PlantViewModel
import com.example.agrisenseai.ui.profile.ProfileScreen
import com.example.agrisenseai.ui.schedules.ScheduleListScreen
import com.example.agrisenseai.ui.schedules.ScheduleViewModel

@Composable
fun AgriSenseNavHost(
    appContainer: AppContainer
) {
    val navController = rememberNavController()

    val authViewModel: AuthViewModel = viewModel(factory = appContainer.viewModelFactory)
    val plantViewModel: PlantViewModel = viewModel(factory = appContainer.viewModelFactory)
    val diagnosisViewModel: DiagnosisViewModel = viewModel(factory = appContainer.viewModelFactory)
    val scheduleViewModel: ScheduleViewModel = viewModel(factory = appContainer.viewModelFactory)
    val catalogViewModel: CatalogViewModel = viewModel(factory = appContainer.viewModelFactory)

    val resetAllFeatureStates: () -> Unit = {
        plantViewModel.resetState()
        diagnosisViewModel.resetState()
        scheduleViewModel.resetState()
        catalogViewModel.resetState()
    }

    var loginBannerMessageRes by remember { mutableStateOf<Int?>(null) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = remember(currentRoute) {
        currentRoute != null && mainBottomNavItems.any { item ->
            currentRoute.startsWith(item.matchPrefix)
        }
    }

    // Tangani secara global jika Refresh Token habis / dicabut oleh server (REQ-03)
    LaunchedEffect(Unit) {
        appContainer.sessionManager.sessionExpiredEvent.collect {
            resetAllFeatureStates()
            loginBannerMessageRes = R.string.error_session_expired
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                AgriBottomBar(
                    currentRoute = currentRoute,
                    onNavigateTab = { tab ->
                        navController.navigate(tab.route) {
                            popUpTo(Screen.Plants.route) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(
                    isLoggedIn = authViewModel.isLoggedIn(),
                    onNavigateToLogin = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    },
                    onNavigateToMain = {
                        navController.navigate(Screen.Plants.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Login.route) {
                val messageRes = loginBannerMessageRes
                val resolvedMessage = messageRes?.let { stringResource(it) }
                LaunchedEffect(messageRes) {
                    if (messageRes != null) {
                        loginBannerMessageRes = null
                    }
                }
                LoginScreen(
                    viewModel = authViewModel,
                    initialMessage = resolvedMessage,
                    onLoginSuccess = {
                        navController.navigate(Screen.Plants.route) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    viewModel = authViewModel,
                    onRegisterSuccess = {
                        loginBannerMessageRes = R.string.msg_register_success
                        navController.popBackStack()
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            // Tab 1: Koleksi Tanaman (CRUDS 1 + File Storage Lokal)
            composable(Screen.Plants.route) {
                PlantListScreen(
                    viewModel = plantViewModel,
                    onPlantClick = { plantId ->
                        navController.navigate(Screen.PlantDetail.createRoute(plantId))
                    },
                    onAddPlantClick = {
                        navController.navigate(Screen.PlantForm.createRoute())
                    },
                    onOpenProfile = {
                        navController.navigate(Screen.Profile.route)
                    }
                )
            }

            composable(
                route = Screen.PlantDetail.route,
                arguments = listOf(
                    navArgument(Screen.PlantDetail.ARG_PLANT_ID) { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val plantId = backStackEntry.arguments?.getString(Screen.PlantDetail.ARG_PLANT_ID).orEmpty()
                PlantDetailScreen(
                    plantId = plantId,
                    viewModel = plantViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onEditPlant = { id ->
                        navController.navigate(Screen.PlantForm.createRoute(id))
                    },
                    onScanThisPlant = { id ->
                        navController.navigate(Screen.ScanAi.createRoute(id))
                    },
                    onViewPlantDiagnoses = { id ->
                        navController.navigate(Screen.DiagnosisHistory.createRoute(id))
                    },
                    onViewPlantSchedules = { id ->
                        navController.navigate(Screen.Schedules.createRoute(id))
                    }
                )
            }

            composable(
                route = Screen.PlantForm.route,
                arguments = listOf(
                    navArgument(Screen.PlantForm.ARG_PLANT_ID) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val plantId = backStackEntry.arguments?.getString(Screen.PlantForm.ARG_PLANT_ID)
                PlantFormScreen(
                    plantId = plantId,
                    viewModel = plantViewModel,
                    localImageManager = appContainer.localImageManager,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // Tab 2: Scan Penyakit AI (CRUDS 2 — REQ-11)
            composable(
                route = Screen.ScanAi.route,
                arguments = listOf(
                    navArgument(Screen.ScanAi.ARG_PLANT_ID) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val preselectedPlantId = backStackEntry.arguments?.getString(Screen.ScanAi.ARG_PLANT_ID)
                ScanAiScreen(
                    preselectedPlantId = preselectedPlantId,
                    plantViewModel = plantViewModel,
                    diagnosisViewModel = diagnosisViewModel,
                    localImageManager = appContainer.localImageManager,
                    onScanSuccessNavigateDetail = { diagnosisId ->
                        navController.navigate(Screen.DiagnosisDetail.createRoute(diagnosisId))
                    },
                    onOpenHistory = {
                        navController.navigate(Screen.DiagnosisHistory.createRoute())
                    },
                    onOpenProfile = {
                        navController.navigate(Screen.Profile.route)
                    }
                )
            }

            // Riwayat Diagnosa AI (REQ-12, REQ-15)
            composable(
                route = Screen.DiagnosisHistory.route,
                arguments = listOf(
                    navArgument(Screen.DiagnosisHistory.ARG_PLANT_ID) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val plantIdFilter = backStackEntry.arguments?.getString(Screen.DiagnosisHistory.ARG_PLANT_ID)
                DiagnosisHistoryScreen(
                    plantIdFilter = plantIdFilter,
                    viewModel = diagnosisViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onDiagnosisClick = { diagnosisId ->
                        navController.navigate(Screen.DiagnosisDetail.createRoute(diagnosisId))
                    }
                )
            }

            // Detail Diagnosa AI + Validasi Pakar Khusus Admin (REQ-13, REQ-14)
            composable(
                route = Screen.DiagnosisDetail.route,
                arguments = listOf(
                    navArgument(Screen.DiagnosisDetail.ARG_DIAGNOSIS_ID) { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val diagnosisId = backStackEntry.arguments?.getString(Screen.DiagnosisDetail.ARG_DIAGNOSIS_ID).orEmpty()
                DiagnosisDetailScreen(
                    diagnosisId = diagnosisId,
                    viewModel = diagnosisViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // Tab 3: Jadwal Perawatan Presisi (CRUDS 3 — REQ-16 s.d. REQ-20)
            composable(
                route = Screen.Schedules.route,
                arguments = listOf(
                    navArgument(Screen.Schedules.ARG_PLANT_ID) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val plantIdFilter = backStackEntry.arguments?.getString(Screen.Schedules.ARG_PLANT_ID)
                ScheduleListScreen(
                    plantIdFilter = plantIdFilter,
                    scheduleViewModel = scheduleViewModel,
                    plantViewModel = plantViewModel,
                    onNavigateBack = if (!plantIdFilter.isNullOrBlank()) {
                        { navController.popBackStack() }
                    } else {
                        null
                    },
                    onOpenProfile = { navController.navigate(Screen.Profile.route) }
                )
            }

            // Tab 4: Katalog Ensiklopedia Hama & Penyakit (CRUDS 4 & 5 — REQ-21 s.d. REQ-25)
            composable(Screen.Catalog.route) {
                CatalogListScreen(
                    viewModel = catalogViewModel,
                    onCatalogClick = { catalogId ->
                        navController.navigate(Screen.CatalogDetail.createRoute(catalogId))
                    },
                    onAddCatalogClick = {
                        navController.navigate(Screen.CatalogForm.createRoute())
                    },
                ) {
                    navController.navigate(Screen.Profile.route)
                }
            }

            composable(
                route = Screen.CatalogDetail.route,
                arguments = listOf(
                    navArgument(Screen.CatalogDetail.ARG_CATALOG_ID) { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val catalogId = backStackEntry.arguments?.getString(Screen.CatalogDetail.ARG_CATALOG_ID).orEmpty()
                CatalogDetailScreen(
                    catalogId = catalogId,
                    viewModel = catalogViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onEditCatalog = { id ->
                        navController.navigate(Screen.CatalogForm.createRoute(id))
                    }
                )
            }

            composable(
                route = Screen.DiagnosisHistory.route,
                arguments = listOf(
                    navArgument(Screen.DiagnosisHistory.ARG_PLANT_ID) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val plantIdFilter = backStackEntry.arguments?.getString(Screen.DiagnosisHistory.ARG_PLANT_ID)
                val plantState by plantViewModel.uiState.collectAsState()
                val plantNameFilter = remember(plantIdFilter, plantState.plants, plantState.selectedPlant) {
                    plantIdFilter?.let { id ->
                        plantState.selectedPlant?.takeIf { it.id == id }?.plantName
                            ?: plantState.plants.firstOrNull { it.id == id }?.plantName
                    }
                }
                DiagnosisHistoryScreen(
                    plantIdFilter = plantIdFilter,
                    plantNameFilter = plantNameFilter,
                    viewModel = diagnosisViewModel,
                    onClearPlantFilter = {},
                    onNavigateBack = { navController.popBackStack() },
                    onDiagnosisClick = { diagnosisId ->
                        navController.navigate(Screen.DiagnosisDetail.createRoute(diagnosisId))
                    }
                )
            }

            composable(
                route = Screen.CatalogForm.route,
                arguments = listOf(
                    navArgument(Screen.CatalogForm.ARG_CATALOG_ID) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val catalogId = backStackEntry.arguments?.getString(Screen.CatalogForm.ARG_CATALOG_ID)
                CatalogFormScreen(
                    catalogId = catalogId,
                    viewModel = catalogViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    viewModel = authViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onLogoutSuccess = {
                        resetAllFeatureStates()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}