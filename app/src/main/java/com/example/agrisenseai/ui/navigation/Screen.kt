package com.example.agrisenseai.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.agrisenseai.R

sealed class Screen(val route: String) {
    // Alur Autentikasi
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Register : Screen("register")

    // 4 Tab Utama Bottom Navigation Bar
    data object Plants : Screen("plants")

    data object ScanAi : Screen("scan_ai?plantId={plantId}") {
        const val ARG_PLANT_ID = "plantId"
        const val BASE_ROUTE = "scan_ai"

        fun createRoute(plantId: String? = null): String {
            return if (plantId.isNullOrBlank()) BASE_ROUTE else "$BASE_ROUTE?$ARG_PLANT_ID=$plantId"
        }
    }

    data object Schedules : Screen("schedules?plantId={plantId}") {
        const val ARG_PLANT_ID = "plantId"
        const val BASE_ROUTE = "schedules"

        fun createRoute(plantId: String? = null): String {
            return if (plantId.isNullOrBlank()) BASE_ROUTE else "$BASE_ROUTE?$ARG_PLANT_ID=$plantId"
        }
    }

    data object Catalog : Screen("catalog")

    // Profil Pengguna
    data object Profile : Screen("profile")

    // Halaman Detail & Form Tanaman (Tahap 5)
    data object PlantDetail : Screen("plant_detail/{plantId}") {
        const val ARG_PLANT_ID = "plantId"
        fun createRoute(plantId: String): String = "plant_detail/$plantId"
    }

    data object PlantForm : Screen("plant_form?plantId={plantId}") {
        const val ARG_PLANT_ID = "plantId"
        fun createRoute(plantId: String? = null): String {
            return if (plantId.isNullOrBlank()) "plant_form" else "plant_form?$ARG_PLANT_ID=$plantId"
        }
    }

    // Halaman Riwayat & Detail Diagnosa AI (Tahap 6)
    data object DiagnosisHistory : Screen("diagnosis_history?plantId={plantId}") {
        const val ARG_PLANT_ID = "plantId"
        fun createRoute(plantId: String? = null): String {
            return if (plantId.isNullOrBlank()) "diagnosis_history" else "diagnosis_history?$ARG_PLANT_ID=$plantId"
        }
    }

    data object DiagnosisDetail : Screen("diagnosis_detail/{diagnosisId}") {
        const val ARG_DIAGNOSIS_ID = "diagnosisId"
        fun createRoute(diagnosisId: String): String = "diagnosis_detail/$diagnosisId"
    }

    // Halaman Detail & Form Katalog Penyakit (Tahap 8)
    data object CatalogDetail : Screen("catalog_detail/{catalogId}") {
        const val ARG_CATALOG_ID = "catalogId"
        fun createRoute(catalogId: String): String = "catalog_detail/$catalogId"
    }

    data object CatalogForm : Screen("catalog_form?catalogId={catalogId}") {
        const val ARG_CATALOG_ID = "catalogId"
        fun createRoute(catalogId: String? = null): String {
            return if (catalogId.isNullOrBlank()) "catalog_form" else "catalog_form?$ARG_CATALOG_ID=$catalogId"
        }
    }
}

data class BottomNavItem(
    val route: String,
    val matchPrefix: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector
)

val mainBottomNavItems = listOf(
    BottomNavItem(
        route = Screen.Plants.route,
        matchPrefix = Screen.Plants.route,
        labelRes = R.string.nav_plants,
        icon = Icons.Default.Eco
    ),
    BottomNavItem(
        route = Screen.ScanAi.BASE_ROUTE,
        matchPrefix = Screen.ScanAi.BASE_ROUTE,
        labelRes = R.string.nav_scan,
        icon = Icons.Default.CenterFocusStrong
    ),
    BottomNavItem(
        route = Screen.Schedules.BASE_ROUTE,
        matchPrefix = Screen.Schedules.BASE_ROUTE,
        labelRes = R.string.nav_schedules,
        icon = Icons.Default.CalendarMonth
    ),
    BottomNavItem(
        route = Screen.Catalog.route,
        matchPrefix = Screen.Catalog.route,
        labelRes = R.string.nav_catalog,
        icon = Icons.Default.MenuBook
    )
)