# README

# 🌿 AgriSense AI — Android Mobile App (Jetpack Compose + MVVM)

Aplikasi mobile Android **AgriSense AI** (*Aplikasi Diagnosa Penyakit Tanaman & Jurnal Perawatan Presisi*) yang dibangun 100% menggunakan **Kotlin** dan **Jetpack Compose** sebagai Project Akhir Mata Kuliah **Pengembangan Aplikasi Mobile (PAM) 2026**.

- **Tema:** Artificial Intelligence (Diagnosa Penyakit Daun Berbasis Google Gemini AI)
- **Backend REST API:** Node.js Express + PostgreSQL 15+ + JWT + Google Gemini API

---

## ✨ Fitur Utama & Keselarasan SRS (`REQ-01` s.d. `REQ-25`)

| Modul | Fitur & Operasi |
| --- | --- |
| **Autentikasi & Otorisasi** | Register (validasi email & password ≥ 6 karakter), Login JWT (`access_token` & `refresh_token`), Auto-Refresh Token (`OkHttp Authenticator` + rotasi token), Role-Based UI (`user` vs `admin`), Logout |
| **Koleksi Tanaman & File Storage** | **CRUDS penuh** koleksi tanaman + simpan, baca (Coil), ganti, dan hapus berkas foto fisik pada penyimpanan internal lokal (`context.filesDir/plant_images/`) |
| **Diagnosa Penyakit AI & Validasi Pakar** | **CRUDS penuh** pemindaian foto daun (kompresi & Base64) ke Gemini AI via REST API, tampilan confidence score & disclaimer, filter/search riwayat, serta **Panel Validasi Pakar khusus Admin** |
| **Jadwal Perawatan Presisi** | **CRUDS penuh** jadwal penyiraman/pemupukan/pengobatan/pemangkasan dengan Material 3 DatePicker, pengelompokan **Mendatang vs Selesai**, checklist real-time, search & filter |
| **Katalog Ensiklopedia Penyakit** | **CRUDS penuh** direktori hama & penyakit: Search & Read untuk semua peran, serta tombol Tambah/Edit/Hapus secara kondisional khusus peran **Admin (Pakar Agronomi)** |

---

## 🏗️ Arsitektur & Tech Stack

- **Bahasa & UI:** 100% Kotlin + Jetpack Compose + Material Design 3 (*zero XML Layout Views*, *zero hardcoded string/dimen* melalui `strings.xml` & `dimens.xml`)
- **State Management:** **MVVM** (`UiState` immutable + `StateFlow` di `ViewModel`, terpisah dari UI)
- **Navigasi:** Multi-page murni **Navigation Compose** (13 layar + Bottom Navigation Bar 4 tab)
- **Dependency Injection:** Manual DI melalui `AppContainer` (`AgriSenseApplication`)
- **Networking & Keamanan:** Retrofit 2, Gson, OkHttp 4 (`AuthInterceptor` + `TokenAuthenticator` thread-safe)
- **Database:** PostgreSQL 15+ melalui Backend REST API (**tidak menggunakan Room/SQLite**)
- **Local File Storage & Media:** `context.filesDir` (`LocalImageManager`), `FileProvider` (`TakePicture`), `PickVisualMedia`, dan Coil Compose

### 📁 Struktur Folder Proyek

```
app/src/main/java/com/example/agrisenseai/
├── AgriSenseApplication.kt
├── MainActivity.kt
├── di/
│   └── AppContainer.kt
├── data/
│   ├── local/
│   │   ├── SessionManager.kt
│   │   └── LocalImageManager.kt
│   ├── remote/
│   │   ├── RetrofitClient.kt
│   │   ├── AuthInterceptor.kt
│   │   ├── TokenAuthenticator.kt
│   │   ├── api/        (Auth, Plant, Diagnosis, Schedule, Catalog ApiService)
│   │   └── dto/        (ApiResponse + DTO 5 entitas utama)
│   └── repository/     (Auth, Plant, Diagnosis, Schedule, Catalog Repository)
├── util/
│   ├── Resource.kt
│   ├── DateUtils.kt
│   └── ValidationUtils.kt
└── ui/
    ├── theme/          (Color.kt, Type.kt, Theme.kt)
    ├── components/     (CommonComponents, ImagePickerSection, AgriBottomBar)
    ├── navigation/     (Screen.kt, AgriSenseNavHost.kt)
    ├── auth/           (Splash, Login, Register + AuthViewModel)
    ├── profile/        (ProfileScreen)
    ├── plants/         (PlantList, PlantDetail, PlantForm + PlantViewModel)
    ├── diagnosis/      (ScanAi, DiagnosisHistory, DiagnosisDetail + DiagnosisViewModel)
    ├── schedules/      (ScheduleList, ScheduleFormDialog + ScheduleViewModel)
    └── catalog/        (CatalogList, CatalogDetail, CatalogForm + CatalogViewModel)
```

---

## 📅 Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **AgriSense AI** yang direkonstruksi secara riil berdasarkan riwayat git commit:

### 📅 Minggu 10 - 11

