package com.example.suplaihub

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment

class SupplierDashboardFragment : Fragment(R.layout.fragment_supplier_dashboard) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val host = activity as? SupplierDashboardActivity ?: return

        view.findViewById<View>(R.id.btnAddCatalogProduct).setOnClickListener {
            host.openAddProduct()
        }
    }
}
