package com.example.suplaihub

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment

class SupplierProfileFragment : Fragment(R.layout.fragment_supplier_profile) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btnLogout).setOnClickListener {
            val intent = Intent(requireContext(), SplashActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
        }
    }
}