- **Membuat Backend** : [**Backend API-AgriSense-AI**](https://github.com/Danar09022006/0233_API_AgriSense-AI.git)

### 📅 Minggu 12

- **Inisialisasi & Setup Lingkungan** (`1dd188e`, `ce19e78`, `61be1a7`, `5dd6ffd`, `fbdbfae`): Initial commit proyek Android Jetpack Compose, penambahan dependensi Gradle (`app/build.gradle.kts`, `gradle/libs.versions.toml`), konfigurasi izin internet, kamera, `FileProvider` pada `AndroidManifest.xml`, serta konfigurasi `file_paths.xml` dan `network_security_config.xml`.
- **Resource, Tema Material 3 & Komponen UI Umum** (`dcaa41e`, `974edc9`, `ecfae0b`, `aa618a7`, `c37bbba`, `0693b01`, `5b2437f`, `f685b65`, `43b0810`, `48c31de`, `4e781b7`): Sentralisasi seluruh string resource (`strings.xml`) dan dimensi (`dimens.xml`), implementasi palet warna terang/gelap, status warna agronomi, tipografi, dan tema kustom (`Color.kt`, `Type.kt`, `Theme.kt`), serta komponen UI global reusable (`LoadingView`, `EmptyStateView`, `ErrorStateView`, `AgriSearchBar`, `ConfirmDeleteDialog`, `StatusBadge`, `RoleBadge`).
- **Utilitas Core, Penyimpanan Lokal & Networking JWT** (`ee9c61e`, `e08c404`, `244bf5f`, `dad0253`, `5c64c25`, `8ddfcfc`, `fcadde6`, `1004409`, `f0cb245`, `0a38d68`, `0b3d197`, `06d9949`, `ba2a982`): Pembuatan `DateUtils`, `ValidationUtils`, wrapper `Resource` & `ApiErrorParser`, manajemen sesi lokal (`SessionManager`), penyimpanan serta optimasi sampling gambar lokal (`LocalImageManager`), dan lapisan jaringan (`ApiResponse`, `RetrofitClient`, `AuthInterceptor`, `TokenAuthenticator` untuk auto-refresh JWT).

### 📅 Minggu 13

- **Sistem Autentikasi, Profil & Kerangka Navigasi** (`194d058`, `6b4de0f`, `7580fe1`, `98da1f7`, `9aaad35`, `fc2a761`, `9a27d5f`, `9deccc8`, `689c0b9`, `c8c8a2d`, `8b51615`, `300c2be`, `c64dd16`, `429d706`, `75a4a67`): Implementasi alur autentikasi lengkap (`AuthApiService`, `AuthDto`, `AuthRepository`, `AuthViewModel`, `AuthUiState`), layar `SplashScreen`, `LoginScreen`, `RegisterScreen`, dan `ProfileScreen`, setup Dependency Injection (`AppContainer`, `AgriSenseApplication`), komponen `AgriBottomBar`, serta integrasi `Screen` dan `AgriSenseNavHost` pada `MainActivity`.
- **Modul Koleksi Tanaman & Manajemen Foto Lokal** (`ac69439`, `69b06bf`, `b3afdd8`, `7800077`, `370e876`, `bf1655b`, `81f53e9`, `bea4d1e`, `d41789c`, `5d0ccec`, `57bfdbc`, `cab584b`, `0c53be4`, `081dd32`, `b3bd8e9`): Implementasi CRUDS koleksi tanaman (`PlantApiService`, `PlantDto`, `PlantRepository`, `PlantViewModel`, `PlantUiState`), komponen pemilihan/pengambilan foto (`ImagePickerSection`), layar `PlantListScreen` (`PlantCardItem`), `PlantFormScreen`, `PlantDetailScreen`, serta penambahan rute navigasi fitur tanaman dan riwayat diagnosa.

### 📅 Minggu 14

- **Modul Diagnosa Penyakit AI** (`cde8655`, `907ff20`, `379806d`, `4d31610`, `6d32c15`, `5e8f463`): Implementasi fitur pemindaian penyakit daun berbasis AI (`DiagnosisApiService`, `DiagnosisDto`, `DiagnosisRepository`, `DiagnosisViewModel`, `DiagnosisUiState`) beserta layar `ScanAiScreen`, `DiagnosisHistoryScreen`, dan `DiagnosisDetailScreen`.
- **Modul Jadwal Perawatan Presisi** (`15ddb6a`, `e954298`, `5e0fa51`, `1882340`, `e3c240b`): Implementasi CRUDS jadwal perawatan tanaman (`ScheduleApiService`, `ScheduleDto`, `ScheduleRepository`, `ScheduleViewModel`, `ScheduleUiState`) dengan layar `ScheduleListScreen` dan dialog input `ScheduleFormDialog`.

### 📅 Minggu 15

- **Modul Katalog Ensiklopedia Penyakit** (`a1757f8`, `fc66df5`, `ffc1d8d`, `11d6f2a`, `82d655f`): Implementasi CRUDS katalog penyakit berbasis peran (`CatalogApiService`, `CatalogDto`, `CatalogRepository`, `CatalogViewModel`, `CatalogUiState`) beserta layar `CatalogListScreen`, `CatalogDetailScreen`, dan `CatalogFormScreen`.
- **Integrasi Navigasi Penuh, State Reset & Penyempurnaan UX** (`f54f24e`, `5f42e9c`, `3d3de0d`, `151c813`, `60d998f`, `771759d`, `abfecfa`): Penambahan status `isAdmin` dan fungsi `resetState` lintas ViewModel, penanganan UI event (`consumeFormSaved`, `consumeDeletedEvent`), penambahan tombol refresh, `InlineLoadingBar`, dan `PlantFilterBanner`, serta integrasi akhir seluruh dependency di `AppContainer` dan rute navigasi penuh pada `AgriSenseNavHost`.