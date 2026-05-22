# Mobile7 - Aplikasi Login dan Data Pasien

Aplikasi Android Kotlin untuk tugas Praktikum Pemrograman Mobile Materi 7. Aplikasi ini melakukan login menggunakan REST API, menyimpan token autentikasi, lalu menampilkan daftar data pasien dari endpoint yang membutuhkan Bearer token.

## Identitas

| Keterangan | Isi |
| --- | --- |
| NIM | F1D02310148 |
| Mata Kuliah | Praktikum Pemrograman Mobile |
| Materi | Materi 7 - Konsumsi REST API |
| Repository | `zahratusyita/Mobile7` |

## Preview Aplikasi

| Halaman Login | Data Pasien |
| --- | --- |
| ![Halaman Login](screenshots/login.jpeg) | ![RecyclerView Data Pasien](screenshots/data-pasien.jpeg) |

## Fitur Utama

- Login ke API menggunakan Retrofit.
- Validasi input email dan password kosong.
- Menyimpan token login dari response API.
- Menggunakan token sebagai header `Authorization: Bearer {token}`.
- Menampilkan nama user setelah login berhasil.
- Mengambil data pasien dari API.
- Menampilkan data pasien menggunakan RecyclerView.
- Menampilkan loading state saat proses request berjalan.
- Menampilkan pesan error saat login atau request data gagal.
- Menyediakan tombol logout untuk menghapus sesi login.
- Tampilan dibuat dengan XML layout dan tema biru yang sederhana.

## Endpoint API

| Fitur | Method | Endpoint |
| --- | --- | --- |
| Login | `POST` | `https://api.pahrul.my.id/api/login` |
| Data Pasien | `GET` | `https://api.pahrul.my.id/api/pasien` |

Header untuk data pasien:

```http
Authorization: Bearer {token}
```

## Teknologi

- Kotlin
- XML Layout
- Retrofit
- Gson Converter
- OkHttp Logging Interceptor
- RecyclerView
- Material Components
- SharedPreferences
- Gradle Kotlin DSL

## Struktur Project

```text
app/src/main/java/
+-- adapter/
|   +-- PasienAdapter.kt
+-- com/example/pem5/
|   +-- LoginActivity.kt
|   +-- PasienActivity.kt
+-- model/
|   +-- LoginRequest.kt
|   +-- LoginResponse.kt
|   +-- PasienResponse.kt
+-- network/
    +-- ApiService.kt
    +-- RetrofitClient.kt
```

## Alur Aplikasi

1. User membuka halaman login.
2. User memasukkan email dan password.
3. Aplikasi mengirim request login ke endpoint `/api/login`.
4. Jika login berhasil, token dan nama user disimpan di SharedPreferences.
5. Aplikasi membuka halaman data pasien.
6. Aplikasi mengambil data pasien dengan header Bearer token.
7. Data pasien ditampilkan dalam RecyclerView.

## Cara Menjalankan

1. Clone atau download repository ini.
2. Buka project menggunakan Android Studio.
3. Tunggu proses Gradle Sync selesai.
4. Jalankan aplikasi ke emulator atau HP Android.

Build lewat terminal PowerShell:

```powershell
cd "E:\projeck git\pem5"
$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
.\gradlew.bat :app:assembleDebug
```

Install APK debug ke HP yang tersambung:

```powershell
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Catatan

Aplikasi membutuhkan akun login valid dari API agar token dapat diperoleh dan data pasien dapat ditampilkan.
