package com.example.suplaihub

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class LoginActivity : AppCompatActivity() {

    private var isPasswordVisible = false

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
        val btnLogin = findViewById<View>(R.id.btnLogin)
        val poppinsMedium = ResourcesCompat.getFont(this, R.font.poppins_medium)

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

            val target = when {
                (email == "client@suplaihub.com" || email == "budisantoso@mail.com") && password == "123456" -> {
                    MainActivity::class.java
                }
                (email == "supplier@suplaihub.com" || email == "jokowislank@mail.com") && password == "123456" -> {
                    SupplierDashboardActivity::class.java
                }
                else -> null
            }

            if (target != null) {
                val intent = Intent(this, target).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(
                    this,
                    "Gunakan akun sementara:\nClient: client@suplaihub.com / 123456\nSupplier: supplier@suplaihub.com / 123456",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
