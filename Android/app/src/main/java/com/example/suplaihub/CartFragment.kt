package com.example.suplaihub

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.suplaihub.data.api.ApiClient
import com.example.suplaihub.data.model.CartItemDto
import com.example.suplaihub.data.repository.CartRepository
import com.example.suplaihub.data.util.FormatUtils
import com.example.suplaihub.data.util.ProductImageLoader
import kotlinx.coroutines.launch

class CartFragment : Fragment(R.layout.fragment_cart) {

    private lateinit var cartRepository: CartRepository
    private val cartItems = mutableListOf<CartItemDto>()
    private val selectedIds = mutableSetOf<String>()
    private lateinit var adapter: RecyclerView.Adapter<RecyclerView.ViewHolder>
    private lateinit var rvCartItems: RecyclerView
    private lateinit var tvEmptyCart: TextView
    private lateinit var tvTotalPrice: TextView
    private lateinit var btnCheckout: View

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        cartRepository = CartRepository(ApiClient.getCartApiService(requireContext()))

        rvCartItems = view.findViewById(R.id.rvCartItems)
        tvEmptyCart = view.findViewById(R.id.tvEmptyCart)
        tvTotalPrice = view.findViewById(R.id.tvTotalPrice)
        btnCheckout = view.findViewById(R.id.btnCheckout)

