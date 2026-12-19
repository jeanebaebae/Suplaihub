package com.example.suplaihub

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.ImageViewCompat
import androidx.lifecycle.lifecycleScope
import com.example.suplaihub.data.api.ApiClient
import com.example.suplaihub.data.api.SessionManager
import com.example.suplaihub.data.repository.AuthRepository
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private var isPasswordVisible = false
    private var isConfirmPasswordVisible = false
    private var selectedRole: String = ROLE_CLIENT
    private lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_register)

        val rootLayout = findViewById<View>(R.id.rootLayout)
        ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val etFullName = findViewById<EditText>(R.id.etFullName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnTogglePassword = findViewById<ImageButton>(R.id.btnTogglePassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        val btnToggleConfirmPassword = findViewById<ImageButton>(R.id.btnToggleConfirmPassword)

        val tabClient = findViewById<LinearLayout>(R.id.tabClient)
        val ivClientIcon = findViewById<ImageView>(R.id.ivClientIcon)
        val tvClientLabel = findViewById<TextView>(R.id.tvClientLabel)

        val tabSupplier = findViewById<LinearLayout>(R.id.tabSupplier)
        val ivSupplierIcon = findViewById<ImageView>(R.id.ivSupplierIcon)
        val tvSupplierLabel = findViewById<TextView>(R.id.tvSupplierLabel)

        val btnRegister = findViewById<TextView>(R.id.btnRegister)
        val poppinsMedium = ResourcesCompat.getFont(this, R.font.poppins_medium)

        authRepository = AuthRepository(
            authApiService = ApiClient.getAuthApiService(this),
            sessionManager = SessionManager(this)
        )

        btnTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            applyPasswordVisibility(etPassword, btnTogglePassword, isPasswordVisible, poppinsMedium)
        }

        btnToggleConfirmPassword.setOnClickListener {
            isConfirmPasswordVisible = !isConfirmPasswordVisible
            applyPasswordVisibility(
                etConfirmPassword,
                btnToggleConfirmPassword,
                isConfirmPasswordVisible,
                poppinsMedium
            )
        }

        fun updateRoleTabs() {
            val activeTextColor = ContextCompat.getColor(this, R.color.suplaihub_maroon_text)
            val inactiveTextColor = ContextCompat.getColor(this, R.color.suplaihub_white_80)
            val activeElevation = resources.displayMetrics.density

            if (selectedRole == ROLE_CLIENT) {
                tabClient.setBackgroundResource(R.drawable.bg_auth_role_active)
                tabClient.elevation = activeElevation
                tvClientLabel.setTextColor(activeTextColor)
                ImageViewCompat.setImageTintList(ivClientIcon, ColorStateList.valueOf(activeTextColor))

                tabSupplier.setBackgroundColor(Color.TRANSPARENT)
                tabSupplier.elevation = 0f
                tvSupplierLabel.setTextColor(inactiveTextColor)
                ImageViewCompat.setImageTintList(ivSupplierIcon, ColorStateList.valueOf(inactiveTextColor))
            } else {
                tabSupplier.setBackgroundResource(R.drawable.bg_auth_role_active)
                tabSupplier.elevation = activeElevation
                tvSupplierLabel.setTextColor(activeTextColor)
                ImageViewCompat.setImageTintList(ivSupplierIcon, ColorStateList.valueOf(activeTextColor))

                tabClient.setBackgroundColor(Color.TRANSPARENT)
                tabClient.elevation = 0f
                tvClientLabel.setTextColor(inactiveTextColor)
                ImageViewCompat.setImageTintList(ivClientIcon, ColorStateList.valueOf(inactiveTextColor))
            }
        }

        tabClient.setOnClickListener {
            selectedRole = ROLE_CLIENT
            updateRoleTabs()
        }

        tabSupplier.setOnClickListener {
            selectedRole = ROLE_SUPPLIER
            updateRoleTabs()
        }

        updateRoleTabs()

        btnRegister.setOnClickListener {
            val fullName = etFullName.text?.toString().orEmpty().trim()
            val email = etEmail.text?.toString().orEmpty().trim().lowercase()
            val password = etPassword.text?.toString().orEmpty()
            val confirmPassword = etConfirmPassword.text?.toString().orEmpty()
            val roleParam = selectedRole.lowercase()

            if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Semua kolom wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, "Konfirmasi kata sandi tidak cocok", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            setLoading(btnRegister, true)
            lifecycleScope.launch {
                val result = authRepository.register(
                    fullName = fullName,
                    email = email,
                    password = password,
                    role = roleParam
                )
                setLoading(btnRegister, false)

                result.onSuccess { response ->
                    Toast.makeText(
                        this@RegisterActivity,
                        response.message.ifBlank { "Registrasi berhasil" },
                        Toast.LENGTH_SHORT
                    ).show()
                    val role = response.data?.user?.role?.lowercase() ?: roleParam
                    val target = if (role == "supplier") {
                        SupplierDashboardActivity::class.java
                    } else {
                        MainActivity::class.java
                    }
                    val intent = Intent(this@RegisterActivity, target).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()
                }.onFailure { error ->
                    Toast.makeText(
                        this@RegisterActivity,
                        error.message ?: "Gagal melakukan registrasi",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun setLoading(button: TextView, isLoading: Boolean) {
        button.isEnabled = !isLoading
        button.alpha = if (isLoading) 0.7f else 1.0f
        button.text = if (isLoading) "Memproses..." else "Daftar"
    }

    private fun applyPasswordVisibility(
        editText: EditText,
        toggleButton: ImageButton,
        visible: Boolean,
        typeface: android.graphics.Typeface?
    ) {
        val selection = editText.selectionEnd
        editText.inputType = if (visible) {
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        } else {
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        editText.typeface = typeface
        if (selection >= 0) {
            editText.setSelection(selection)
        }
        toggleButton.setImageResource(
            if (visible) R.drawable.ic_auth_eye_off else R.drawable.ic_auth_eye
        )
    }

    companion object {
        const val ROLE_CLIENT = "Client"
        const val ROLE_SUPPLIER = "Supplier"
    }
}
