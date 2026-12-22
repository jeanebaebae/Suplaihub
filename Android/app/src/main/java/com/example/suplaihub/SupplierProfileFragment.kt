package com.example.suplaihub

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.text.InputType
import android.util.Base64
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.suplaihub.data.api.ApiClient
import com.example.suplaihub.data.api.SessionManager
import com.example.suplaihub.data.repository.UserRepository
import com.example.suplaihub.data.util.FormatUtils
import com.example.suplaihub.data.util.ProductImageLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.Locale

class SupplierProfileFragment : Fragment(R.layout.fragment_supplier_profile) {

    private lateinit var sessionManager: SessionManager
    private lateinit var userRepository: UserRepository
    private var tvAvatarInitials: TextView? = null
    private var ivAvatarPhoto: ImageView? = null
    private var btnEditAvatar: ImageButton? = null

    private val pickAvatarLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            uploadSelectedAvatar(uri)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())
        userRepository = UserRepository(ApiClient.getUserApiService(requireContext()))

        val avatarContainer = view.findViewById<View>(R.id.avatarContainer)
        val initialsView = view.findViewById<TextView>(R.id.tvAvatarInitials)
        val avatarPhotoView = view.findViewById<ImageView>(R.id.ivAvatarPhoto)
        val editAvatarBtn = view.findViewById<ImageButton>(R.id.btnEditAvatar)
        tvAvatarInitials = initialsView
        ivAvatarPhoto = avatarPhotoView
        btnEditAvatar = editAvatarBtn

        val tvProfileName = view.findViewById<TextView>(R.id.tvProfileName)
        val btnEditName = view.findViewById<ImageButton>(R.id.btnEditName)
        val tvCreatedAt = view.findViewById<TextView>(R.id.tvCreatedAt)
        val tvAccountType = view.findViewById<TextView>(R.id.tvAccountType)
        val tvProfileEmail = view.findViewById<TextView>(R.id.tvProfileEmail)
        val tvProfileAddress = view.findViewById<TextView>(R.id.tvProfileAddress)
        val btnEditAddress = view.findViewById<ImageButton>(R.id.btnEditAddress)

        val openAvatarPicker = View.OnClickListener {
            pickAvatarLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
        avatarContainer.setOnClickListener(openAvatarPicker)
        editAvatarBtn.setOnClickListener(openAvatarPicker)

        var currentName = sessionManager.getFullName().orEmpty()
        var currentAddress = sessionManager.getAddress().orEmpty()

        // Tampilkan data sesi sementara sambil mengambil data terbaru dari API
        if (currentName.isNotBlank()) {
            tvProfileName.text = currentName
            initialsView.text = FormatUtils.initialsFromName(currentName)
        }
        sessionManager.getEmail()?.let { tvProfileEmail.text = it }
        tvProfileAddress.text = currentAddress.ifBlank { "Alamat belum diatur" }
        ProductImageLoader.loadOptional(
            imageView = avatarPhotoView,
            placeholderView = initialsView,
            rawUrl = sessionManager.getAvatarUrl(),
            scope = viewLifecycleOwner.lifecycleScope
        )

        viewLifecycleOwner.lifecycleScope.launch {
            val result = userRepository.getProfile()
            result.onSuccess { response ->
                val profile = response.data ?: return@onSuccess
                currentName = profile.fullName.trim()
                tvProfileName.text = currentName
                initialsView.text = FormatUtils.initialsFromName(currentName)
                tvProfileEmail.text = profile.email
                tvAccountType.text = profile.role.replaceFirstChar { it.uppercase() }
                tvCreatedAt.text = "Akun dibuat: ${FormatUtils.formatDateIsoShort(profile.createdAt)}"

                currentAddress = profile.address?.trim().orEmpty()
                sessionManager.saveAddress(currentAddress.ifBlank { null })
                tvProfileAddress.text = currentAddress.ifBlank { "Alamat belum diatur" }

                val avatarUrl = profile.avatarUrl?.trim().takeIf { !it.isNullOrEmpty() }
                sessionManager.saveAvatarUrl(avatarUrl)
                ProductImageLoader.loadOptional(
                    imageView = avatarPhotoView,
                    placeholderView = initialsView,
                    rawUrl = avatarUrl,
                    scope = viewLifecycleOwner.lifecycleScope
                )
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
                            initialsView.text = FormatUtils.initialsFromName(newName)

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

    override fun onDestroyView() {
        super.onDestroyView()
        tvAvatarInitials = null
        ivAvatarPhoto = null
        btnEditAvatar = null
    }

    private fun uploadSelectedAvatar(uri: Uri) {
        val resolver = requireContext().contentResolver
        val rawMime = resolver.getType(uri)?.lowercase(Locale.ROOT)
        val mimeType = when (rawMime) {
            "image/jpeg", "image/jpg" -> "image/jpeg"
            "image/png" -> "image/png"
            else -> {
                Toast.makeText(
                    requireContext(),
                    "Format foto harus JPG atau PNG",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
        }

        btnEditAvatar?.isEnabled = false
        btnEditAvatar?.alpha = 0.6f

        viewLifecycleOwner.lifecycleScope.launch {
            val fileMeta = withContext(Dispatchers.IO) {
                var displayName = "avatar"
                resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (nameIdx >= 0) {
                            displayName = cursor.getString(nameIdx) ?: displayName
                        }
                    }
                }

                val buffer = ByteArrayOutputStream()
                var tooLarge = false
                resolver.openInputStream(uri)?.use { input ->
                    val chunk = ByteArray(8 * 1024)
                    var total = 0
                    while (true) {
                        val read = input.read(chunk)
                        if (read == -1) break
                        total += read
                        if (total > MAX_AVATAR_SIZE_BYTES) {
                            tooLarge = true
                            break
                        }
                        buffer.write(chunk, 0, read)
                    }
                } ?: return@withContext null

                if (tooLarge) {
                    Triple(displayName, ByteArray(0), true)
                } else {
                    Triple(displayName, buffer.toByteArray(), false)
                }
            }

            if (fileMeta == null) {
                btnEditAvatar?.isEnabled = true
                btnEditAvatar?.alpha = 1.0f
                Toast.makeText(requireContext(), "Gagal membaca file gambar", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val (displayName, bytes, tooLarge) = fileMeta
            if (tooLarge) {
                btnEditAvatar?.isEnabled = true
                btnEditAvatar?.alpha = 1.0f
                Toast.makeText(
                    requireContext(),
                    "Ukuran foto melebihi batas maksimal 5 MB",
                    Toast.LENGTH_SHORT
                ).show()
                return@launch
            }

            if (bytes.isEmpty()) {
                btnEditAvatar?.isEnabled = true
                btnEditAvatar?.alpha = 1.0f
                Toast.makeText(requireContext(), "File gambar kosong", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val base64Image = withContext(Dispatchers.IO) {
                Base64.encodeToString(bytes, Base64.NO_WRAP)
            }

            val result = userRepository.uploadAvatar(
                imageBase64 = base64Image,
                mimeType = mimeType,
                fileName = displayName
            )

            btnEditAvatar?.isEnabled = true
            btnEditAvatar?.alpha = 1.0f

            result.onSuccess { response ->
                val newAvatarUrl = response.data?.avatarUrl
                sessionManager.saveAvatarUrl(newAvatarUrl)
                ivAvatarPhoto?.let { photoView ->
                    photoView.setImageURI(uri)
                    photoView.visibility = View.VISIBLE
                    tvAvatarInitials?.visibility = View.GONE
                    if (!newAvatarUrl.isNullOrBlank()) {
                        ProductImageLoader.loadOptional(
                            imageView = photoView,
                            placeholderView = tvAvatarInitials,
                            rawUrl = newAvatarUrl,
                            scope = viewLifecycleOwner.lifecycleScope
                        )
                    }
                }
                Toast.makeText(
                    requireContext(),
                    response.message.ifBlank { "Foto profil berhasil diperbarui" },
                    Toast.LENGTH_SHORT
                ).show()
            }.onFailure { error ->
                Toast.makeText(
                    requireContext(),
                    error.message ?: "Gagal mengunggah foto profil",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    companion object {
        private const val MAX_AVATAR_SIZE_BYTES = 5 * 1024 * 1024
    }
}
