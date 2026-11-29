package com.example.myapp009amynotehub.data

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    // CREATE - Vloží novou poznámku do databáze
    @Insert
    suspend fun insert(note: Note)

    // READ - Načte všechny poznámky a vrátí je jako Flow, které umožňuje pozorování změn
    @Query("SELECT * FROM note_table ORDER BY id DESC")
    fun getAllNotes(): Flow<List<Note>>

    // SEARCH + FILTR - hledá v titulku nebo obsahu a zároveň filtruje podle kategorie a štítku
    // (prázdná kategorie / štítek = bez filtru)
    @Query("""
        SELECT *
        FROM note_table
        WHERE (title LIKE '%' || :search || '%' OR content LIKE '%' || :search || '%')
          AND (:category = '' OR category = :category)
          AND (:tag = '' OR tag = :tag)
        ORDER BY id DESC
    """)
    fun filterNotes(search: String, category: String, tag: String): Flow<List<Note>>

    // Všechny použité štítky (bez duplicit) – pro Spinner s filtrem
    @Query("SELECT DISTINCT tag FROM note_table WHERE tag != '' ORDER BY tag")
    fun getAllTags(): Flow<List<String>>

    // UPDATE - Aktualizuje existující poznámku
    @Update
    suspend fun update(note: Note)

    // DELETE - Smaže poznámku
    @Delete
    suspend fun delete(note: Note)

}
