package com.example.assignment1

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var noteTitle: EditText
    private lateinit var noteContent: EditText
    private lateinit var noteCategory: EditText
    private lateinit var btnSave: Button
    private lateinit var btnFilter: Button
    private lateinit var btnShow: Button
    private lateinit var spinner: Spinner
    private lateinit var recyclerView: RecyclerView

    private lateinit var db: NotesDatabase
    private lateinit var notesAdapter: NotesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        db = NotesDatabase.getInstance(this)

        noteTitle = findViewById(R.id.titleText)
        noteContent = findViewById(R.id.contentText)
        noteCategory = findViewById(R.id.categoryText)
        btnSave = findViewById(R.id.save_btn)
        btnFilter = findViewById(R.id.filter_btn)
        btnShow = findViewById(R.id.show_btn)
        spinner = findViewById(R.id.spinner)
        recyclerView = findViewById(R.id.recyclerView)

        notesAdapter = NotesAdapter(emptyList())
        recyclerView.adapter = notesAdapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        loadAllNotes()
        loadCategoriesIntoSpinner()

        btnSave.setOnClickListener {
            val title = noteTitle.text.toString()
            val content = noteContent.text.toString()
            val category = noteCategory.text.toString()

            if (title.isNotEmpty() && content.isNotEmpty() && category.isNotEmpty()) {
                lifecycleScope.launch(Dispatchers.IO) {
                    db.notesDao()
                        .insertNote(Note(title = title, content = content, category = category))

                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "Note Saved", Toast.LENGTH_SHORT).show()
                        noteTitle.text.clear()
                        noteContent.text.clear()
                        noteCategory.text.clear()
                        loadAllNotes()
                        loadCategoriesIntoSpinner()
                    }
                }
            } else {
                Toast.makeText(this@MainActivity, "Please enter all fields", Toast.LENGTH_SHORT).show()
            }
        }

        btnFilter.setOnClickListener {
            val selectedCategory = spinner.selectedItem as? String

            if (selectedCategory != null && selectedCategory != "All Categories") {
                lifecycleScope.launch(Dispatchers.IO) {
                    val filteredNotes = db.notesDao().getNotesByCategory(selectedCategory)

                    withContext(Dispatchers.Main) {
                        updateRecyclerView(filteredNotes)
                    }
                }
            } else {
                loadAllNotes()
            }
        }

        btnShow.setOnClickListener {
            loadAllNotes()
            spinner.setSelection(0)
        }
    }

    private fun loadAllNotes() {
        lifecycleScope.launch(Dispatchers.IO) {
            val allNotes = db.notesDao().getAllNotes()
            withContext(Dispatchers.Main) {
                updateRecyclerView(allNotes)
            }
        }
    }

    private fun updateRecyclerView(notes: List<Note>) {
        notesAdapter.updateList(notes)
        if (notes.isEmpty()) {
            Toast.makeText(this, "No notes found for this filter.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadCategoriesIntoSpinner() {
        lifecycleScope.launch(Dispatchers.IO) {
            val distinctCategories = db.notesDao().getDistinctCategories().toMutableList()

            distinctCategories.add(0, "All Categories")

            withContext(Dispatchers.Main) {
                val adapter = ArrayAdapter(
                    this@MainActivity,
                    android.R.layout.simple_spinner_dropdown_item,
                    distinctCategories
                )
                spinner.adapter = adapter
            }
        }
    }
}

