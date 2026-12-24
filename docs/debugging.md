# Catatan Debugging — WargaHub P06

- **Nama / NIM:** Erva Aisyana / 240104040151
- **Kelas:** TI24A — Teknologi Informasi UIN Antasari Banjarmasin

---

## Eksperimen Reproduksi Bug Validasi Terkendali (Langkah 6.L.4)
- **Langkah reproduksi:** Ubah sementara batas minimum judul pada `Validation.errors` di `Models.kt` dari `5..100` menjadi `4..100`, lalu jalankan `./gradlew.bat testDebugUnitTest --tests "*.PolicyAndValidationTest"`.
- **Hasil yang diharapkan:** Test `validationBoundaries` gagal karena judul 4 karakter (`"1234"`) tidak lagi menghasilkan error `"title"`.
- **Hasil aktual:** *(Catat output assertion failure aktual saat dijalankan di Android Studio)*
- **Bukti aman:** Screenshot hasil kegagalan test & screenshot setelah perbaikan lulus kembali (tanpa menampilkan kata sandi/data sensitif).
- **Dugaan penyebab:** Perubahan batas bawah panjang judul pada `Validation.errors` membuat validasi terlalu longgar di bawah spesifikasi modul (5–100 karakter).
- **Perbaikan:** Kembalikan kondisi ke `if (d.title.trim().length !in 5..100) put("title", "Judul 5-100 karakter.")`.
- **Hasil uji ulang:** *(Jalankan ulang `PolicyAndValidationTest` dan catat status Lulus)*

---

## Catatan Breakpoint & Logcat (Langkah 6.L.1–6.L.2)
- **Filter Logcat:** `package:mine tag:WargaHubP06`
- **Event yang diamati:** `AUTH_REJECTED`, `SAVE_OK`, `SAVE_REJECTED`, `ACTION_OK`, `ACTION_REJECTED` (dipastikan tidak ada email, kata sandi, judul, lokasi, atau deskripsi laporan yang tercetak di Logcat).
- **Lokasi Breakpoint:** `ReportRepository.kt` di fungsi `save()` pada pemeriksaan `Policy.canCreate(u)` / `Policy.canEdit(u, r.ownerId, r.state())`.
