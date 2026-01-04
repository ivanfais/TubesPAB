import express from 'express';
import cors from 'cors';
import morgan from 'morgan';
import path from 'path';
import { fileURLToPath } from 'url';

const app = express();
const PORT = process.env.PORT || 3000;
const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

app.use(cors());
app.use(express.json());
app.use(morgan('dev'));
app.use(express.static(path.join(__dirname, 'public')));

// In-memory book storage (reset on server restart)
const books = [];

app.get('/api/hello', (req, res) => {
  res.json({ message: 'Hello from backend via ngrok!', time: new Date().toISOString() });
});

// Serve the frontend at root
app.get('/', (req, res) => {
  res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

// Books API
// GET list of books
app.get('/api/books', (req, res) => {
  res.json({ data: books });
});

// GET single book by id
app.get('/api/books/:id', (req, res) => {
  const book = books.find((b) => b.id === req.params.id);
  if (!book) {
    return res.status(404).json({ error: 'Book not found' });
  }
  res.json(book);
});

// POST create a book: { id, judul, pengarang, tahun, penerbit }
app.post('/api/books', (req, res) => {
  const { id, judul, pengarang, tahun, penerbit } = req.body || {};
  if (!id || !judul || !pengarang || !tahun || !penerbit) {
    return res.status(400).json({ error: 'id, judul, pengarang, tahun, and penerbit are required' });
  }
  const exists = books.find((b) => b.id === id);
  if (exists) {
    return res.status(409).json({ error: 'Book with this id already exists' });
  }
  const book = { 
    id: String(id), 
    judul: String(judul), 
    pengarang: String(pengarang),
    tahun: String(tahun),
    penerbit: String(penerbit)
  };
  books.push(book);
  res.status(201).json(book);
});

// PUT update a book
app.put('/api/books/:id', (req, res) => {
  const { judul, pengarang, tahun, penerbit } = req.body || {};
  const bookIndex = books.findIndex((b) => b.id === req.params.id);
  if (bookIndex === -1) {
    return res.status(404).json({ error: 'Book not found' });
  }
  if (!judul || !pengarang || !tahun || !penerbit) {
    return res.status(400).json({ error: 'judul, pengarang, tahun, and penerbit are required' });
  }
  books[bookIndex] = {
    ...books[bookIndex],
    judul: String(judul),
    pengarang: String(pengarang),
    tahun: String(tahun),
    penerbit: String(penerbit)
  };
  res.json(books[bookIndex]);
});

// DELETE a book
app.delete('/api/books/:id', (req, res) => {
  const bookIndex = books.findIndex((b) => b.id === req.params.id);
  if (bookIndex === -1) {
    return res.status(404).json({ error: 'Book not found' });
  }
  books.splice(bookIndex, 1);
  res.status(204).send();
});

// DELETE all books (clear table)
app.delete('/api/books', (req, res) => {
  books.length = 0;
  res.status(204).send();
});

app.listen(PORT, () => {
  console.log(`Backend running on http://localhost:${PORT}`);
});


