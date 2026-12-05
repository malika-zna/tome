CREATE DATABASE reading_tracker_db;
USE reading_tracker_db;

CREATE TABLE books (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    total_pages INT NOT NULL,
    current_page INT NOT NULL DEFAULT 0,
    is_favorite BOOLEAN NOT NULL DEFAULT FALSE,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE reading_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    book_id INT NOT NULL,
    page_reached INT NOT NULL,          -- posisi halaman saat disimpan (misal: 128)
    pages_read INT NOT NULL DEFAULT 0,  -- selisih halaman yang dibaca pada sesi ini (misal: +20 hal)
    is_completed BOOLEAN NOT NULL DEFAULT FALSE,
    recorded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reading_logs_book
        FOREIGN KEY (book_id) REFERENCES books(id)
        ON DELETE CASCADE
);