# TOME | Reading Tracker App

Aplikasi **Reading Tracker** untuk melacak koleksi buku, progres halaman terakhir, status favorit, serta riwayat sesi membaca (tanpa menampilkan isi/teks buku di dalam aplikasi). Proyek ini menggunakan arsitektur **Android (Jetpack Compose + Retrofit)** yang terhubung ke **REST API (Node.js + Express)** dan **Database MySQL**.


## Struktur Repositori

```text
tome/
├── .gitignore
├── README.md
├── database/
│   └── schema.sql
├── server/
│   ├── .env.example
│   ├── .env            # Tidak di-commit ke Git
│   ├── package.json
│   └── server.js
└── android/            # Project Android Studio
    └── app/src/main/java/id.ac.ub.tome/
        ├── network/             # shared koneksi Retrofit ke Server
        │   └── RetrofitClient.kt
        ├── navigation/          # shared component (bottom nav bar)
        ├── buka_riwayat/        # [1] Use Case Buka buku & riwayat
        │   ├── model/
        │   ├── remote/
        │   └── ui/
        ├── favorit_bulanan/     # [2] Use Case Favorit & dibaca 1 bulan terakhir
        │   ├── model/
        │   ├── remote/
        │   └── ui/
        ├── progres_halaman/     # [3] Use Case Catat & lanjut halaman terakhir
        │   ├── model/
        │   ├── remote/
        │   └── ui/
        ├── tambah/              # Tambah buku
        │   ├── model/
        │   ├── remote/
        │   └── ui/
        ├── ui.theme/
        └── MainActivity.kt
```

## Prasyarat
- MySQL Server (8.x / MariaDB)
- Node.js (18 LTS atau lebih baru)
- Android Studio (versi stabil terbaru, Minimum SDK API 24)
- Emulator Android atau HP fisik (di jaringan Wi-Fi yang sama dengan server)

## 1. Setup Database MySQL

1. Pastikan layanan MySQL sudah berjalan.

2. Jalankan skrip database dari folder `database/`

    ```Bash
    # di cmd
    mysql -u root -p < database/schema.sql
    # atau jika di powerShell
    Get-Content database/schema.sql | mysql -u root -p
    ```
    
    Atau buka MySQL client dan jalankan isi file `database/schema.sql`.

## 2. Setup & Jalankan Backend pada `server/`

1. Masuk ke folder `server/` dan pasang dependensi

    ```Bash
    cd server
    npm install
    ```

2. Salin `.env.example` menjadi `.env`

    ```Bash
    cp .env.example .env
    ```

3. Sesuaikan kredensial MySQL lokal. Contoh isi `server/.env`

    ```
    PORT=3000
    DB_HOST=localhost
    DB_USER=root
    DB_PASSWORD=abc
    DB_NAME=reading_tracker_db
    ```

4. Jalankan server API

    ```Bash
    node server.js
    ```
    
Server berjalan di http://localhost:3000/api/ (dan http://0.0.0.0:3000/api/ agar bisa diakses dari perangkat lain di jaringan lokal).

## 3. Setup & Jalankan Aplikasi Android (`android/`)

- Buka Android Studio, pilih Open, lalu arahkan ke folder `android/` (bukan folder root `tome/`).

- Tunggu Gradle Sync selesai.

<!-- - Pastikan izin internet dan konfigurasi cleartext (untuk pengembangan lokal) sudah diatur:

<uses-permission android:name="android.permission.INTERNET" /> di AndroidManifest.xml.

network_security_config.xml mengizinkan 10.0.2.2 (untuk emulator) atau alamat IP LAN komputer (untuk HP fisik).

Sesuaikan BASE_URL pada Retrofit client:

Emulator Android: http://10.0.2.2:3000/api/

HP fisik (1 Wi-Fi): http://<IP-LAN-KOMPUTER>:3000/api/

Jalankan aplikasi di emulator atau perangkat fisik.

Aturan Kerja Tim & Keamanan Git
Jangan commit file sensitif atau hasil build: pastikan server/.env, server/node_modules/, android/local.properties, android/.gradle/, dan folder build/ diabaikan oleh .gitignore.

Gunakan .env.example: jika menambah variabel lingkungan baru di server.js, perbarui juga server/.env.example agar anggota tim tahu variabel yang diperlukan.

Gunakan branch per fitur: buat branch terpisah saat mengerjakan fitur atau perbaikan agar riwayat Git tetap rapi. -->


