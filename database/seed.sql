USE reading_tracker_db;

-- Bersihkan data lama jika ada
DELETE FROM reading_logs;
DELETE FROM books;
ALTER TABLE books AUTO_INCREMENT = 1;
ALTER TABLE reading_logs AUTO_INCREMENT = 1;

-- Insert data awal buku
INSERT INTO books (title, author, total_pages, current_page, is_favorite) VALUES
('Seni Melambat', 'Ayu Lestari', 320, 128, TRUE),
('Pulang ke Diri', 'Rana Putri', 240, 60, TRUE),
('Jejak Langkah', 'Pramoedya A. Toer', 450, 180, FALSE),
('Filosofi Teras', 'Henry Manampiring', 346, 120, FALSE),
('Atomic Habits', 'James Clear', 320, 320, TRUE),
('Sebuah Seni untuk Bersikap Bodo Amat', 'Mark Manson', 256, 98, FALSE),
('Bumi', 'Tere Liye', 440, 440, FALSE),
('Laskar Pelangi', 'Andrea Hirata', 529, 300, TRUE);

-- Insert data riwayat membaca awal
INSERT INTO reading_logs (book_id, page_reached, pages_read, is_completed) VALUES
(1, 128, 128, FALSE),
(2, 60, 60, FALSE),
(3, 180, 180, FALSE),
(4, 120, 120, FALSE),
(5, 320, 320, TRUE),
(6, 98, 98, FALSE),
(7, 440, 440, TRUE),
(8, 300, 300, FALSE);
