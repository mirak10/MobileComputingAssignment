package com.example.assignment1

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface NotesDao {
    @Insert
    suspend fun insertNote(note: Note)

@Query("SELECT * FROM notes")
suspend fun getAllNotes(): List<Note>

@Query("SELECT DISTINCT category FROM notes")
suspend fun getDistinctCategories(): List<String>

@Query("SELECT * FROM notes WHERE category = :category")
suspend fun getNotesByCategory(category: String): List<Note>





}