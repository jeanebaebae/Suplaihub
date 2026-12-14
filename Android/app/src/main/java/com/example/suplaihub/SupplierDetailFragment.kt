package com.example.suplaihub

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SupplierDetailFragment : Fragment(R.layout.fragment_supplier_detail) {

    private data class SupplierProductUi(
        val tag: String,
        val tagColorHex: String,
        val name: String,
        val price: String,
        val stock: String,
        val imageRes: Int
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        val catalog = listOf(
            SupplierProductUi(
                tag = "PP GRADE A",
                tagColorHex = "#750608",
                name = "Biji Plastik PP\nHomopolymer",
                price = "Rp 18.500",
                stock = "Stok 12 Ton",
                imageRes = R.drawable.img_product_pp_detail
            ),
            SupplierProductUi(
                tag = "HDPE VIRGIN",
                tagColorHex = "#750608",
                name = "Resin HDPE Blow Grade",
                price = "Rp 21.000",
                stock = "Stok 8 Ton",
                imageRes = R.drawable.img_product_hdpe_detail
            ),
            SupplierProductUi(
                tag = "ADDITIVE & COLOR",
                tagColorHex = "#750608",
                name = "Masterbatch Warna Putih\n(TiO2)",
                price = "Rp 32.000",
                stock = "Stok 5 Ton",
                imageRes = R.drawable.img_product_masterbatch_detail
            ),
            SupplierProductUi(
                tag = "ECO RECYCLED",
                tagColorHex = "#059669",
                name = "Biji Plastik Daur Ulang\nPET Flakes",
                price = "Rp 14.500",
                stock = "Stok 25 Ton",
                imageRes = R.drawable.img_product_pet_detail
            )
        )

        val rv = view.findViewById<RecyclerView>(R.id.rvSupplierProducts)
        rv.layoutManager = GridLayoutManager(requireContext(), 2)
        rv.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_supplier_product_card, parent, false)
                return object : RecyclerView.ViewHolder(itemView) {}
            }

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val item = catalog[position]
                val v = holder.itemView
                v.findViewById<ImageView>(R.id.ivProductImage).setImageResource(item.imageRes)
                v.findViewById<TextView>(R.id.tvCategoryTag).apply {
                    text = item.tag
                    setTextColor(Color.parseColor(item.tagColorHex))
                }
                v.findViewById<TextView>(R.id.tvProductName).text = item.name
                v.findViewById<TextView>(R.id.tvPrice).text = item.price
                v.findViewById<TextView>(R.id.tvStock).text = item.stock

                v.findViewById<View>(R.id.btnAddInquiry).setOnClickListener {
                    Toast.makeText(
                        requireContext(),
                        "${item.name.replace("\n", " ")} ditambahkan ke keranjang",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun getItemCount(): Int = catalog.size
        }
    }
}
