require('dotenv').config();
const express = require('express');
const cors = require('cors');
const mysql = require('mysql2/promise');

const app = express();
app.use(cors());
app.use(express.json());

// Log setiap request yang masuk, berguna untuk melihat apa yang dikirim Retrofit 
app.use((req, res, next) => {
  console.log(`${new Date().toISOString()} ${req.method} ${req.originalUrl}`, req.body ?? '');
  next();
});

const pool = mysql.createPool({
  host: process.env.DB_HOST || '127.0.0.1',
  port: Number(process.env.DB_PORT) || 3308,
  user: process.env.DB_USER || 'root',
  password: process.env.DB_PASSWORD,
  database: process.env.DB_NAME,
  waitForConnections: true,
  connectionLimit: 10,
  allowPublicKeyRetrieval: true,
});

// MySQL menyimpan BOOLEAN sebagai TINYINT(1), jadi nilainya 0/1.
// Gson di Android membutuhkan true/false, maka kita konversi di sini.
const toBook = (row) => ({
  id: row.id,
  title: row.title,
  author: row.author,
  totalPages: row.total_pages,
  currentPage: row.current_page,
  isFavorite: Boolean(row.is_favorite),
  updatedAt: row.updated_at,
});

const toReadingLog = (row) => ({
  id: row.id,
  bookId: row.book_id,
  title: row.title,
  author: row.author,
  totalPages: row.total_pages,
  pageReached: row.page_reached,
  pagesRead: row.pages_read,
  isCompleted: Boolean(row.is_completed),
  recordedAt: row.recorded_at,
});

// GET /api/books
app.get('/api/books', async (req, res) => {
  const label = `GET /api/books ${Date.now()}-${Math.random().toString(36).slice(2, 6)}`;
  try {
    console.time(label);
    const [rows] = await pool.query(
      `SELECT id, title, author, total_pages, current_page, is_favorite, updated_at
       FROM books
       ORDER BY updated_at DESC, id DESC`
    );
    console.timeEnd(label);
    res.json(rows.map(toBook));
  } catch (err) {
    console.timeEnd(label);
    console.error(err);
    res.status(500).json({ message: 'Database error' });
  }
});

// POST /api/books
app.post('/api/books', async (req, res) => {
  const {
    title,
    author,
    totalPages,
    currentPage,
    isFavorite,
  } = req.body;

  const fixedTitle = typeof title === 'string' ? title.trim() : '';
  const fixedAuthor = typeof author === 'string' ? author.trim() : '';
  const fixedTotalPages = Number(totalPages);
  const fixedCurrentPage = Number(currentPage);
  const fixedFavorite = Boolean(isFavorite);

  if (!fixedTitle || !fixedAuthor) {
    return res.status(400).json({ message: 'title and author are required' });
  }
  if (!Number.isInteger(fixedTotalPages) || fixedTotalPages <= 0) {
    return res.status(400).json({ message: 'totalPages must be a positive integer' });
  }
  if (
    !Number.isInteger(fixedCurrentPage) ||
    fixedCurrentPage < 0 ||
    fixedCurrentPage > fixedTotalPages
  ) {
    return res.status(400).json({
      message: 'currentPage must be an integer between 0 and totalPages',
    });
  }

  try {
    const [result] = await pool.query(
      `INSERT INTO books (title, author, total_pages, current_page, is_favorite)
       VALUES (?, ?, ?, ?, ?)`,
      [
        fixedTitle,
        fixedAuthor,
        fixedTotalPages,
        fixedCurrentPage,
        fixedFavorite,
      ]
    );

    if (fixedCurrentPage > 0) {
      await pool.query(
        `INSERT INTO reading_logs (book_id, page_reached, pages_read, is_completed)
         VALUES (?, ?, ?, ?)`,
        [result.insertId, fixedCurrentPage, fixedCurrentPage, fixedCurrentPage >= fixedTotalPages]
      );
    }

    const [rows] = await pool.query(
      `SELECT id, title, author, total_pages, current_page, is_favorite, updated_at
       FROM books WHERE id = ?`,
      [result.insertId]
    );

    res.status(201).json(toBook(rows[0]));
  } catch (err) {
    console.error(err);
    res.status(500).json({ message: 'Database error' });
  }
});

