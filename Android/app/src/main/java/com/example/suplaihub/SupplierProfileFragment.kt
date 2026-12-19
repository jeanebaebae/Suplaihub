package com.example.suplaihub

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.suplaihub.data.api.ApiClient
import com.example.suplaihub.data.api.SessionManager
import com.example.suplaihub.data.repository.UserRepository
import com.example.suplaihub.data.util.FormatUtils
import kotlinx.coroutines.launch

class SupplierProfileFragment : Fragment(R.layout.fragment_supplier_profile) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sessionManager = SessionManager(requireContext())
        val userRepository = UserRepository(ApiClient.getUserApiService(requireContext()))

        val tvAvatarInitials = view.findViewById<TextView>(R.id.tvAvatarInitials)
        val tvProfileName = view.findViewById<TextView>(R.id.tvProfileName)
        val btnEditName = view.findViewById<ImageButton>(R.id.btnEditName)
        val tvCreatedAt = view.findViewById<TextView>(R.id.tvCreatedAt)
        val tvAccountType = view.findViewById<TextView>(R.id.tvAccountType)
        val tvProfileEmail = view.findViewById<TextView>(R.id.tvProfileEmail)
        val tvProfileAddress = view.findViewById<TextView>(R.id.tvProfileAddress)
        val btnEditAddress = view.findViewById<ImageButton>(R.id.btnEditAddress)

        var currentName = sessionManager.getFullName().orEmpty()
        var currentAddress = sessionManager.getAddress().orEmpty()

        // Tampilkan data sesi sementara sambil mengambil data terbaru dari API
        if (currentName.isNotBlank()) {
            tvProfileName.text = currentName
            tvAvatarInitials.text = FormatUtils.initialsFromName(currentName)
        }
        sessionManager.getEmail()?.let { tvProfileEmail.text = it }
        tvProfileAddress.text = currentAddress.ifBlank { "Alamat belum diatur" }

        viewLifecycleOwner.lifecycleScope.launch {
            val result = userRepository.getProfile()
            result.onSuccess { response ->
                val profile = response.data ?: return@onSuccess
                currentName = profile.fullName.trim()
                tvProfileName.text = currentName
                tvAvatarInitials.text = FormatUtils.initialsFromName(currentName)
                tvProfileEmail.text = profile.email
                tvAccountType.text = profile.role.replaceFirstChar { it.uppercase() }
                tvCreatedAt.text = "Akun dibuat: ${FormatUtils.formatDateIsoShort(profile.createdAt)}"

                currentAddress = profile.address?.trim().orEmpty()
                sessionManager.saveAddress(currentAddress.ifBlank { null })
                tvProfileAddress.text = currentAddress.ifBlank { "Alamat belum diatur" }
            }.onFailure { error ->
                Toast.makeText(
                    requireContext(),
                    error.message ?: "Gagal memuat profil",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        btnEditName.setOnClickListener {
            val density = resources.displayMetrics.density
            val horizontalPadding = (20 * density).toInt()
            val topPadding = (8 * density).toInt()

            val container = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(horizontalPadding, topPadding, horizontalPadding, 0)
            }

            val etName = EditText(requireContext()).apply {
                hint = "Masukkan nama lengkap"
                setText(currentName)
                setSelection(text.length)
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
                maxLines = 1
            }
            container.addView(etName)

            AlertDialog.Builder(requireContext())
                .setTitle("Edit Nama")
                .setView(container)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Simpan") { _, _ ->
                    val newName = etName.text?.toString()?.trim().orEmpty()
                    if (newName.isBlank()) {
                        Toast.makeText(
                            requireContext(),
                            "Nama tidak boleh kosong",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setPositiveButton
                    }

                    btnEditName.isEnabled = false
                    viewLifecycleOwner.lifecycleScope.launch {
                        val updateResult = userRepository.updateProfile(fullName = newName)
                        btnEditName.isEnabled = true
                        updateResult.onSuccess { response ->
                            currentName = newName
                            tvProfileName.text = newName
                            tvAvatarInitials.text = FormatUtils.initialsFromName(newName)

                            val token = sessionManager.getToken().orEmpty()
                            val userId = sessionManager.getUserId().orEmpty()
                            val email = sessionManager.getEmail().orEmpty()
                            val role = sessionManager.getRole().orEmpty()
                            if (token.isNotBlank()) {
                                sessionManager.saveSession(
                                    token = token,
                                    userId = userId,
                                    email = email,
                                    fullName = newName,
                                    role = role,
                                    address = currentAddress.ifBlank { null }
                                )
                            }

                            Toast.makeText(
                                requireContext(),
                                response.message.ifBlank { "Nama berhasil diperbarui" },
                                Toast.LENGTH_SHORT
                            ).show()
                        }.onFailure { error ->
                            Toast.makeText(
                                requireContext(),
                                error.message ?: "Gagal memperbarui nama",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
                .show()
        }

        btnEditAddress.setOnClickListener {
            val density = resources.displayMetrics.density
            val horizontalPadding = (20 * density).toInt()
            val topPadding = (8 * density).toInt()

            val container = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(horizontalPadding, topPadding, horizontalPadding, 0)
            }

            val etAddress = EditText(requireContext()).apply {
                hint = "Masukkan alamat perusahaan"
                setText(currentAddress)
                setSelection(text.length)
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
                minLines = 2
                maxLines = 4
            }
            container.addView(etAddress)

            AlertDialog.Builder(requireContext())
                .setTitle("Edit Alamat Perusahaan")
                .setView(container)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Simpan") { _, _ ->
                    val newAddress = etAddress.text?.toString()?.trim().orEmpty()
                    if (newAddress.isBlank()) {
                        Toast.makeText(
                            requireContext(),
                            "Alamat tidak boleh kosong",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setPositiveButton
                    }

                    btnEditAddress.isEnabled = false
                    viewLifecycleOwner.lifecycleScope.launch {
                        val updateResult = userRepository.updateProfile(address = newAddress)
                        btnEditAddress.isEnabled = true
                        updateResult.onSuccess { response ->
                            currentAddress = newAddress
                            sessionManager.saveAddress(newAddress)
                            tvProfileAddress.text = newAddress
                            Toast.makeText(
                                requireContext(),
                                response.message.ifBlank { "Alamat berhasil diperbarui" },
                                Toast.LENGTH_SHORT
                            ).show()
                        }.onFailure { error ->
                            Toast.makeText(
                                requireContext(),
                                error.message ?: "Gagal memperbarui alamat",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
                .show()
        }

        view.findViewById<View>(R.id.btnLogout).setOnClickListener {
            sessionManager.clearSession()
            val intent = Intent(requireContext(), SplashActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
        }
    }
}
