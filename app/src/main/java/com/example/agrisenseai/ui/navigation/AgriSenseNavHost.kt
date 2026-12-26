package com.example.agrisenseai.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.agrisenseai.ui.components.AgriBottomBar
import com.example.agrisenseai.ui.components.EmptyStateView
import com.example.agrisenseai.ui.plants.PlantDetailScreen
import com.example.agrisenseai.ui.plants.PlantFormScreen
import com.example.agrisenseai.ui.plants.PlantListScreen
import com.example.agrisenseai.ui.plants.PlantViewModel
import com.example.agrisenseai.ui.profile.ProfileScreen

@Composable
fun AgriSenseNavHost(
    appContainer: AppContainer
) {
    val navController = rememberNavController()

    val authViewModel: AuthViewModel = viewModel(factory = appContainer.viewModelFactory)
    val plantViewModel: PlantViewModel = viewModel(factory = appContainer.viewModelFactory)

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

            // Tab 2: Scan Penyakit AI (akan diganti ScanAiScreen di Tahap 6)
            composable(
                route = Screen.ScanAi.route,
                arguments = listOf(
                    navArgument(Screen.ScanAi.ARG_PLANT_ID) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) {
                TabPlaceholderScreen(
                    titleRes = R.string.scan_title,
                    icon = Icons.Default.CenterFocusStrong,
                    onOpenProfile = { navController.navigate(Screen.Profile.route) }
                )
            }

            // Rute Riwayat Diagnosa (sementara placeholder hingga Tahap 6)
            composable(
                route = Screen.DiagnosisHistory.route,
                arguments = listOf(
                    navArgument(Screen.DiagnosisHistory.ARG_PLANT_ID) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) {
                TabPlaceholderScreen(
                    titleRes = R.string.diagnosis_history_title,
                    icon = Icons.Default.CenterFocusStrong,
                    onOpenProfile = { navController.navigate(Screen.Profile.route) }
                )
            }

            // Tab 3: Jadwal Perawatan (akan diganti ScheduleListScreen di Tahap 7)
            composable(
                route = Screen.Schedules.route,
                arguments = listOf(
                    navArgument(Screen.Schedules.ARG_PLANT_ID) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) {
                TabPlaceholderScreen(
                    titleRes = R.string.schedules_title,
                    icon = Icons.Default.CalendarMonth,
                    onOpenProfile = { navController.navigate(Screen.Profile.route) }
                )
            }

            // Tab 4: Katalog Ensiklopedia Penyakit (akan diganti CatalogListScreen di Tahap 8)
            composable(Screen.Catalog.route) {
                TabPlaceholderScreen(
                    titleRes = R.string.catalog_title,
                    icon = Icons.Default.MenuBook,
                    onOpenProfile = { navController.navigate(Screen.Profile.route) }
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    viewModel = authViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onLogoutSuccess = {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TabPlaceholderScreen(
    @StringRes titleRes: Int,
    icon: ImageVector,
    onOpenProfile: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = titleRes)) },
                actions = {
                    IconButton(onClick = onOpenProfile) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = stringResource(R.string.cd_profile)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            EmptyStateView(
                icon = icon,
                title = stringResource(id = titleRes),
                description = stringResource(R.string.app_tagline)
            )
        }
    }
}