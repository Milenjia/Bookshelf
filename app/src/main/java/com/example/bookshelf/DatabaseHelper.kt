package com.example.bookshelf

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues
import android.database.Cursor

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "Library.db"
        const val DATABASE_VERSION = 1
        const val TABLE_NAME = "books"
        const val COL_ID = "_id"
        const val COL_TITLE = "title"
        const val COL_AUTHOR = "author"
        const val COL_YEAR = "year_published"
        const val COL_AVAILABLE = "available"
    }

    // This runs the first time the app is opened. It creates the table.
    override fun onCreate(db: SQLiteDatabase?) {
        val createTableQuery = "CREATE TABLE $TABLE_NAME (" +
                "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_TITLE TEXT, " +
                "$COL_AUTHOR TEXT, " +
                "$COL_YEAR INTEGER, " +
                "$COL_AVAILABLE INTEGER)"
        db?.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    // Function to Add a Book
    fun addBook(title: String, author: String, year: Int, available: Boolean): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_TITLE, title)
        values.put(COL_AUTHOR, author)
        values.put(COL_YEAR, year)
        values.put(COL_AVAILABLE, if (available) 1 else 0)

        val id = db.insert(TABLE_NAME, null, values)
        db.close()
        return id
    }

    // Function to Get All Books (or Search)
    fun getAllBooks(searchQuery: String = ""): Cursor {
        val db = this.readableDatabase
        // If search is empty, return all. If not, search by title.
        val query = if (searchQuery.isEmpty()) {
            "SELECT * FROM $TABLE_NAME"
        } else {
            "SELECT * FROM $TABLE_NAME WHERE $COL_TITLE LIKE '%$searchQuery%'"
        }
        return db.rawQuery(query, null)
    }

    // Function to Update
    fun updateBook(id: Int, title: String, author: String, year: Int, available: Boolean): Int {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_TITLE, title)
        values.put(COL_AUTHOR, author)
        values.put(COL_YEAR, year)
        values.put(COL_AVAILABLE, if (available) 1 else 0)

        return db.update(TABLE_NAME, values, "$COL_ID=?", arrayOf(id.toString()))
    }

    // Function to Delete
    fun deleteBook(id: Int) {
        val db = this.writableDatabase
        db.delete(TABLE_NAME, "$COL_ID=?", arrayOf(id.toString()))
        db.close()
    }

    // Function to get total count
    fun getBookCount(): Int {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME", null)
        val count = cursor.count
        cursor.close()
        return count
    }
}
