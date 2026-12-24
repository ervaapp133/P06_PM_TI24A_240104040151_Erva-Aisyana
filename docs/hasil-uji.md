# Laporan Hasil Uji MVP — WargaHub P06

## 1. Identitas & Lingkungan Uji
- **Nama / NIM:** Erva Aisyana / 240104040151
- **Kelas / Prodi:** TI24A / Teknologi Informasi UIN Antasari Banjarmasin
- **Tanggal Uji:** *(isi tanggal pengujian aktual)*
- **Perangkat Uji 1 (API 33+):** *(isi nama emulator/HP & API level)*
- **Perangkat Uji 2 (API 26–32, opsional):** *(isi atau tulis: Belum Diuji)*
- **JDK / Android Studio / Build:** JDK 17/21, AGP 8.13.1, Kotlin 2.2.21, Room 3.0.3

---

## 2. Ringkasan Pengujian Otomatis
| Suite Pengujian | Perintah | Jumlah Test | Status Aktual |
| :--- | :--- | :---: | :--- |
| `PolicyAndValidationTest` (JVM) | `testDebugUnitTest` | 5 | *(Lulus / Gagal / Belum Diuji)* |
| `RepositoryTest` (Robolectric API 34) | `testDebugUnitTest` | 6 | *(Lulus / Gagal / Belum Diuji)* |
| `ComposeHostTest` (Robolectric UI) | `testDebugUnitTest` | 4 | *(Lulus / Gagal / Belum Diuji)* |
| `NavigationUiTest` (Instrumentation) | `connectedDebugAndroidTest` | 4 | *(Lulus / Gagal / Belum Diuji)* |
| Android Lint | `lintDebug` | - | *(Catat temuan relevan)* |

---

## 3. Matriks Pengujian Manual (M01–M28)
*(Isi kolom **Hasil Aktual**, **Status**, dan **Bukti** setelah menjalankan pengujian pada perangkat nyata/emulator.)*

| ID | Skenario | Hasil Aktual | Status | Bukti |
| :--- | :--- | :--- | :--- | :--- |
| M01 | Depan dan privasi | | Belum Diuji | `01_welcome_privacy.png` |
| M02 | Login salah | | Belum Diuji | `02_login_error.png` |
| M03 | Login benar (Nadia) | | Belum Diuji | `03_home_nadia.png` |
| M04 | Navigasi 4 tab & panduan | | Belum Diuji | `04_services_dialog.png` |
| M05 | Awal kosong | | Belum Diuji | `05_reports_empty.png` |
| M06 | Validasi form | | Belum Diuji | `06_form_validation.png` |
| M07 | Tambah P06-A-001 & A-002 | | Belum Diuji | `07_reports_list.png` |
| M08 | Cari, filter status & reset | | Belum Diuji | `08_search_filter.png` |
| M09 | Ubah isi A-001 (`BARU`) | | Belum Diuji | `09_edit_report.png` |
| M10 | Hapus batal | | Belum Diuji | `10_delete_cancel.png` |
| M11 | Hapus konfirmasi A-002 | | Belum Diuji | `11_delete_confirm.png` |
| M12 | Akun warga lain (Raka, B-001) | | Belum Diuji | `12_raka_isolation.png` |
| M13 | Role petugas baca semua | | Belum Diuji | `13_petugas_list.png` |
| M14 | Petugas naikkan status A-001 | | Belum Diuji | `14_petugas_status.png` |
| M15 | Pemilik buka A-001 setelah proses | | Belum Diuji | `15_nadia_locked.png` |
| M16 | Logout & tombol Back | | Belum Diuji | `16_logout_welcome.png` |
| M17 | Force stop & buka ulang | | Belum Diuji | `17_reopen_persist.png` |
| M18 | Tema gelap & urutan ID | | Belum Diuji | `18_dark_theme.png` |
| M19 | Izin ditunda/ditolak (API 33+) | | Belum Diuji | `19_permission_denied.png` |
| M20 | Izin diizinkan & uji notifikasi | | Belum Diuji | `20_notification_ok.png` |
| M21 | Cabut izin / blok channel | | Belum Diuji | `21_permission_revoked.png` |
| M22 | Uji API 26–32 | | Belum Diuji | `22_api_26_32.png` |
| M23 | Rotasi, keyboard & font besar | | Belum Diuji | `23_landscape_keyboard.png` |
| M24 | Ketukan berulang saat busy | | Belum Diuji | - |
| M25 | Akses ID tidak sah (`-99`) | | Belum Diuji | `RepositoryTest` |
| M26 | Audit privasi (Manifest/Logcat) | | Belum Diuji | `24_logcat_safe.png` |
| M27 | Mode pesawat (offline) | | Belum Diuji | - |
| M28 | Aksesibilitas & TalkBack | | Belum Diuji | - |

