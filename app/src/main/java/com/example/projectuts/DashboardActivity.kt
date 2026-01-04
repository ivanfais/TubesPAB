package com.example.projectuts

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DashboardActivity : AppCompatActivity() {
    private lateinit var llBooksGrid: LinearLayout
    private lateinit var tvEmpty: TextView
    private lateinit var etSearch: EditText
    private lateinit var btnClearSearch: TextView
    private lateinit var sessionManager: SessionManager

    private var allBooks: List<Book> = emptyList()
    private var filteredBooks: List<Book> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Check session - jika belum login, redirect ke LoginActivity
        sessionManager = SessionManager(this)
        if (!sessionManager.isLoggedIn()) {
            navigateToLogin()
            return
        }
        
        setContentView(R.layout.activity_dashboard)

        // Sembunyikan ActionBar untuk menghilangkan tulisan "ProjectUTS"
        supportActionBar?.hide()

        initViews()
        setupBottomNavigation()
        setupSearch()
        loadBooks()
    }
    
    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun initViews() {
        llBooksGrid = findViewById(R.id.llBooksGrid)
        tvEmpty = findViewById(R.id.tvEmpty)
        etSearch = findViewById(R.id.etSearch)
        btnClearSearch = findViewById(R.id.btnClearSearch)
        
        // Setup logout button
        val btnLogout = findViewById<TextView>(R.id.btnLogout)
        btnLogout.setOnClickListener {
            sessionManager.logout()
            navigateToLogin()
        }
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                btnClearSearch.visibility = if (s.isNullOrEmpty()) TextView.GONE else TextView.VISIBLE
                filterBooks()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        btnClearSearch.setOnClickListener {
            etSearch.text.clear()
            btnClearSearch.visibility = TextView.GONE
            filterBooks()
        }
    }

    private fun setupBottomNavigation() {
        val navDashboard = findViewById<LinearLayout>(R.id.btnNavDashboard)
        val navTambah = findViewById<LinearLayout>(R.id.btnNavTambah)
        val navEdit = findViewById<LinearLayout>(R.id.btnNavEdit)
        val navHapus = findViewById<LinearLayout>(R.id.btnNavHapus)

        // Highlight active page
        highlightActiveNav(navDashboard)

        navDashboard.setOnClickListener {
            animateClick(navDashboard) {
                // Already on Dashboard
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

    override fun onResume() {
        super.onResume()
        loadBooks()
    }

    private fun loadBooks() {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.api.getBooks()
                }
                allBooks = response.data
                filteredBooks = allBooks
                displayBooks(filteredBooks)
            } catch (e: Exception) {
                tvEmpty.visibility = TextView.VISIBLE
                tvEmpty.text = "Error: ${e.message}"
                llBooksGrid.removeAllViews()
            }
        }
    }

    private fun filterBooks() {
        val searchQuery = etSearch.text.toString().trim().lowercase()

        filteredBooks = if (searchQuery.isEmpty()) {
            allBooks
        } else {
            allBooks.filter { book ->
                book.judul.lowercase().contains(searchQuery) ||
                book.pengarang.lowercase().contains(searchQuery) ||
                book.penerbit.lowercase().contains(searchQuery) ||
                book.tahun.lowercase().contains(searchQuery)
            }
        }

        displayBooks(filteredBooks)
    }

    private fun displayBooks(books: List<Book>) {
        llBooksGrid.removeAllViews()

        if (books.isEmpty()) {
            tvEmpty.visibility = TextView.VISIBLE
            return
        }

        tvEmpty.visibility = TextView.GONE

        // Display books in vertical list (not grid)
        books.forEach { book ->
            val cardView = LayoutInflater.from(this).inflate(R.layout.item_book_card, llBooksGrid, false)
            
            val tvBookTitle: TextView = cardView.findViewById(R.id.tvBookTitle)
            val tvBookAuthor: TextView = cardView.findViewById(R.id.tvBookAuthor)
            val tvBookInfo: TextView = cardView.findViewById(R.id.tvBookInfo)

            tvBookTitle.text = book.judul
            tvBookAuthor.text = book.pengarang
            tvBookInfo.text = "${book.tahun} | ${book.penerbit}"

            llBooksGrid.addView(cardView)
        }
    }
}
