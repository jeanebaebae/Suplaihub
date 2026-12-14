package com.example.suplaihub

import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

class AddProductFragment : Fragment(R.layout.fragment_add_product) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btnUploadPhoto).setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Pilih foto produk (JPG/PNG maks. 5 MB)",
                Toast.LENGTH_SHORT
            ).show()
        }

        val btnCategoryDropdown = view.findViewById<View>(R.id.btnCategoryDropdown)
        val tvSelectedCategory = view.findViewById<TextView>(R.id.tvSelectedCategory)
        val categories = listOf("Bahan Baku", "Kemasan", "Logistik", "Mesin", "Jasa B2B")

        btnCategoryDropdown.setOnClickListener { anchor ->
            val popup = PopupMenu(requireContext(), anchor)
            categories.forEach { cat -> popup.menu.add(cat) }
            popup.setOnMenuItemClickListener { item ->
                tvSelectedCategory.text = item.title
                true
            }
            popup.show()
        }

        view.findViewById<View>(R.id.btnSavePublish).setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Produk berhasil disimpan & diterbitkan!",
                Toast.LENGTH_SHORT
            ).show()
            parentFragmentManager.popBackStack()
        }

        view.findViewById<View>(R.id.btnCancel).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }
}
