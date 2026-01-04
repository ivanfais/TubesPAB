package com.example.projectuts

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditBookActivity : AppCompatActivity() {
    private lateinit var etNoBuku: EditText
    private lateinit var etJudul: EditText
    private lateinit var etPengarang: EditText
    private lateinit var etTahun: EditText
    private lateinit var etPenerbit: EditText
    private lateinit var btnLoad: TextView
    private lateinit var btnSimpan: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_book)

        // Sembunyikan ActionBar untuk menghilangkan tulisan "ProjectUTS"
        supportActionBar?.hide()

        initViews()
        setupButtons()
        setupBottomNavigation()
    }

    private fun initViews() {
        etNoBuku = findViewById(R.id.etNoBuku)
        etJudul = findViewById(R.id.etJudul)
        etPengarang = findViewById(R.id.etPengarang)
        etTahun = findViewById(R.id.etTahun)
        etPenerbit = findViewById(R.id.etPenerbit)
        btnLoad = findViewById(R.id.btnLoad)
        btnSimpan = findViewById(R.id.btnSimpan)
    }

    private fun setupButtons() {
        btnLoad.setOnClickListener { loadBook() }
        btnSimpan.setOnClickListener { editBook() }
    }

    private fun setupBottomNavigation() {
        val navDashboard = findViewById<LinearLayout>(R.id.btnNavDashboard)
        val navTambah = findViewById<LinearLayout>(R.id.btnNavTambah)
        val navEdit = findViewById<LinearLayout>(R.id.btnNavEdit)
        val navHapus = findViewById<LinearLayout>(R.id.btnNavHapus)

        // Highlight active page
        highlightActiveNav(navEdit)

        navDashboard.setOnClickListener {
            animateClick(navDashboard) {
                startActivity(Intent(this, DashboardActivity::class.java))
                finish()
            }
        }
        navTambah.setOnClickListener {
            animateClick(navTambah) {
                startActivity(Intent(this, AddBookActivity::class.java))
                finish()
            }
        }
        navEdit.setOnClickListener {
            animateClick(navEdit) {
                // Already on Edit
            }
        }
        navHapus.setOnClickListener {
            animateClick(navHapus) {
                startActivity(Intent(this, DeleteBookActivity::class.java))
                finish()
            }
        }
    }

    private fun animateClick(view: View, action: () -> Unit) {
        val scaleDownX = ObjectAnimator.ofFloat(view, "scaleX", 1.0f, 0.9f)
        val scaleDownY = ObjectAnimator.ofFloat(view, "scaleY", 1.0f, 0.9f)
        val scaleUpX = ObjectAnimator.ofFloat(view, "scaleX", 0.9f, 1.0f)
        val scaleUpY = ObjectAnimator.ofFloat(view, "scaleY", 0.9f, 1.0f)

        scaleDownX.duration = 100
        scaleDownY.duration = 100
        scaleUpX.duration = 100
        scaleUpY.duration = 100

        val scaleDown = AnimatorSet().apply {
            play(scaleDownX).with(scaleDownY)
        }

        val scaleUp = AnimatorSet().apply {
            play(scaleUpX).with(scaleUpY)
            interpolator = DecelerateInterpolator()
        }

        scaleDown.start()
        scaleDown.addListener(object : android.animation.AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: android.animation.Animator) {
                scaleUp.start()
                scaleUp.addListener(object : android.animation.AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: android.animation.Animator) {
                        action()
                    }
                })
            }
        })
    }

    private fun highlightActiveNav(view: View) {
        // Reset semua icon
        findViewById<android.widget.ImageView>(R.id.iconNavDashboard).isSelected = false
        findViewById<android.widget.ImageView>(R.id.iconNavTambah).isSelected = false
        findViewById<android.widget.ImageView>(R.id.iconNavEdit).isSelected = false
        findViewById<android.widget.ImageView>(R.id.iconNavHapus).isSelected = false
        
        // Set active icon
        when (view.id) {
            R.id.btnNavDashboard -> findViewById<android.widget.ImageView>(R.id.iconNavDashboard).isSelected = true
            R.id.btnNavTambah -> findViewById<android.widget.ImageView>(R.id.iconNavTambah).isSelected = true
            R.id.btnNavEdit -> findViewById<android.widget.ImageView>(R.id.iconNavEdit).isSelected = true
            R.id.btnNavHapus -> findViewById<android.widget.ImageView>(R.id.iconNavHapus).isSelected = true
        }
        
        view.alpha = 1.0f
        view.scaleX = 1.1f
        view.scaleY = 1.1f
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
                Toast.makeText(this@EditBookActivity, "Data buku dimuat", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@EditBookActivity, "Buku tidak ditemukan", Toast.LENGTH_SHORT).show()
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
                Toast.makeText(this@EditBookActivity, "Buku berhasil diupdate", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@EditBookActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun clearForm() {
        etJudul.text.clear()
        etPengarang.text.clear()
        etTahun.text.clear()
        etPenerbit.text.clear()
    }
}

