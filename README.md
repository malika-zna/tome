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
        ├── model/                     # shared data class
        ├── navigation/                # navigasi aplikasi
        ├── network/                   # shared koneksi Retrofit ke Server
        │   └── RetrofitClient.kt
        ├── shared_ui/                 # shared UI component
        ├── fitur_buka_riwayat/        # [1] Use Case Buka buku & riwayat
        │   ├── model/                 # data class khusus kalau ada
        │   ├── remote/                # interface API
        │   └── ui/                    # viewmodel dan view
        ├── fitur_favorit_bulanan/     # [2] Use Case Favorit & dibaca 1 bulan terakhir
        │   ├── model/
        │   ├── remote/
        │   └── ui/
        ├── fitur_progres_halaman/     # [3] Use Case Catat & lanjut halaman terakhir
        │   ├── model/
        │   ├── remote/
        │   └── ui/
        ├── fitur_tambah/              # Tambah buku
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

- Sesuaikan BASE_URL pada Retrofit client:

    - Emulator Android: `http://10.0.2.2:3000/api/`

    - HP fisik: `http://<IP-LAN-KOMPUTER>:3000/api/`

- Jika memakai HP fisik, tambahkan IP LAN komputer di `network_security_config.xml` (jangan menghapus IP lain yang sudah ada di sana)

- Jalankan aplikasi di emulator atau perangkat fisik.

## Aturan Kerja Tim

- Jika menambah variabel lingkungan baru di `server.js`, perbarui juga `server/.env.example` agar anggota tim tahu variabel yang diperlukan.

- Kerjakan fitur di folder use case yang sudah disediakan.

- Buat branch **terpisah** saat mengerjakan fitur atau perbaikan supaya history Git rapi. Setelah yakin tidak ada error, merge branch ke main.

- Jika komponen sudah ada di shared folder (`model/`, `navigation/`, `network/`, dan `shared_ui/`), tidak perlu membuat komponen baru.