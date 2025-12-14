# 📱 KotakSaran - Android App

Aplikasi Android native untuk sistem **Kotak Saran Mahasiswa** Politeknik Statistika STIS. Dibangun dengan **Jetpack Compose** dan **Material 3 Design**.

---

## ✨ Fitur Aplikasi

### 🎓 Untuk Mahasiswa
- **Splash Screen** dengan animasi logo
- **Login & Register** dengan validasi real-time
- **Kirim Saran** - pilih kategori dan tujuan (BEM/DPM/BAAK/BAU/Prodi/Staff/Satpam)
- **Saran Saya** - lihat riwayat saran dengan status (MASUK/DIPROSES/SELESAI)
- **Hapus Saran** - hapus saran yang sudah dikirim
- **Profil** - lihat dan edit profil pengguna
- **Mode Anonim** - kirim saran tanpa menampilkan identitas

### 🛡️ Untuk Admin
- **Dashboard Admin** - lihat semua saran yang ditujukan ke role-nya
- **Ubah Status** - mengubah status saran (MASUK/DIPROSES/SELESAI)
- **Beri Tanggapan** - tanggapi saran dengan template otomatis
- **Refresh** - refresh daftar saran

---

## 🛠️ Tech Stack

| Komponen | Teknologi |
|----------|-----------|
| **UI Framework** | Jetpack Compose |
| **Design System** | Material 3 |
| **Networking** | Retrofit 2 + OkHttp |
| **State Management** | ViewModel + StateFlow |
| **Local Storage** | DataStore Preferences |
| **Navigation** | Navigation Compose |
| **Language** | Kotlin |
| **Min SDK** | 24 (Android 7.0) |
| **Target SDK** | 34 (Android 14) |

---

## 🔐 Akun Default

### 🛡️ Admin Accounts
| Username | Password | Role | Tujuan Saran |
|----------|----------|------|--------------|
| Admin_Super | admin123 | Super Admin | Semua saran |
| Admin_BEM | bem123 | BEM | Kemahasiswaan |
| Admin_DPM | dpm123 | DPM | Pengawasan |
| Admin_ProdiDIVKS | divks123 | Prodi DIV KS | Akademik KS |
| Admin_ProdiDIVST | divst123 | Prodi DIV ST | Akademik ST |
| Admin_ProdiDIII | diii123 | Prodi DIII | Akademik DIII |
| Admin_BAAK | baak123 | BAAK | Administrasi |
| Admin_BAU | bau123 | BAU | Umum |
| Admin_Staff | staff123 | Staff | Kepegawaian |
| Admin_Satpam | satpam123 | Satpam | Keamanan |

### 🎓 Student Account
| NIM (Username) | Password | Nama |
|----------------|----------|------|
| 222312968 | password123 | Amir Syaifudin |

---

## 🚀 Setup & Installation

### Prerequisites
- Android Studio Hedgehog (2023.1.1) atau lebih baru
- JDK 17+
- Android SDK 34
- Emulator atau device fisik (min Android 7.0)

### Langkah-langkah

1. **Clone repository**
   ```bash
   git clone https://git.stis.ac.id/222312968/kotaksaran_api
   cd kotaksaran_api/KotakSaran
   ```

2. **Buka di Android Studio**
   - File → Open → pilih folder `KotakSaran`
   - Tunggu Gradle sync selesai

3. **Pastikan Backend Running**
   ```bash
   cd ../kotaksaran_api
   ./mvnw spring-boot:run
   ```

4. **Run Aplikasi**
   - Pilih emulator atau device
   - Klik Run (▶️)

---

## 🔧 Konfigurasi API

Edit file `RetrofitClient.kt` untuk mengubah BASE_URL:

```kotlin
// Untuk Emulator Android Studio
private const val BASE_URL = "http://10.0.2.2:8083/"

// Untuk Device Fisik (ganti dengan IP komputer)
private const val BASE_URL = "http://192.168.x.x:8083/"
```

---

## 📁 Struktur Project

```
KotakSaran/
├── app/src/main/
│   ├── java/com/example/kotaksaran/
│   │   ├── data/
│   │   │   ├── api/          # Retrofit service & client
│   │   │   ├── local/        # TokenManager (DataStore)
│   │   │   └── models/       # Data classes
│   │   ├── ui/
│   │   │   ├── navigation/   # AppNavigation, Screen routes
│   │   │   ├── screens/      # Composable screens
│   │   │   ├── theme/        # Colors, Typography
│   │   │   └── viewmodel/    # ViewModels
│   │   └── MainActivity.kt
│   └── res/
│       ├── drawable/         # Icons & images
│       ├── mipmap/           # App launcher icons
│       └── values/           # Strings, colors, themes
└── build.gradle.kts
```

---

## 📱 Screenshots

| Splash | Login | Beranda |
|--------|-------|---------|
| Logo animasi | Form login | Kirim saran |

| Saran Saya | Admin Dashboard | Detail Saran |
|------------|-----------------|--------------|
| Riwayat saran | Daftar saran | Ubah status & tanggapan |

---

## 🐛 Troubleshooting

### Tidak bisa connect ke server
1. Pastikan backend sudah running di port 8083
2. Cek BASE_URL di `RetrofitClient.kt`
3. Untuk emulator: gunakan `10.0.2.2`
4. Untuk device: gunakan IP WiFi komputer

### Login tidak berhasil
1. Pastikan backend sudah di-reset agar seeder jalan
2. Gunakan credentials dari tabel di atas
3. Cek log di Android Studio

### App crash saat start
1. Clean project: Build → Clean Project
2. Rebuild: Build → Rebuild Project
3. Invalidate caches: File → Invalidate Caches

---

## 📄 License

Proyek ini dikembangkan untuk **tujuan akademik** sebagai bagian dari mata kuliah **Pemrograman Platform Khusus (PPK)** di **Politeknik Statistika STIS**.

---

**Developed by Amir Syaifudin**  
Politeknik Statistika STIS - 2025
