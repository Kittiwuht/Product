package com.kittiwuht.productmanagement

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.NumberFormat
import java.util.Locale

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var imageViewProduct: ImageView
    private lateinit var textViewName: TextView
    private lateinit var textViewDescription: TextView
    private lateinit var textViewPrice: TextView
    private lateinit var textViewQuantity: TextView
    private lateinit var buttonEdit: Button
    private lateinit var buttonDelete: Button
    private lateinit var dbHelper: ProductDloHelper

    private var productId: Int = -1
    private var currentProduct: Product? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_product_detail)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()

        // รับ product ID จาก Intent
        productId = intent.getIntExtra("PRODUCT_ID", -1)

        if (productId == -1) {
            Toast.makeText(this, "ไม่พบข้อมูลสินค้า", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadProductDetail()

        // ตั้งค่า Click Listeners
        buttonEdit.setOnClickListener {
            editProduct()
        }

        buttonDelete.setOnClickListener {
            showDeleteConfirmDialog()
        }

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "รายละเอียดสินค้า"
    }

    private fun initViews() {
        imageViewProduct = findViewById(R.id.imageViewProductDetail)
        textViewName = findViewById(R.id.textViewNameDetail)
        textViewDescription = findViewById(R.id.textViewDescriptionDetail)
        textViewPrice = findViewById(R.id.textViewPriceDetail)
        textViewQuantity = findViewById(R.id.textViewQuantityDetail)
        buttonEdit = findViewById(R.id.buttonEditProduct)
        buttonDelete = findViewById(R.id.buttonDeleteProduct)
        dbHelper = ProductDloHelper(this)
    }

    private fun loadProductDetail() {
        currentProduct = dbHelper.getProductById(productId)

        currentProduct?.let { product ->
            // แสดงชื่อสินค้า
            textViewName.text = product.name

            // แสดงรายละเอียด
            textViewDescription.text = if (product.description.isNullOrEmpty()) {
                "ไม่มีรายละเอียด"
            } else {
                product.description
            }

            // แสดงราคาในรูปแบบสกุลเงินไทย
            val currencyFormat = NumberFormat.getCurrencyInstance(Locale("th", "TH"))
            textViewPrice.text = "ราคา: ${currencyFormat.format(product.price)}"

            // แสดงจำนวน
            textViewQuantity.text = "จำนวนคงเหลือ: ${product.quantity} ชิ้น"

            // แสดงรูปภาพ
            if (!product.imagePath.isNullOrEmpty()) {
                try {
                    imageViewProduct.setImageURI(Uri.parse(product.imagePath))
                } catch (e: Exception) {
                    imageViewProduct.setImageResource(R.drawable.ic_image_placeholder)
                    e.printStackTrace()
                }
            } else {
                imageViewProduct.setImageResource(R.drawable.ic_image_placeholder)
            }
        } ?: run {
            Toast.makeText(this, "ไม่พบข้อมูลสินค้า", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun editProduct() {
        val intent = Intent(this, AddEditProductActivity::class.java)
        intent.putExtra("PRODUCT_ID", productId)
        startActivity(intent)
    }

    private fun showDeleteConfirmDialog() {
        currentProduct?.let { product ->
            AlertDialog.Builder(this)
                .setTitle("ยืนยันการลบ")
                .setMessage("คุณต้องการลบสินค้า \"${product.name}\" ใช่หรือไม่?")
                .setPositiveButton("ลบ") { _, _ ->
                    deleteProduct()
                }
                .setNegativeButton("ยกเลิก", null)
                .show()
        }
    }

    private fun deleteProduct() {
        val result = dbHelper.deleteProduct(productId)
        if (result > 0) {
            Toast.makeText(this, "ลบสินค้าสำเร็จ", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "ลบสินค้าไม่สำเร็จ", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        // โหลดข้อมูลใหม่เมื่อกลับมาที่หน้านี้ (กรณีแก้ไขสินค้า)
        if (productId != -1) {
            loadProductDetail()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}