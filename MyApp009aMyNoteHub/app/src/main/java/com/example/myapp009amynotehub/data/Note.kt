package com.example.myapp009amynotehub.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Kategorie pro Spinner (přidání i editace poznámky) – tyto hodnoty se ukládají do DB.
// Přeložené popisky jsou v res/values*/strings.xml (pole note_categories, stejné pořadí).
val NOTE_CATEGORIES = listOf("General", "Škola", "Práce", "Osobní")

// Datum vytvoření ve tvaru 19.11.2026 11:30
fun formatDate(millis: Long): String =
    SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(millis))

@Entity(tableName = "note_table")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,  // ID poznámky, automaticky generované
    val title: String, // Název poznámky
    val content: String, // Obsah poznámky

    // nový atribut 1 — timestamp
    val createdAt: Long = System.currentTimeMillis(),

    // nový atribut 2 — kategorie
    val category: String = "General",

    // nový atribut 3 — štítek (tag), prázdný = bez štítku
    val tag: String = ""
)
