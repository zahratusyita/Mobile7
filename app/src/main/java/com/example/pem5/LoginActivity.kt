package com.example.pem5

import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.pem5.model.LoginRequest
import com.example.pem5.network.RetrofitClient
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var loadingContainer: View
    private lateinit var loginScrollView: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (isSudahLogin()) {
            startActivity(Intent(this, PasienActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_login)
        aturWarnaSystemBar()
        aturInsetLayar()

        // Inisialisasi view
        etEmail    = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin   = findViewById(R.id.btnLogin)
        progressBar = findViewById(R.id.progressBar)
        loadingContainer = findViewById(R.id.loadingContainer)
        loginScrollView = findViewById(R.id.loginScrollView)

        aturScrollSaatKeyboardMuncul()

        btnLogin.setOnClickListener {
            doLogin()
        }
    }

    private fun doLogin() {
        val email    = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        // Validasi input tidak boleh kosong
        if (email.isEmpty()) {
            etEmail.error = "Email tidak boleh kosong"
            etEmail.requestFocus()
            return
        }
        if (password.isEmpty()) {
            etPassword.error = "Password tidak boleh kosong"
            etPassword.requestFocus()
            return
        }

        sendLoginRequest(LoginRequest(email = email, password = password))
    }

    private fun sendLoginRequest(request: LoginRequest) {
        lifecycleScope.launch {
            showLoading(true)
            try {
                // POST ke https://api.pahrul.my.id/api/login
                val response = RetrofitClient.apiService.login(request)

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.success) {
                        // Login berhasil — ambil token dan nama user
                        val token    = body.data?.token ?: ""
                        val namaUser = body.data?.user?.name ?: "User"

                        // Simpan token ke SharedPreferences
                        simpanToken(token, namaUser)

                        showMessage("Selamat datang, $namaUser!")

                        // Pindah ke halaman daftar pasien
                        startActivity(Intent(this@LoginActivity, PasienActivity::class.java))
                        finish() // tutup LoginActivity agar tidak bisa kembali
                    } else {
                        // Login gagal (email/password salah)
                        showMessage(body?.message ?: "Login gagal")
                    }
                } else {
                    showMessage("Error ${response.code()}: Periksa email dan password")
                }
            } catch (e: Exception) {
                showMessage("Koneksi gagal: ${e.message}")
            } finally {
                showLoading(false)
            }
        }
    }

    // Simpan token dan nama user agar bisa dipakai di PasienActivity
    private fun simpanToken(token: String, namaUser: String) {
        val prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("TOKEN", token)
            .putString("NAMA_USER", namaUser)
            .apply()
    }

    private fun isSudahLogin(): Boolean {
        val prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        return !prefs.getString("TOKEN", "").isNullOrEmpty()
    }

    private fun aturInsetLayar() {
        val header = findViewById<View>(R.id.headerLogin)
        val scrollView = findViewById<View>(R.id.loginScrollView)

        val headerPaddingLeft = header.paddingLeft
        val headerPaddingTop = header.paddingTop
        val headerPaddingRight = header.paddingRight
        val headerPaddingBottom = header.paddingBottom
        val scrollPaddingLeft = scrollView.paddingLeft
        val scrollPaddingTop = scrollView.paddingTop
        val scrollPaddingRight = scrollView.paddingRight
        val scrollPaddingBottom = scrollView.paddingBottom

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

        ViewCompat.setOnApplyWindowInsetsListener(scrollView) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            val keyboardBottom = maxOf(systemBars.bottom, ime.bottom)

            view.setPadding(
                scrollPaddingLeft,
                scrollPaddingTop,
                scrollPaddingRight,
                scrollPaddingBottom + keyboardBottom
            )

            if (ime.bottom > 0) {
                currentFocus?.let { focusedView ->
                    scrollView.post { geserFieldAgarTerlihat(focusedView) }
                }
            }

            insets
        }
    }

    private fun aturWarnaSystemBar() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = true
    }

    private fun aturScrollSaatKeyboardMuncul() {
        etEmail.setOnFocusChangeListener { view, hasFocus ->
            if (hasFocus) geserFieldAgarTerlihat(view)
        }

        etPassword.setOnFocusChangeListener { view, hasFocus ->
            if (hasFocus) geserFieldAgarTerlihat(view)
        }
    }

    private fun geserFieldAgarTerlihat(view: View) {
        view.postDelayed({
            val rect = Rect()
            view.getDrawingRect(rect)
            loginScrollView.offsetDescendantRectToMyCoords(view, rect)

            val targetScrollY = rect.top -
                resources.getDimensionPixelSize(R.dimen.login_keyboard_focus_offset)

            loginScrollView.smoothScrollTo(0, targetScrollY.coerceAtLeast(0))
        }, 250)
    }

    private fun showLoading(isLoading: Boolean) {
        loadingContainer.visibility = if (isLoading) View.VISIBLE else View.GONE
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnLogin.isEnabled = !isLoading
        etEmail.isEnabled = !isLoading
        etPassword.isEnabled = !isLoading
        btnLogin.text = if (isLoading) "Memproses..." else "Masuk"
    }

    private fun showMessage(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
