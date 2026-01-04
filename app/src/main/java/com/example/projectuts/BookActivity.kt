package com.example.projectuts

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BookActivity : AppCompatActivity() {
    private lateinit var etNoBuku: EditText
    private lateinit var etJudul: EditText
    private lateinit var etPengarang: EditText
    private lateinit var etTahun: EditText
    private lateinit var etPenerbit: EditText
    private lateinit var btnSimpan: Button
    private lateinit var btnEdit: Button
    private lateinit var btnHapus: Button
    private lateinit var llBooksContainer: LinearLayout
    private lateinit var tvEmpty: TextView

    private var selectedBookId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book)

        // Sembunyikan ActionBar untuk menghilangkan tulisan "ProjectUTS"
        supportActionBar?.hide()

        initViews()
        setupButtons()
        loadBooks()
    }

    private fun initViews() {
        etNoBuku = findViewById(R.id.etNoBuku)
        etJudul = findViewById(R.id.etJudul)
        etPengarang = findViewById(R.id.etPengarang)
        etTahun = findViewById(R.id.etTahun)
        etPenerbit = findViewById(R.id.etPenerbit)
        btnSimpan = findViewById(R.id.btnSimpan)
        btnEdit = findViewById(R.id.btnEdit)
        btnHapus = findViewById(R.id.btnHapus)
        llBooksContainer = findViewById(R.id.llBooksContainer)
        tvEmpty = findViewById(R.id.tvEmpty)
    }

    private fun setupButtons() {
        btnSimpan.setOnClickListener { saveBook() }
        btnEdit.setOnClickListener { editBook() }
        btnHapus.setOnClickListener { deleteBook() }
    }

    private fun saveBook() {
        val noBuku = etNoBuku.text.toString().trim()
        val judul = etJudul.text.toString().trim()
        val pengarang = etPengarang.text.toString().trim()
        val tahun = etTahun.text.toString().trim()
        val penerbit = etPenerbit.text.toString().trim()

        if (noBuku.isEmpty() || judul.isEmpty() || pengarang.isEmpty() || tahun.isEmpty() || penerbit.isEmpty()) {
            Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                if (selectedBookId != null && selectedBookId == noBuku) {
                    // Update existing book
                    withContext(Dispatchers.IO) {
                        RetrofitClient.api.updateBook(
                            noBuku,
                            CreateBookRequest(noBuku, judul, pengarang, tahun, penerbit)
                        )
                    }
                    Toast.makeText(this@BookActivity, "Buku berhasil diupdate", Toast.LENGTH_SHORT).show()
                } else {
                    // Create new book
                    withContext(Dispatchers.IO) {
                        RetrofitClient.api.createBook(
                            CreateBookRequest(noBuku, judul, pengarang, tahun, penerbit)
                        )
                    }
                    Toast.makeText(this@BookActivity, "Buku berhasil disimpan", Toast.LENGTH_SHORT).show()
                }
                clearForm()
                loadBooks()
            } catch (e: Exception) {
                Toast.makeText(this@BookActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun editBook() {
        val noBuku = etNoBuku.text.toString().trim()
        val judul = etJudul.text.toString().trim()
        val pengarang = etPengarang.text.toString().trim()
        val tahun = etTahun.text.toString().trim()
        val penerbit = etPenerbit.text.toString().trim()

        if (noBuku.isEmpty()) {
            Toast.makeText(this, "Masukkan No. Buku yang akan diubah", Toast.LENGTH_SHORT).show()
            return
        }

        if (judul.isEmpty() || pengarang.isEmpty() || tahun.isEmpty() || penerbit.isEmpty()) {
            Toast.makeText(this, "Semua field wajib diisi untuk edit", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    RetrofitClient.api.updateBook(
                        noBuku,
                        CreateBookRequest(noBuku, judul, pengarang, tahun, penerbit)
                    )
                }
                clearForm()
                loadBooks()
                Toast.makeText(this@BookActivity, "Buku berhasil diupdate", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@BookActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun deleteBook() {
        val noBuku = etNoBuku.text.toString().trim()
        if (noBuku.isEmpty()) {
            Toast.makeText(this, "Masukkan No. Buku yang akan dihapus", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Hapus Buku")
            .setMessage("Apakah Anda yakin ingin menghapus buku dengan No. $noBuku?")
            .setPositiveButton("Ya") { _, _ ->
                lifecycleScope.launch {
                    try {
                        withContext(Dispatchers.IO) {
                            RetrofitClient.api.deleteBook(noBuku)
                        }
                        clearForm()
                        loadBooks()
                        Toast.makeText(this@BookActivity, "Buku berhasil dihapus", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(this@BookActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Tidak", null)
            .show()
    }

    private fun loadBooks() {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.api.getBooks()
                }
                displayBooks(response.data)
            } catch (e: Exception) {
                tvEmpty.visibility = TextView.VISIBLE
                tvEmpty.text = "Error: ${e.message}"
                llBooksContainer.removeAllViews()
            }
        }
    }

    private fun displayBooks(books: List<Book>) {
        llBooksContainer.removeAllViews()

        if (books.isEmpty()) {
            tvEmpty.visibility = TextView.VISIBLE
            return
        }

        tvEmpty.visibility = TextView.GONE

        // Header
        val headerRow = createTableRow(
            listOf("No Buku", "Judul Buku", "Pengarang", "Tahun", "Penerbit"),
            isHeader = true
        )
        llBooksContainer.addView(headerRow)

        // Data rows
        books.forEachIndexed { index, book ->
            val row = createTableRow(
                listOf(book.id, book.judul, book.pengarang, book.tahun, book.penerbit),
                isHeader = false
            )
            row.setOnClickListener {
                etNoBuku.setText(book.id)
                etJudul.setText(book.judul)
                etPengarang.setText(book.pengarang)
                etTahun.setText(book.tahun)
                etPenerbit.setText(book.penerbit)
                selectedBookId = book.id
            }
            llBooksContainer.addView(row)
        }
    }

    private fun createTableRow(items: List<String>, isHeader: Boolean): LinearLayout {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        items.forEach { text ->
            val tv = TextView(this)
            tv.text = text
            tv.setPadding(8, 12, 8, 12)
            tv.layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
            if (isHeader) {
                tv.setTypeface(null, android.graphics.Typeface.BOLD)
                tv.setBackgroundColor(0xFFE0E0E0.toInt())
            } else {
                tv.setBackgroundColor(0xFFFFFFFF.toInt())
            }
            tv.textSize = 12f
            row.addView(tv)
        }

        return row
    }

    private fun clearForm() {
        etNoBuku.text.clear()
        etJudul.text.clear()
        etPengarang.text.clear()
        etTahun.text.clear()
        etPenerbit.text.clear()
        selectedBookId = null
    }
}
