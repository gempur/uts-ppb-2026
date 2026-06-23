package com.rspkt.arteri.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.rspkt.arteri.data.model.Barang

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "arteri.db"
        private const val DATABASE_VERSION = 1

        // User Table
        private const val TABLE_USER = "users"
        private const val COLUMN_USER_ID = "id"
        private const val COLUMN_USER_USERNAME = "username"
        private const val COLUMN_USER_PASSWORD = "password"

        // Barang Table
        private const val TABLE_BARANG = "barang"
        private const val COLUMN_BARANG_ID = "id"
        private const val COLUMN_BARANG_NAMA = "nama"
        private const val COLUMN_BARANG_QUANTITY = "quantity"
        private const val COLUMN_BARANG_NILAI = "nilai"
        private const val COLUMN_BARANG_KONDISI = "kondisi"
        private const val COLUMN_BARANG_MEREK = "merek"
        private const val COLUMN_BARANG_LOKASI = "lokasi"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUserTable = ("CREATE TABLE " + TABLE_USER + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USER_USERNAME + " TEXT,"
                + COLUMN_USER_PASSWORD + " TEXT" + ")")
        
        val createBarangTable = ("CREATE TABLE " + TABLE_BARANG + "("
                + COLUMN_BARANG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_BARANG_NAMA + " TEXT,"
                + COLUMN_BARANG_QUANTITY + " INTEGER,"
                + COLUMN_BARANG_NILAI + " REAL,"
                + COLUMN_BARANG_KONDISI + " TEXT,"
                + COLUMN_BARANG_MEREK + " TEXT,"
                + COLUMN_BARANG_LOKASI + " TEXT" + ")")

        db.execSQL(createUserTable)
        db.execSQL(createBarangTable)
        
        // Add a default user for testing
        val values = ContentValues().apply {
            put(COLUMN_USER_USERNAME, "admin")
            put(COLUMN_USER_PASSWORD, "admin123")
        }
        db.insert(TABLE_USER, null, values)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USER")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BARANG")
        onCreate(db)
    }

    // Insert Barang
    fun insertBarang(nama: String, quantity: Int, nilai: Double, kondisi: String, merek: String, lokasi: String): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_BARANG_NAMA, nama)
            put(COLUMN_BARANG_QUANTITY, quantity)
            put(COLUMN_BARANG_NILAI, nilai)
            put(COLUMN_BARANG_KONDISI, kondisi)
            put(COLUMN_BARANG_MEREK, merek)
            put(COLUMN_BARANG_LOKASI, lokasi)
        }
        return db.insert(TABLE_BARANG, null, values)
    }

    // Update Barang
    fun updateBarang(id: Int, nama: String, quantity: Int, nilai: Double, kondisi: String, merek: String, lokasi: String): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_BARANG_NAMA, nama)
            put(COLUMN_BARANG_QUANTITY, quantity)
            put(COLUMN_BARANG_NILAI, nilai)
            put(COLUMN_BARANG_KONDISI, kondisi)
            put(COLUMN_BARANG_MEREK, merek)
            put(COLUMN_BARANG_LOKASI, lokasi)
        }
        return db.update(TABLE_BARANG, values, "$COLUMN_BARANG_ID = ?", arrayOf(id.toString()))
    }

    fun getBarangById(id: Int): Barang? {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_BARANG,
            null,
            "$COLUMN_BARANG_ID = ?",
            arrayOf(id.toString()),
            null, null, null
        )

        var barang: Barang? = null
        if (cursor.moveToFirst()) {
            barang = Barang(
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BARANG_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BARANG_NAMA)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BARANG_QUANTITY)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_BARANG_NILAI)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BARANG_KONDISI)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BARANG_MEREK)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BARANG_LOKASI))
            )
        }
        cursor.close()
        return barang
    }

    // Check Login
    fun checkUser(username: String, password: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_USER,
            arrayOf(COLUMN_USER_ID),
            "$COLUMN_USER_USERNAME = ? AND $COLUMN_USER_PASSWORD = ?",
            arrayOf(username, password),
            null, null, null
        )
        val count = cursor.count
        cursor.close()
        return count > 0
    }

    fun getAllBarang(): List<Barang> {
        val list = mutableListOf<Barang>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_BARANG", null)

        if (cursor.moveToFirst()) {
            do {
                val barang = Barang(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BARANG_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BARANG_NAMA)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BARANG_QUANTITY)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_BARANG_NILAI)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BARANG_KONDISI)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BARANG_MEREK)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BARANG_LOKASI))
                )
                list.add(barang)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }
}
