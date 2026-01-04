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
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DeleteBookActivity : AppCompatActivity() {
    private lateinit var etNoBuku: EditText
    private lateinit var btnHapus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_delete_book)

        // Sembunyikan ActionBar untuk menghilangkan tulisan "ProjectUTS"
        supportActionBar?.hide()

        initViews()
        setupButton()
        setupBottomNavigation()
    }

    private fun initViews() {
        etNoBuku = findViewById(R.id.etNoBuku)
        btnHapus = findViewById(R.id.btnHapus)
    }

    private fun setupButton() {
        btnHapus.setOnClickListener { deleteBook() }
    }

    private fun setupBottomNavigation() {
        val navDashboard = findViewById<LinearLayout>(R.id.btnNavDashboard)
        val navTambah = findViewById<LinearLayout>(R.id.btnNavTambah)
        val navEdit = findViewById<LinearLayout>(R.id.btnNavEdit)
        val navHapus = findViewById<LinearLayout>(R.id.btnNavHapus)

        // Highlight active page
        highlightActiveNav(navHapus)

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
                startActivity(Intent(this, EditBookActivity::class.java))
                finish()
            }
        }
        navHapus.setOnClickListener {
            animateClick(navHapus) {
                // Already on Delete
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
                        etNoBuku.text.clear()
                        Toast.makeText(this@DeleteBookActivity, "Buku berhasil dihapus", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(this@DeleteBookActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Tidak", null)
            .show()
    }
}

