package com.example.projectuts

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditDeleteBookActivity : AppCompatActivity() {
    private lateinit var etNoBuku: EditText
    private lateinit var etJudul: EditText
    private lateinit var etPengarang: EditText
    private lateinit var etTahun: EditText
    private lateinit var etPenerbit: EditText
    private lateinit var btnLoad: Button
    private lateinit var btnEdit: Button
    private lateinit var btnHapus: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_delete_book)

        // Sembunyikan ActionBar untuk menghilangkan tulisan "ProjectUTS"
        supportActionBar?.hide()

        initViews()
        setupButtons()
    }

    private fun initViews() {
        etNoBuku = findViewById(R.id.etNoBuku)
        etJudul = findViewById(R.id.etJudul)
        etPengarang = findViewById(R.id.etPengarang)
        etTahun = findViewById(R.id.etTahun)
        etPenerbit = findViewById(R.id.etPenerbit)
        btnLoad = findViewById(R.id.btnLoad)
        btnEdit = findViewById(R.id.btnEdit)
        btnHapus = findViewById(R.id.btnHapus)
    }

    private fun setupButtons() {
        btnLoad.setOnClickListener { loadBook() }
        btnEdit.setOnClickListener { editBook() }
        btnHapus.setOnClickListener { deleteBook() }
    }

    private fun loadBook() {
        val noBuku = etNoBuku.text.toString().trim()
        if (noBuku.isEmpty()) {
            Toast.makeText(this, "Masukkan No. Buku", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val book = withContext(Dispatchers.IO) {
                    RetrofitClient.api.getBook(noBuku)
                }
                etJudul.setText(book.judul)
                etPengarang.setText(book.pengarang)
                etTahun.setText(book.tahun)
                etPenerbit.setText(book.penerbit)
                Toast.makeText(this@EditDeleteBookActivity, "Data buku dimuat", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@EditDeleteBookActivity, "Buku tidak ditemukan", Toast.LENGTH_SHORT).show()
                clearForm()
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
            Toast.makeText(this, "Masukkan No. Buku", Toast.LENGTH_SHORT).show()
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
                Toast.makeText(this@EditDeleteBookActivity, "Buku berhasil diupdate", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@EditDeleteBookActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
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
                        Toast.makeText(this@EditDeleteBookActivity, "Buku berhasil dihapus", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(this@EditDeleteBookActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Tidak", null)
            .show()
    }

    private fun clearForm() {
        etJudul.text.clear()
        etPengarang.text.clear()
        etTahun.text.clear()
        etPenerbit.text.clear()
    }
}

