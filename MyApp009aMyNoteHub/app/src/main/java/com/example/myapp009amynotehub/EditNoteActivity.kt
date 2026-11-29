package com.example.myapp009amynotehub

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.myapp009amynotehub.data.NOTE_CATEGORIES
import com.example.myapp009amynotehub.data.Note
import com.example.myapp009amynotehub.data.NoteDao
import com.example.myapp009amynotehub.data.NoteHubDatabaseInstance
import com.example.myapp009amynotehub.databinding.ActivityEditNoteBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class EditNoteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditNoteBinding
    private lateinit var noteDao: NoteDao
    private var noteId: Int = -1
    private var originalNote: Note? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityEditNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // padding 16dp z layoutu se přičte k okrajům systémových lišt
        val padding = binding.root.paddingLeft
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left + padding, systemBars.top + padding,
                systemBars.right + padding, systemBars.bottom + padding
            )
            insets
        }

        noteDao = NoteHubDatabaseInstance.getDatabase(this).noteDao()

        // Získáme ID poznámky z Intentu
        noteId = intent.getIntExtra("note_id", -1)

        // 15.2: Zobrazení ID poznámky
        binding.tvNoteId.text = getString(R.string.note_id, noteId)

        // Kategorie (Spinner) – stejný seznam jako při přidání (přeložené popisky)
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            resources.getStringArray(R.array.note_categories)
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerEditCategory.adapter = adapter

        // Načteme poznámku z DB
        lifecycleScope.launch {
            noteDao.getAllNotes().collect { notes ->
                val note = notes.find { it.id == noteId }
                if (note != null) {
                    originalNote = note
                    binding.etEditTitle.setText(note.title)
                    binding.etEditContent.setText(note.content)
                    binding.spinnerEditCategory.setSelection(
                        NOTE_CATEGORIES.indexOf(note.category).coerceAtLeast(0)
                    )
                    binding.etEditTag.setText(note.tag)
                }
            }
        }

        // Kliknutí na Uložit
        binding.btnSaveChanges.setOnClickListener {
            val note = originalNote ?: return@setOnClickListener
            val updatedTitle = binding.etEditTitle.text.toString()
            val updatedContent = binding.etEditContent.text.toString()
            val updatedCategory = NOTE_CATEGORIES[binding.spinnerEditCategory.selectedItemPosition]
            val updatedTag = binding.etEditTag.text.toString().trim()

            // copy() zachová ostatní atributy (hlavně createdAt), změní jen to, co upravujeme
            val updatedNote = note.copy(
                title = updatedTitle,
                content = updatedContent,
                category = updatedCategory,
                tag = updatedTag
            )

            lifecycleScope.launch(Dispatchers.IO) {
                noteDao.update(updatedNote)
                finish()
            }
        }

    }
}
