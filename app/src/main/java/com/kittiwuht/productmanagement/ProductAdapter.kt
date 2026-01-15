package com.kittiwuht.productmanagement

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class ProductAdapter(
    private var products: List<Product>,
    private val onEditClick: (Product) -> Unit,
    private val onDeleteClick: (Product) -> Unit,
    private val onItemClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    inner class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.imageViewProduct)
        val textViewName: TextView = itemView.findViewById(R.id.textViewName)
        val textViewPrice: TextView = itemView.findViewById(R.id.textViewPrice)
        val textViewQuantity: TextView = itemView.findViewById(R.id.textViewQuantity)
        val buttonEdit: Button = itemView.findViewById(R.id.buttonEdit)
        val buttonDelete: Button = itemView.findViewById(R.id.buttonDelete)

        fun bind(product: Product) {
            textViewName.text = product.name

            // จัดรูปแบบราคาเป็นสกุลเงินไทย
            val currencyFormat = NumberFormat.getCurrencyInstance(Locale("th", "TH"))
            textViewPrice.text = "ราคา: ${currencyFormat.format(product.price)}"

            textViewQuantity.text = "จำนวน: ${product.quantity} ชิ้น"

            // แสดงรูปภาพ
            if (!product.imagePath.isNullOrEmpty()) {
                try {
                    imageView.setImageURI(Uri.parse(product.imagePath))
                } catch (e: Exception) {
                    imageView.setImageResource(R.drawable.ic_image_placeholder)
                    e.printStackTrace()
                }
            } else {
                imageView.setImageResource(R.drawable.ic_image_placeholder)
            }

            // ตั้งค่า Click Listeners
            itemView.setOnClickListener {
                onItemClick(product)
            }

            buttonEdit.setOnClickListener {
                onEditClick(product)
            }

            buttonDelete.setOnClickListener {
                onDeleteClick(product)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount(): Int = products.size

    fun updateProducts(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }
}