package com.example.pem5

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pem5.adapter.PasienAdapter
import com.example.pem5.network.RetrofitClient
import kotlinx.coroutines.launch

class PasienActivity : AppCompatActivity() {

    private lateinit var tvNamaUser: TextView
    private lateinit var rvPasien: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvEmpty: TextView
    private lateinit var btnLogout: TextView
    private lateinit var adapter: PasienAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pasien)
        aturWarnaSystemBar()
        aturInsetLayar()

        // Inisialisasi view
        tvNamaUser  = findViewById(R.id.tvNamaUser)
        rvPasien    = findViewById(R.id.rvPasien)
        progressBar = findViewById(R.id.progressBar)
        tvEmpty     = findViewById(R.id.tvEmpty)
        btnLogout   = findViewById(R.id.btnLogout)

        // Ambil token dan nama user yang disimpan saat login
        val prefs    = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val token    = prefs.getString("TOKEN", "") ?: ""
        val namaUser = prefs.getString("NAMA_USER", "User") ?: "User"

        tvNamaUser.text = "Selamat datang, $namaUser"

        // Setup RecyclerView
        adapter = PasienAdapter()
        rvPasien.layoutManager = LinearLayoutManager(this)
        rvPasien.adapter = adapter

        btnLogout.setOnClickListener {
            logout()
        }

        // Ambil data pasien dari API
        loadDataPasien(token)
    }

    private fun aturInsetLayar() {
        val root = findViewById<View>(R.id.rootPasien)
        val header = findViewById<View>(R.id.headerPasien)

        val rootPaddingLeft = root.paddingLeft
        val rootPaddingTop = root.paddingTop
        val rootPaddingRight = root.paddingRight
        val rootPaddingBottom = root.paddingBottom
        val headerPaddingLeft = header.paddingLeft
        val headerPaddingTop = header.paddingTop
        val headerPaddingRight = header.paddingRight
        val headerPaddingBottom = header.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(header) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                headerPaddingLeft,
                headerPaddingTop + systemBars.top,
                headerPaddingRight,
                headerPaddingBottom
            )
            insets
        }

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                rootPaddingLeft,
                rootPaddingTop,
                rootPaddingRight,
                rootPaddingBottom + systemBars.bottom
            )
            insets
        }
    }

    private fun aturWarnaSystemBar() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = true
    }

    private fun logout() {
        getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()

        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    private fun loadDataPasien(token: String) {
        lifecycleScope.launch {
            showLoading(true)
            try {
                // GET ke https://api.pahrul.my.id/api/pasien
                // Header: Authorization: Bearer {token}
                val response = RetrofitClient.apiService.getPasien("Bearer $token")

                if (response.isSuccessful) {
                    val listPasien = response.body()?.data ?: emptyList()

                    if (listPasien.isEmpty()) {
                        tvEmpty.visibility  = View.VISIBLE
                        rvPasien.visibility = View.GONE
                    } else {
                        tvEmpty.visibility  = View.GONE
                        rvPasien.visibility = View.VISIBLE
                        adapter.setData(listPasien)
                    }
                } else {
                    showMessage("Gagal mengambil data: ${response.code()}")
                    tvEmpty.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                showMessage("Koneksi gagal: ${e.message}")
                tvEmpty.visibility = View.VISIBLE
            } finally {
                showLoading(false)
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun showMessage(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
