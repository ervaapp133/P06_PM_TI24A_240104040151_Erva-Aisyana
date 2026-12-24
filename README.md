# WargaHub P06 — Jetpack Compose, Material 3, Autentikasi, Otorisasi, Permissions & Privasi

## Identitas Mahasiswa
- **Nama:** Erva Aisyana
- **NIM:** 240104040151
- **Kelas:** TI24A
- **Program Studi:** Teknologi Informasi — Universitas Islam Negeri Antasari Banjarmasin
- **Mata Kuliah:** Praktikum Pemrograman Mobile (PTI23043)
- **Dosen Pengampu:** Muhayat, M.IT
- **Package:** `id.antasari.p06.wargahub`

---

## Ringkasan Proyek
**WargaHub P06** adalah aplikasi MVP lokal pembelajaran berbasis **Android Kotlin, Jetpack Compose, Material Design 3, dan Room 3** yang mengimplementasikan alur lengkap:
1. **Halaman Depan & Privasi** (`WelcomeScreen` + `PrivacyDialog`)
2. **Autentikasi Lokal** (`LoginScreen` + `AuthRepository` dengan PBKDF2-HMAC-SHA256 120.000 iterasi, `Mutex`, dan sesi berbasis memori `StateFlow`)
3. **Empat Tab Utama** (`Beranda`, `Laporan`, `Layanan`, `Akun`) pada `NavigationBar`
4. **Otorisasi di Layer Repository** (`Policy` + `ReportRepository` + query Room terfilter `ownerId` dan `status`)
5. **Permissions Kontekstual & Privasi Notifikasi** (`POST_NOTIFICATIONS` pada API 33+, `VISIBILITY_SECRET`, tanpa konten laporan di notifikasi)
6. **Tema Terang / Gelap & Preferensi** (`Preferences` via `SharedPreferences` privat di `Dispatchers.IO`)

---

## Akun Demo (Fixture Praktikum)
Kata sandi ketiga akun: **`Warga#062026`**

| Email Demo | Nama | Peran | Hak Akses |
| :--- | :--- | :--- | :--- |
| `nadia@demo.local` | Nadia | `WARGA` | Buat, baca, ubah, hapus laporan milik sendiri (status `BARU`) |
| `raka@demo.local` | Raka | `WARGA` | Buat, baca, ubah, hapus laporan milik sendiri (status `BARU`) |
| `petugas@demo.local` | Petugas Demo | `PETUGAS` | Baca semua laporan, naikkan status `BARU -> DIPROSES -> SELESAI` |

---

## Konfigurasi Acuan
- **AGP:** 8.13.1 | **Gradle Wrapper:** 8.13
- **Kotlin & Compose Plugin:** 2.2.21
- **Compose BOM:** 2025.10.01 (Material 3)
- **KSP:** 2.3.12 | **Room 3:** 3.0.3 (`androidx.room3`) | **SQLite Framework:** 2.7.1
- **SDK:** `compileSdk 36`, `buildToolsVersion "36.0.0"`, `targetSdk 36`, `minSdk 26`
- **JVM Target:** Java 17 (JDK 17 / 21)

---

## Cara Membuka, Build, dan Pengujian di Android Studio
1. Ekstrak folder `WargaHubP06` (misal ke `D:\AndroidProjects\P06_Mobile\WargaHubP06`).
2. Buka Android Studio → **Open** → pilih folder `WargaHubP06`.
3. Tunggu proses **Gradle Sync** selesai (Android Studio akan mengunduh Gradle 8.13 dan dependensi secara otomatis).
4. Klik **Run** pada emulator/perangkat (disarankan API 33+ untuk uji dialog `POST_NOTIFICATIONS`).
5. Untuk menjalankan build & test via Terminal PowerShell (pastikan `gradle-wrapper.jar` tersedia atau jalankan melalui panel Gradle Android Studio):
```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebugAndroidTest
.\gradlew.bat connectedDebugAndroidTest
.\gradlew.bat lintDebug
```

---

## Arsitektur
```text
Compose UI (AuthScreens, HomeAndServices, ReportsScreen, FormAndDetail, AccountScreen)
    ↓ StateFlow / Event Callbacks
ViewModel (AppViewModel, FormViewModel, DetailViewModel)
    ↓ suspend / Flow
Repository (AuthRepository, ReportRepository, Preferences) + Policy & Validation
    ↓ SQLiteDriver / Android API
Room 3 Database (WargaDatabase, ReportDao, ReportEntity) & Notifier
```

---

## Lingkup Lokal & Keterbatasan
- Aplikasi berjalan 100% lokal pada satu perangkat (offline-first, tanpa `INTERNET` di Manifest).
- Akun demo dan hash verifier bersifat fixture pembelajaran, bukan autentikasi produksi.
- Sesi hanya tersimpan di memori (hilang setelah *Force Stop*, memerlukan login ulang).
- Status `BARU -> DIPROSES -> SELESAI` adalah simulasi lokal, bukan layanan kelurahan daring.