        view.findViewById<View>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        rvCartItems.layoutManager = LinearLayoutManager(requireContext())
        adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_cart, parent, false)
                return object : RecyclerView.ViewHolder(itemView) {}
            }

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val item = cartItems[position]
                val product = item.products
                val unit = product?.unit?.takeIf { it.isNotBlank() } ?: "kg"
                val isChecked = selectedIds.contains(item.id)
                val v = holder.itemView

                val checkboxContainer = v.findViewById<View>(R.id.checkboxContainer)
                val ivCheckmark = v.findViewById<ImageView>(R.id.ivCheckmark)
                checkboxContainer.setBackgroundResource(
                    if (isChecked) R.drawable.bg_checkbox_checked else R.drawable.bg_checkbox_unchecked
                )
                ivCheckmark.visibility = if (isChecked) View.VISIBLE else View.GONE

                checkboxContainer.setOnClickListener {
                    if (selectedIds.contains(item.id)) {
                        selectedIds.remove(item.id)
                    } else {
                        selectedIds.add(item.id)
                    }
                    notifyItemChanged(holder.bindingAdapterPosition)
                    updateTotalUi()
                }

                val ivCartProductImage = v.findViewById<ImageView>(R.id.ivCartProductImage)
                ProductImageLoader.load(
                    imageView = ivCartProductImage,
                    rawUrl = product?.imageUrl,
                    fallbackResId = R.drawable.img_product_pp_cart,
                    scope = viewLifecycleOwner.lifecycleScope
                )

                v.findViewById<TextView>(R.id.tvSupplierName).text =
                    (product?.suppliers?.users?.fullName?.takeIf { it.isNotBlank() } ?: "SUPPLIER").uppercase()
                v.findViewById<TextView>(R.id.tvProductName).text = product?.name ?: "Produk"
                v.findViewById<TextView>(R.id.tvPrice).text =
                    FormatUtils.formatRupiah(product?.price ?: 0.0)
                v.findViewById<TextView>(R.id.tvUnit).text = "/$unit"
                v.findViewById<TextView>(R.id.tvQuantity).text = "${item.quantity} $unit"

                v.findViewById<View>(R.id.btnMinus).setOnClickListener {
                    if (item.quantity > 1) {
                        updateItemQuantity(item, item.quantity - 1)
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Minimal 1. Gunakan ikon hapus untuk menghapus item.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                v.findViewById<View>(R.id.btnPlus).setOnClickListener {
                    updateItemQuantity(item, item.quantity + 1)
                }

                v.findViewById<ImageButton>(R.id.btnDeleteItem).setOnClickListener {
                    deleteCartItem(item)
                }
            }

            override fun getItemCount(): Int = cartItems.size
        }
        rvCartItems.adapter = adapter

        btnCheckout.setOnClickListener {
            if (cartItems.isEmpty() || selectedIds.isEmpty()) {
                Toast.makeText(
                    requireContext(),
                    "Pilih minimal 1 produk untuk checkout",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            performCheckout()
        }

        loadCart()
    }

    private fun loadCart() {
        tvEmptyCart.text = "Memuat keranjang..."
        tvEmptyCart.visibility = View.VISIBLE
        rvCartItems.visibility = View.GONE

        viewLifecycleOwner.lifecycleScope.launch {
            val result = cartRepository.getCart()
            result.onSuccess { response ->
                val items = response.data?.items.orEmpty()
                cartItems.clear()
                cartItems.addAll(items)
                selectedIds.clear()
                selectedIds.addAll(items.map { it.id })
                adapter.notifyDataSetChanged()
                updateCartVisibility()
                updateTotalUi()
            }.onFailure { error ->
                tvEmptyCart.text = error.message ?: "Gagal memuat keranjang"
                tvEmptyCart.visibility = View.VISIBLE
                rvCartItems.visibility = View.GONE
                tvTotalPrice.text = "Rp 0"
                Toast.makeText(
                    requireContext(),
                    error.message ?: "Gagal memuat keranjang",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun updateItemQuantity(item: CartItemDto, newQuantity: Int) {
        viewLifecycleOwner.lifecycleScope.launch {
            val result = cartRepository.updateQuantity(item.id, newQuantity)
            result.onSuccess {
                val index = cartItems.indexOfFirst { it.id == item.id }
                if (index >= 0) {
                    cartItems[index] = cartItems[index].copy(quantity = newQuantity)
                    adapter.notifyItemChanged(index)
                    updateTotalUi()
                }
            }.onFailure { error ->
                Toast.makeText(
                    requireContext(),
                    error.message ?: "Gagal memperbarui jumlah",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun deleteCartItem(item: CartItemDto) {
        viewLifecycleOwner.lifecycleScope.launch {
            val result = cartRepository.deleteItem(item.id)
            result.onSuccess { response ->
                cartItems.removeAll { it.id == item.id }
                selectedIds.remove(item.id)
                adapter.notifyDataSetChanged()
                updateCartVisibility()
                updateTotalUi()
                Toast.makeText(
                    requireContext(),
                    response.message.ifBlank { "Item berhasil dihapus" },
                    Toast.LENGTH_SHORT
                ).show()
            }.onFailure { error ->
                Toast.makeText(
                    requireContext(),
                    error.message ?: "Gagal menghapus item",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun performCheckout() {
        btnCheckout.isEnabled = false
        btnCheckout.alpha = 0.7f
        viewLifecycleOwner.lifecycleScope.launch {
            val result = cartRepository.checkout()
            btnCheckout.isEnabled = true
            btnCheckout.alpha = 1.0f
            result.onSuccess { response ->
                cartItems.clear()
                selectedIds.clear()
                adapter.notifyDataSetChanged()
                updateCartVisibility()
                updateTotalUi()
                Toast.makeText(
                    requireContext(),
                    response.message.ifBlank { "Checkout berhasil diproses!" },
                    Toast.LENGTH_LONG
                ).show()
            }.onFailure { error ->
                Toast.makeText(
                    requireContext(),
                    error.message ?: "Gagal melakukan checkout",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun updateCartVisibility() {
        if (cartItems.isEmpty()) {
            tvEmptyCart.text = "Keranjang belanja masih kosong"
            tvEmptyCart.visibility = View.VISIBLE
            rvCartItems.visibility = View.GONE
        } else {
            tvEmptyCart.visibility = View.GONE
            rvCartItems.visibility = View.VISIBLE
        }
    }

    private fun updateTotalUi() {
        val total = cartItems
            .filter { selectedIds.contains(it.id) }
            .sumOf { (it.products?.price ?: 0.0) * it.quantity }
        tvTotalPrice.text = FormatUtils.formatRupiah(total)
    }
}