// PUT /api/books/:id
app.put('/api/books/:id', async (req, res) => {
  const id = Number(req.params.id);
  
  const {
    title,
    author,
    totalPages,
    currentPage,
    isFavorite,
  } = req.body;

  const fixedTitle = typeof title === 'string' ? title.trim() : '';
  const fixedAuthor = typeof author === 'string' ? author.trim() : '';
  const fixedTotalPages = Number(totalPages);
  const fixedCurrentPage = Number(currentPage);
  const fixedFavorite = Boolean(isFavorite);

  if (!fixedTitle || !fixedAuthor) {
    return res.status(400).json({ message: 'title and author are required' });
  }
  if (!Number.isInteger(fixedTotalPages) || fixedTotalPages <= 0) {
    return res.status(400).json({ message: 'totalPages must be a positive integer' });
  }
  if (
    !Number.isInteger(fixedCurrentPage) ||
    fixedCurrentPage < 0 ||
    fixedCurrentPage > fixedTotalPages
  ) {
    return res.status(400).json({
      message: 'currentPage must be an integer between 0 and totalPages',
    });
  }

  // pakai transaction karena kedua tabel harus sinkron
  const conn = await pool.getConnection();
  try {
    await conn.beginTransaction();

    const [found] = await conn.query(
      'SELECT id, current_page FROM books WHERE id = ?',
      [id]
    );
    if (found.length === 0) {
      await conn.rollback();
      return res.status(404).json({ message: 'book not found' });
    }

    const previousPage = Number(found[0].current_page);

    await conn.query(
      `UPDATE books
       SET title = ?, author = ?, total_pages = ?, current_page = ?, is_favorite = ?
       WHERE id = ?`,
      [
        fixedTitle,
        fixedAuthor,
        fixedTotalPages,
        fixedCurrentPage,
        fixedFavorite,
        id,
      ]
    );

    // Catat riwayat membaca ketika posisi halaman berubah
    if (fixedCurrentPage !== previousPage) {
      const pagesRead = Math.max(0, fixedCurrentPage - previousPage);
      const isCompleted = fixedCurrentPage >= fixedTotalPages;

      await conn.query(
        `INSERT INTO reading_logs (book_id, page_reached, pages_read, is_completed)
         VALUES (?, ?, ?, ?)`,
        [id, fixedCurrentPage, pagesRead, isCompleted]
      );
    }

    await conn.commit();
    res.sendStatus(204);
  } catch (err) {
    await conn.rollback();
    console.error(err);
    res.status(500).json({ message: 'Database error' });
  } finally {
    conn.release();
  }
});

// DELETE /api/books/:id
app.delete('/api/books/:id', async (req, res) => {
  const id = Number(req.params.id);
  if (!Number.isInteger(id) || id <= 0) {
    return res.status(400).json({ message: 'invalid id' });
  }

  try {
    const [result] = await pool.query('DELETE FROM books WHERE id = ?', [id]);
    if (result.affectedRows === 0) return res.status(404).json({ message: 'book not found' });
    res.sendStatus(204);
  } catch (err) {
    console.error(err);
    res.status(500).json({ message: 'Database error' });
  }
});

// GET /api/reading-logs
app.get('/api/reading-logs', async (req, res) => {
  const rawPeriod = req.query.period ? String(req.query.period).trim() : 'month';
  let whereClause = '';
  let queryParams = [];

  if (rawPeriod === 'all') {
    whereClause = '';
  } else if (['last30days', '30days', 'last30', '1month'].includes(rawPeriod)) {
    whereClause = 'WHERE rl.recorded_at >= DATE_SUB(NOW(), INTERVAL 30 DAY)';
  } else if (/^\d{4}-\d{2}$/.test(rawPeriod)) {
    const [year, month] = rawPeriod.split('-').map(Number);
    whereClause = 'WHERE YEAR(rl.recorded_at) = ? AND MONTH(rl.recorded_at) = ?';
    queryParams = [year, month];
  } else {
    // Default 'month' -> calendar month
    whereClause = 'WHERE YEAR(rl.recorded_at) = YEAR(CURDATE()) AND MONTH(rl.recorded_at) = MONTH(CURDATE())';
  }

  try {
    const [logs] = await pool.query(
      `SELECT
         rl.id,
         rl.book_id,
         b.title,
         b.author,
         b.total_pages,
         rl.page_reached,
         rl.pages_read,
         rl.is_completed,
         rl.recorded_at
       FROM reading_logs rl
       INNER JOIN books b ON b.id = rl.book_id
       ${whereClause}
       ORDER BY rl.recorded_at DESC, rl.id DESC`,
      queryParams
    );

    const [summaryRows] = await pool.query(
      `SELECT
         COUNT(DISTINCT rl.book_id) AS booksCount,
         COALESCE(SUM(rl.pages_read), 0) AS totalPagesRead
       FROM reading_logs rl
       ${whereClause}`,
      queryParams
    );

    res.json({
      period: rawPeriod,
      summary: {
        booksCount: Number(summaryRows[0]?.booksCount ?? 0),
        totalPagesRead: Number(summaryRows[0]?.totalPagesRead ?? 0),
      },
      logs: logs.map(toReadingLog),
    });
  } catch (err) {
    console.error(err);
    res.status(500).json({ message: 'Database error' });
  }
});

