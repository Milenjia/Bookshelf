package com.example.bookshelf

import android.app.AlertDialog
import android.database.Cursor
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    // 1. Declare all our UI elements and the Database
    lateinit var db: DatabaseHelper
    lateinit var etTitle: EditText
    lateinit var etAuthor: EditText
    lateinit var etYear: EditText
    lateinit var cbAvailable: CheckBox
    lateinit var etSearch: EditText
    lateinit var tvCount: TextView
    lateinit var listView: ListView
    lateinit var btnAdd: Button
    lateinit var btnUpdate: Button

    var currentSelectedId = -1 // Keeps track of which book we clicked in the list

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 2. Connect our variables to the actual items on the screen using their IDs
        db = DatabaseHelper(this)
        etTitle = findViewById(R.id.etTitle)
        etAuthor = findViewById(R.id.etAuthor)
        etYear = findViewById(R.id.etYear)
        cbAvailable = findViewById(R.id.cbAvailable)
        etSearch = findViewById(R.id.etSearch)
        tvCount = findViewById(R.id.tvCount)
        listView = findViewById(R.id.listView)
        btnAdd = findViewById(R.id.btnAdd)
        btnUpdate = findViewById(R.id.btnUpdate)

        // 3. Load data initially so the list isn't empty
        refreshList()

        // 4. Add Button Logic
        btnAdd.setOnClickListener {
            if (validateInputs()) {
                val title = etTitle.text.toString()
                val author = etAuthor.text.toString()
                val year = etYear.text.toString().toInt()
                val available = cbAvailable.isChecked

                // Save to database
                db.addBook(title, author, year, available)
                Toast.makeText(this, "Book Added!", Toast.LENGTH_SHORT).show()
                clearInputs()
                refreshList() // Reload the list to show the new book
            }
        }

        // 5. Update Button Logic
        btnUpdate.setOnClickListener {
            if (currentSelectedId == -1) {
                Toast.makeText(this, "Click a book from the list first to update it", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (validateInputs()) {
                val title = etTitle.text.toString()
                val author = etAuthor.text.toString()
                val year = etYear.text.toString().toInt()
                val available = cbAvailable.isChecked

                // Update the database
                db.updateBook(currentSelectedId, title, author, year, available)
                Toast.makeText(this, "Book Updated!", Toast.LENGTH_SHORT).show()
                clearInputs()
                refreshList()
                currentSelectedId = -1 // Reset selection
            }
        }

        // 6. Search Logic (Updates the list as you type)
        etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {
                refreshList(s.toString())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // 7. Click a List Item (Fills the text boxes with that book's info)
        listView.setOnItemClickListener { parent, view, position, id ->
            val cursor = parent.getItemAtPosition(position) as Cursor

            // Find the column numbers for our data
            val idIndex = cursor.getColumnIndex(DatabaseHelper.COL_ID)
            val titleIndex = cursor.getColumnIndex(DatabaseHelper.COL_TITLE)
            val authorIndex = cursor.getColumnIndex(DatabaseHelper.COL_AUTHOR)
            val yearIndex = cursor.getColumnIndex(DatabaseHelper.COL_YEAR)
            val availIndex = cursor.getColumnIndex(DatabaseHelper.COL_AVAILABLE)

            // Grab the data and put it in the boxes
            currentSelectedId = cursor.getInt(idIndex)
            etTitle.setText(cursor.getString(titleIndex))
            etAuthor.setText(cursor.getString(authorIndex))
            etYear.setText(cursor.getInt(yearIndex).toString())
            cbAvailable.isChecked = cursor.getInt(availIndex) == 1
        }

        // 8. Long Click for Delete (Safe Delete)
        listView.setOnItemLongClickListener { parent, view, position, id ->
            val cursor = parent.getItemAtPosition(position) as Cursor
            val idIndex = cursor.getColumnIndex(DatabaseHelper.COL_ID)
            val titleIndex = cursor.getColumnIndex(DatabaseHelper.COL_TITLE)

            val bookId = cursor.getInt(idIndex)
            val bookTitle = cursor.getString(titleIndex)

            // Show the "Are you sure?" popup
            showDeleteDialog(bookId, bookTitle)
            true
        }
    }

    // --- Helper Functions Below ---

    // Function to reload the list and update the book count
    fun refreshList(search: String = "") {
        val cursor = db.getAllBooks(search)
        val adapter = SimpleCursorAdapter(
            this,
            android.R.layout.simple_list_item_2, // A built-in Android layout for lists
            cursor,
            arrayOf(DatabaseHelper.COL_TITLE, DatabaseHelper.COL_AUTHOR), // The data to show
            intArrayOf(android.R.id.text1, android.R.id.text2), // Where to put the data
            0
        )
        listView.adapter = adapter
        tvCount.text = "Total Books: ${db.getBookCount()}"
    }

    // Function to check the input rules from the whiteboard
    fun validateInputs(): Boolean {
        if (etTitle.text.isEmpty() || etAuthor.text.isEmpty() || etYear.text.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return false
        }

        val year = etYear.text.toString().toInt()
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)

        if (year > currentYear) {
            Toast.makeText(this, "Year cannot be in the future", Toast.LENGTH_SHORT).show()
            return false
        }
        if (year < 1000) {
            Toast.makeText(this, "Year must be 1000 or later", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    // Function to empty the text boxes after adding/updating
    fun clearInputs() {
        etTitle.text.clear()
        etAuthor.text.clear()
        etYear.text.clear()
        cbAvailable.isChecked = false
    }

    // Function to show the popup before deleting
    fun showDeleteDialog(id: Int, title: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Delete Book")
        builder.setMessage("Are you sure you want to delete '$title'?")

        builder.setPositiveButton("Yes") { dialog, _ ->
            db.deleteBook(id)
            clearInputs()
            refreshList()
            Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        builder.setNegativeButton("No") { dialog, _ ->
            dialog.dismiss()
        }

        builder.show()
    }
}