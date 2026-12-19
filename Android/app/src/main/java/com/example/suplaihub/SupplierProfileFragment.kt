package com.example.suplaihub

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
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
        val tvCreatedAt = view.findViewById<TextView>(R.id.tvCreatedAt)
        val tvAccountType = view.findViewById<TextView>(R.id.tvAccountType)
        val tvProfileEmail = view.findViewById<TextView>(R.id.tvProfileEmail)

        // Tampilkan data sesi sementara sambil mengambil data terbaru dari API
        val cachedName = sessionManager.getFullName().orEmpty()
        if (cachedName.isNotBlank()) {
            tvProfileName.text = cachedName
            tvAvatarInitials.text = FormatUtils.initialsFromName(cachedName)
        }
        sessionManager.getEmail()?.let { tvProfileEmail.text = it }

        viewLifecycleOwner.lifecycleScope.launch {
            val result = userRepository.getProfile()
            result.onSuccess { response ->
                val profile = response.data ?: return@onSuccess
                tvProfileName.text = profile.fullName
                tvAvatarInitials.text = FormatUtils.initialsFromName(profile.fullName)
                tvProfileEmail.text = profile.email
                tvAccountType.text = profile.role.replaceFirstChar { it.uppercase() }
                tvCreatedAt.text = "Akun dibuat: ${FormatUtils.formatDateIsoShort(profile.createdAt)}"
            }.onFailure { error ->
                Toast.makeText(
                    requireContext(),
                    error.message ?: "Gagal memuat profil",
                    Toast.LENGTH_SHORT
                ).show()
            }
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