// POST /api/reading-logs
app.post('/api/reading-logs', async (req, res) => {
  const { bookId, pageReached, pagesRead, isCompleted } = req.body;

  const fixedBookId = Number(bookId);
  const fixedPageReached = Number(pageReached);
  const fixedPagesRead = Number(pagesRead);
  const fixedCompleted = Boolean(isCompleted);

  if (!Number.isInteger(fixedBookId) || fixedBookId <= 0) {
    return res.status(400).json({ message: 'invalid bookId' });
  }

  try {
    const [result] = await pool.query(
      `INSERT INTO reading_logs (book_id, page_reached, pages_read, is_completed)
       VALUES (?, ?, ?, ?)`,
      [fixedBookId, fixedPageReached, fixedPagesRead, fixedCompleted]
    );

    const [rows] = await pool.query(
      `SELECT
         rl.id,
         rl.book_id,
         b.title,
         b.author,
         b.total_pages,
         rl.page_reached,
         rl.pages_read,
         rl.is_completed,
         rl.recorded_at
       FROM reading_logs rl
       INNER JOIN books b ON b.id = rl.book_id
       WHERE rl.id = ?`,
      [result.insertId]
    );

    res.status(201).json(toReadingLog(rows[0]));
  } catch (err) {
    console.error(err);
    res.status(500).json({ message: 'Database error' });
  }
});

// [UC3] PATCH /api/books/:id/progress
// Menyimpan halaman terakhir secara otomatis selama sesi membaca.
// Sengaja TIDAK menulis ke reading_logs: log sesi dicatat satu kali saat sesi
// berakhir (POST /api/reading-logs), supaya riwayat (UC1) dan total halaman
// bulanan (UC2) tidak terhitung ganda.
app.patch('/api/books/:id/progress', async (req, res) => {
  const id = Number(req.params.id);
  const currentPage = Number(req.body?.currentPage);

  if (!Number.isInteger(id) || id <= 0) {
    return res.status(400).json({ message: 'invalid book id' });
  }
  if (!Number.isInteger(currentPage) || currentPage < 0) {
    return res.status(400).json({ message: 'currentPage must be a non-negative integer' });
  }

  try {
    const [found] = await pool.query(
      'SELECT id, total_pages FROM books WHERE id = ?',
      [id]
    );
    if (found.length === 0) {
      return res.status(404).json({ message: 'book not found' });
    }
    if (currentPage > Number(found[0].total_pages)) {
      return res.status(400).json({
        message: 'currentPage must be an integer between 0 and totalPages',
      });
    }

    await pool.query('UPDATE books SET current_page = ? WHERE id = ?', [currentPage, id]);

    const [rows] = await pool.query(
      `SELECT id, title, author, total_pages, current_page, is_favorite, updated_at
       FROM books WHERE id = ?`,
      [id]
    );
    res.json(toBook(rows[0]));
  } catch (err) {
    console.error(err);
    res.status(500).json({ message: 'Database error' });
  }
});

const PORT = process.env.PORT || 3000;
app.listen(PORT, '0.0.0.0', () => console.log(`Reading Tracker API running on http://0.0.0.0:${PORT}/api/`)); 