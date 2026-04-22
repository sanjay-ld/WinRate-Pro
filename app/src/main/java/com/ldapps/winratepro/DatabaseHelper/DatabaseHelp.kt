package com.ldapps.winratepro

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "winratepro.db"
        const val DATABASE_VERSION = 1

        const val TABLE_TRANSACTIONS = "transactions"
        const val COL_ID = "id"
        const val COL_TYPE = "type"
        const val COL_AMOUNT = "amount"
        const val COL_NOTE = "note"
        const val COL_TIMESTAMP = "timestamp"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_TRANSACTIONS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TYPE TEXT NOT NULL,
                $COL_AMOUNT REAL NOT NULL,
                $COL_NOTE TEXT,
                $COL_TIMESTAMP INTEGER NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TRANSACTIONS")
        onCreate(db)
    }

    fun insertTransaction(transaction: Transaction): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_TYPE, transaction.type)
            put(COL_AMOUNT, transaction.amount)
            put(COL_NOTE, transaction.note)
            put(COL_TIMESTAMP, transaction.timestamp)
        }
        return db.insert(TABLE_TRANSACTIONS, null, values)
    }

    fun deleteTransaction(id: Long) {
        val db = writableDatabase
        db.delete(TABLE_TRANSACTIONS, "$COL_ID = ?", arrayOf(id.toString()))
    }

    fun getAllTransactions(): List<Transaction> {
        val transactions = mutableListOf<Transaction>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_TRANSACTIONS, null, null, null, null, null,
            "$COL_TIMESTAMP DESC"
        )
        while (cursor.moveToNext()) {
            transactions.add(
                Transaction(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                    type = cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE)),
                    amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_AMOUNT)),
                    note = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE)),
                    timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(COL_TIMESTAMP))
                )
            )
        }
        cursor.close()
        return transactions
    }
}