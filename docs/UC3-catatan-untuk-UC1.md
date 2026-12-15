# Catatan UC3 untuk anggota UC1 (opsional)

File ini hanya catatan. Kode UC1 (`fitur_buka_riwayat/`) **tidak diubah** oleh UC3.

## Yang berubah di UC3

- Selama sesi membaca, halaman disimpan otomatis lewat endpoint baru
  `PATCH /api/books/:id/progress`. Endpoint ini **hanya** mengubah `books.current_page`
  dan **tidak** menambah baris ke `reading_logs`.
- Saat sesi berakhir (tombol *Jeda membaca*, atau tombol kembali jika halaman berubah),
  UC3 mencatat **satu** baris `reading_logs` untuk seluruh sesi
  (`page_reached` = halaman akhir, `pages_read` = halaman akhir − halaman awal sesi).
  Jadi Riwayat (UC1) dan total halaman bulanan (UC2) tidak terhitung ganda.
- Route lama (`PUT /api/books/:id`, dll.) tidak diubah.

## Saran (boleh dipakai, boleh tidak) untuk layar Penanda Terakhir

Desain di Figma, Section **"UC3 – Progres Halaman (Claude)"**:

| Kondisi | Judul besar | Label kartu | Tombol |
|---|---|---|---|
| Belum ada penanda (`current_page = 0`) | "Halaman pertama, awal cerita baru." | BELUM ADA PENANDA, angka 1, 0% | Mulai membaca |
| Buku selesai (halaman = total) | "Halaman terakhir, ceritamu tuntas." | HALAMAN TERAKHIR, 100% | Baca ulang dari awal |

Catatan kecil: `PenandaTerakhirScreen` memakai `latestLog.pageReached` lebih dulu daripada
`book.currentPage`. Keduanya akan sama setelah sesi ditutup. Pengecualiannya kalau sesi
ditutup saat offline: `current_page` bisa lebih baru sampai sesi berikutnya ditutup.
Kalau ingin selalu menampilkan angka terbaru, bisa pakai `book.currentPage` sebagai sumber utama.
