package com.example.suplaihub

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.suplaihub.data.api.ApiClient
import com.example.suplaihub.data.api.SessionManager
import com.example.suplaihub.data.repository.AuthRepository
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private var isPasswordVisible = false
    private lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_login)

        val rootLayout = findViewById<View>(R.id.rootLayout)
        ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnTogglePassword = findViewById<ImageButton>(R.id.btnTogglePassword)
        val btnLogin = findViewById<TextView>(R.id.btnLogin)
        val poppinsMedium = ResourcesCompat.getFont(this, R.font.poppins_medium)

        authRepository = AuthRepository(
            authApiService = ApiClient.getAuthApiService(this),
            sessionManager = SessionManager(this)
        )

        btnTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            val selection = etPassword.selectionEnd
            etPassword.inputType = if (isPasswordVisible) {
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            } else {
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
            etPassword.typeface = poppinsMedium
            if (selection >= 0) {
                etPassword.setSelection(selection)
            }
            btnTogglePassword.setImageResource(
                if (isPasswordVisible) R.drawable.ic_auth_eye_off else R.drawable.ic_auth_eye
            )
        }

        val etEmail = findViewById<EditText>(R.id.etEmail)
        btnLogin.setOnClickListener {
            val email = etEmail.text?.toString().orEmpty().trim().lowercase()
            val password = etPassword.text?.toString().orEmpty()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email dan kata sandi wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            setLoading(btnLogin, true)
            lifecycleScope.launch {
                val result = authRepository.login(email = email, password = password)
                setLoading(btnLogin, false)

                result.onSuccess { response ->
                    val role = response.data?.user?.role?.lowercase()
                    val target = when (role) {
                        "supplier" -> SupplierDashboardActivity::class.java
                        "client" -> MainActivity::class.java
                        else -> null
                    }

                    if (target != null) {
                        Toast.makeText(
                            this@LoginActivity,
                            response.message.ifBlank { "Login berhasil" },
                            Toast.LENGTH_SHORT
                        ).show()
                        val intent = Intent(this@LoginActivity, target).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(
                            this@LoginActivity,
                            "Role akun tidak dikenali: ${response.data?.user?.role}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }.onFailure { error ->
                    Toast.makeText(
                        this@LoginActivity,
                        error.message ?: "Gagal melakukan login",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun setLoading(button: TextView, isLoading: Boolean) {
        button.isEnabled = !isLoading
        button.alpha = if (isLoading) 0.7f else 1.0f
        button.text = if (isLoading) "Memproses..." else "Masuk"
    }
}
