package com.example.projectuts

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Sembunyikan ActionBar untuk menghilangkan tulisan "ProjectUTS"
        supportActionBar?.hide()

        val btnDashboard: Button = findViewById(R.id.btnDashboard)
        val btnTambahBuku: Button = findViewById(R.id.btnTambahBuku)
        val btnEditHapus: Button = findViewById(R.id.btnEditHapus)

        btnDashboard.setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
        }

        btnTambahBuku.setOnClickListener {
            startActivity(Intent(this, AddBookActivity::class.java))
        }

        btnEditHapus.setOnClickListener {
            startActivity(Intent(this, EditDeleteBookActivity::class.java))
        }
    }
}