---

## 4. Jawaban Pertanyaan Refleksi (Bagian 9.4)
1. **Perbedaan autentikasi, otorisasi, dan permission Android:** Autentikasi memverifikasi identitas pengguna yang masuk (`AuthRepository.login`). Otorisasi menentukan aksi apa yang boleh dilakukan oleh akun tersebut (`Policy` & `ReportRepository`). Permission Android adalah izin sistem operasi untuk mengakses kemampuan perangkat seperti notifikasi (`POST_NOTIFICATIONS`), dan tidak pernah mengubah peran aplikasi.
2. **Mengapa role tidak diambil dari checkbox login atau SharedPreferences:** Karena input UI dan `SharedPreferences` mudah dimanipulasi dan tidak menjadi sumber kebenaran otorisasi. Peran hanya ditentukan dari hasil verifikasi akun pada `AuthRepository` dan disimpan di sesi memori.
3. **Bagaimana Repository menolak ID akun lain walau route dimanipulasi:** Setiap operasi (`get`, `forEdit`, `save`, `delete`, `advance`) dibungkus `auth.authorized { ... }` yang memeriksa sesi aktif, lalu memverifikasi `Policy.canRead/canEdit/canAdvance` terhadap `row.ownerId` dan `status`, serta diperkuat klausa SQL `WHERE id=:id AND ownerId=:owner AND status='BARU'`.
4. **Mengapa kata sandi tidak memakai `rememberSaveable`, sedangkan draf form di `ViewModel`:** Kata sandi bersifat sensitif sehingga tidak boleh disimpan ke *saved instance state* Android. Draf form disimpan di `FormViewModel` agar aman dari rotasi layar tanpa menulis kata sandi ke state yang dipersistensikan.
5. **Yang hilang dan tetap ada saat rotasi, logout, force stop, dan Clear storage:**
   - *Rotasi:* sesi, draf form, dan data Room tetap ada.
   - *Logout:* sesi memori & notifikasi dibersihkan; data Room dan preferensi tetap ada.
   - *Force stop:* sesi memori dan draf belum tersimpan hilang; data Room dan preferensi tetap ada.
   - *Clear storage:* seluruh database Room dan preferensi ikut terhapus.
6. **Mengapa notifikasi gagal tidak dianggap simpan laporan gagal:** Karena penulisan ke Room telah selesai dan berhasil; notifikasi hanya bersifat umpan balik tambahan (*best-effort*) sehingga dibungkus `try-catch` terpisah.
7. **Bagaimana Theme, Typography, Shapes, dan komponen bersama membentuk UI konsisten:** `WargaTheme` menetapkan satu sumber warna terang/gelap, skala tipografi, dan sudut komponen di akar aplikasi; `Page`, `InfoCard`, `Action`, `StatusBadge`, dan `ErrorText` memakainya ulang di seluruh layar.
8. **Bukti tambahan sebelum layak disebut MVP produksi:** Autentikasi backend/server terverifikasi, otorisasi sisi server, enkripsi data sensitif, audit log, kebijakan retensi & pemulihan akun, serta uji penetrasi dan uji kompatibilitas lintas perangkat nyata.
