package com.example.suplaihub

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import java.text.NumberFormat
import java.util.Locale

class CartFragment : Fragment(R.layout.fragment_cart) {

    private var quantityKg = 500
    private var isChecked = true
    private var isItemDeleted = false
    private val unitPrice = 18500L

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val cartItemCard = view.findViewById<View>(R.id.cartItemCard)
        val tvEmptyCart = view.findViewById<View>(R.id.tvEmptyCart)
        val checkboxContainer = view.findViewById<View>(R.id.checkboxContainer)
        val ivCheckmark = view.findViewById<ImageView>(R.id.ivCheckmark)
        val tvQuantity = view.findViewById<TextView>(R.id.tvQuantity)
        val tvTotalPrice = view.findViewById<TextView>(R.id.tvTotalPrice)

        val rupiahFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))

        fun updateTotalUi(useInitialFigmaTotal: Boolean = false) {
            tvQuantity.text = "$quantityKg kg"
            if (isChecked) {
                checkboxContainer.setBackgroundResource(R.drawable.bg_checkbox_checked)
                ivCheckmark.visibility = View.VISIBLE
            } else {
                checkboxContainer.setBackgroundResource(R.drawable.bg_checkbox_unchecked)
                ivCheckmark.visibility = View.GONE
            }

            if (isItemDeleted || !isChecked) {
                tvTotalPrice.text = "Rp 0"
            } else if (useInitialFigmaTotal) {
                tvTotalPrice.text = "Rp 17.700.000"
            } else {
                val total = quantityKg * unitPrice
                tvTotalPrice.text = "Rp ${rupiahFormat.format(total)}"
            }
        }

        updateTotalUi(useInitialFigmaTotal = true)

        view.findViewById<View>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        checkboxContainer.setOnClickListener {
            isChecked = !isChecked
            updateTotalUi()
        }

        view.findViewById<View>(R.id.btnMinus).setOnClickListener {
            if (quantityKg > 25) {
                quantityKg -= 25
                updateTotalUi()
            }
        }

        view.findViewById<View>(R.id.btnPlus).setOnClickListener {
            quantityKg += 25
            updateTotalUi()
        }

        view.findViewById<View>(R.id.btnDeleteItem).setOnClickListener {
            isItemDeleted = true
            cartItemCard.visibility = View.GONE
            tvEmptyCart.visibility = View.VISIBLE
            updateTotalUi()
        }

        view.findViewById<View>(R.id.btnCheckout).setOnClickListener {
            if (isItemDeleted || !isChecked) {
                Toast.makeText(requireContext(), "Pilih minimal 1 produk untuk checkout", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Checkout berhasil diproses!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
