package com.kittiwuht.productmanagement

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class ProductDloHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ProductManagement.db"
        private const val DATABASE_VERSION = 1

        // ชื่อตารางและคอลัมน์
        private const val TABLE_PRODUCTS = "products"
        private const val COLUMN_ID = "id"
        private const val COLUMN_NAME = "name"
        private const val COLUMN_DESCRIPTION = "description"
        private const val COLUMN_PRICE = "price"
        private const val COLUMN_QUANTITY = "quantity"
        private const val COLUMN_IMAGE_PATH = "image_path"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTableQuery = """
            CREATE TABLE $TABLE_PRODUCTS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NAME TEXT NOT NULL,
                $COLUMN_DESCRIPTION TEXT,
                $COLUMN_PRICE REAL NOT NULL,
                $COLUMN_QUANTITY INTEGER NOT NULL,
                $COLUMN_IMAGE_PATH TEXT
            )
        """.trimIndent()
        db?.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTS")
        onCreate(db)
    }

    // เพิ่มสินค้า
    fun addProduct(product: Product): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, product.name)
            put(COLUMN_DESCRIPTION, product.description)
            put(COLUMN_PRICE, product.price)
            put(COLUMN_QUANTITY, product.quantity)
            put(COLUMN_IMAGE_PATH, product.imagePath)
        }
        val result = db.insert(TABLE_PRODUCTS, null, values)
        db.close()
        return result
    }

    // อัพเดทสินค้า
    fun updateProduct(product: Product): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, product.name)
            put(COLUMN_DESCRIPTION, product.description)
            put(COLUMN_PRICE, product.price)
            put(COLUMN_QUANTITY, product.quantity)
            put(COLUMN_IMAGE_PATH, product.imagePath)
        }
        val result = db.update(
            TABLE_PRODUCTS,
            values,
            "$COLUMN_ID = ?",
            arrayOf(product.id.toString())
        )
        db.close()
        return result
    }

    // ลบสินค้า
    fun deleteProduct(productId: Int): Int {
        val db = writableDatabase
        val result = db.delete(
            TABLE_PRODUCTS,
            "$COLUMN_ID = ?",
            arrayOf(productId.toString())
        )
        db.close()
        return result
    }

    // ดึงข้อมูลสินค้าทั้งหมด
    fun getAllProducts(): List<Product> {
        val productList = mutableListOf<Product>()
        val db = readableDatabase
        val cursor: Cursor? = db.query(
            TABLE_PRODUCTS,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_ID DESC"
        )

        cursor?.use {
            if (it.moveToFirst()) {
                do {
                    val product = Product(
                        id = it.getInt(it.getColumnIndexOrThrow(COLUMN_ID)),
                        name = it.getString(it.getColumnIndexOrThrow(COLUMN_NAME)),
                        description = it.getString(it.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                        price = it.getDouble(it.getColumnIndexOrThrow(COLUMN_PRICE)),
                        quantity = it.getInt(it.getColumnIndexOrThrow(COLUMN_QUANTITY)),
                        imagePath = it.getString(it.getColumnIndexOrThrow(COLUMN_IMAGE_PATH))
                    )
                    productList.add(product)
                } while (it.moveToNext())
            }
        }
        db.close()
        return productList
    }

    // ดึงข้อมูลสินค้าตาม ID
    fun getProductById(productId: Int): Product? {
        val db = readableDatabase
        val cursor: Cursor? = db.query(
            TABLE_PRODUCTS,
            null,
            "$COLUMN_ID = ?",
            arrayOf(productId.toString()),
            null,
            null,
            null
        )

        var product: Product? = null
        cursor?.use {
            if (it.moveToFirst()) {
                product = Product(
                    id = it.getInt(it.getColumnIndexOrThrow(COLUMN_ID)),
                    name = it.getString(it.getColumnIndexOrThrow(COLUMN_NAME)),
                    description = it.getString(it.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                    price = it.getDouble(it.getColumnIndexOrThrow(COLUMN_PRICE)),
                    quantity = it.getInt(it.getColumnIndexOrThrow(COLUMN_QUANTITY)),
                    imagePath = it.getString(it.getColumnIndexOrThrow(COLUMN_IMAGE_PATH))
                )
            }
        }
        db.close()
        return product
    }

    // ค้นหาสินค้า
    fun searchProducts(query: String): List<Product> {
        val productList = mutableListOf<Product>()
        val db = readableDatabase
        val cursor: Cursor? = db.query(
            TABLE_PRODUCTS,
            null,
            "$COLUMN_NAME LIKE ? OR $COLUMN_DESCRIPTION LIKE ?",
            arrayOf("%$query%", "%$query%"),
            null,
            null,
            "$COLUMN_ID DESC"
        )

        cursor?.use {
            if (it.moveToFirst()) {
                do {
                    val product = Product(
                        id = it.getInt(it.getColumnIndexOrThrow(COLUMN_ID)),
                        name = it.getString(it.getColumnIndexOrThrow(COLUMN_NAME)),
                        description = it.getString(it.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                        price = it.getDouble(it.getColumnIndexOrThrow(COLUMN_PRICE)),
                        quantity = it.getInt(it.getColumnIndexOrThrow(COLUMN_QUANTITY)),
                        imagePath = it.getString(it.getColumnIndexOrThrow(COLUMN_IMAGE_PATH))
                    )
                    productList.add(product)
                } while (it.moveToNext())
            }
        }
        db.close()
        return productList
    }
}