package com.example.myapp009amynotehub

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.SearchView
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapp009amynotehub.data.NOTE_CATEGORIES
import com.example.myapp009amynotehub.data.Note
import com.example.myapp009amynotehub.data.NoteDao
import com.example.myapp009amynotehub.data.NoteHubDatabaseInstance
import com.example.myapp009amynotehub.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var noteDao: NoteDao
    private lateinit var adapter: NoteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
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

        // Po kliknutí na FAB otevře AddNoteActivity
        binding.fabAddNote.setOnClickListener {
            val intent = Intent(this, AddNoteActivity::class.java)
            startActivity(intent)
        }

        // DAO
        noteDao = NoteHubDatabaseInstance.getDatabase(applicationContext).noteDao()

        // Adapter s callbacky
        adapter = NoteAdapter(
            onEditClick = { note ->
                // Otevře EditNoteActivity a pošle jí ID poznámky
                val intent = Intent(this, EditNoteActivity::class.java)
                intent.putExtra("note_id", note.id)
                startActivity(intent)
            },
            onDeleteClick = { note ->
                // 15.1: před smazáním se zeptáme (dialog běží na hlavním vlákně)
                AlertDialog.Builder(this)
                    .setMessage(R.string.delete_confirm)
                    .setPositiveButton(R.string.yes) { _, _ -> deleteNote(note) }
                    .setNegativeButton(R.string.no, null)
                    .show()
            }
        )

        // RecyclerView
        binding.recyclerViewNotes.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewNotes.adapter = adapter

        // --- Vyhledávání v poznámkách ---
        // value pro vyhledávání
        val searchQuery = MutableStateFlow("")

        // Listener SearchView: změna textu → změní hodnotu Flow
        binding.searchViewNotes.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                searchQuery.value = newText ?: ""
                return true
            }
        })

        // --- Filtrování podle kategorie a štítku ---
        // prázdný řetězec = bez filtru
        val categoryFilter = MutableStateFlow("")
        val tagFilter = MutableStateFlow("")

        // Spinner s kategoriemi: první položka = všechny kategorie
        val categoryItems = listOf(getString(R.string.filter_all_categories)) +
                resources.getStringArray(R.array.note_categories)
        binding.spinnerFilterCategory.adapter = createSpinnerAdapter(categoryItems)
        binding.spinnerFilterCategory.onItemSelected { position ->
            categoryFilter.value = if (position == 0) "" else NOTE_CATEGORIES[position - 1]
        }

        // Spinner se štítky: seznam se plní z DB (štítky, které jsou u poznámek použité)
        val tagItems = mutableListOf(getString(R.string.filter_all_tags))
        val tagAdapter = createSpinnerAdapter(tagItems)
        binding.spinnerFilterTag.adapter = tagAdapter
        binding.spinnerFilterTag.onItemSelected { position ->
            tagFilter.value = if (position == 0) "" else tagItems[position]
        }

        lifecycleScope.launch {
            noteDao.getAllTags().collect { tags ->
                tagItems.subList(1, tagItems.size).clear()
                tagItems.addAll(tags)
                tagAdapter.notifyDataSetChanged()

                // vybraný štítek zůstane vybraný; když už neexistuje, filtr se zruší
                val index = tagItems.indexOf(tagFilter.value)
                binding.spinnerFilterTag.setSelection(if (index > 0) index else 0)
                if (index <= 0) tagFilter.value = ""
            }
        }

        // Flow – jeden společný collector, který reaguje na změnu textu, filtrů i na změny v DB.
        lifecycleScope.launch {
            combine(searchQuery, categoryFilter, tagFilter) { text, category, tag ->
                Triple(text, category, tag)
            }.collectLatest { (text, category, tag) ->
                noteDao.filterNotes(text, category, tag).collectLatest { notes ->
                    adapter.submitList(notes)
                }
            }
        }
    }

    // ArrayAdapter pro Spinner (stejně jako u kategorií v AddNoteActivity)
    private fun createSpinnerAdapter(items: List<String>): ArrayAdapter<String> {
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        return spinnerAdapter
    }

    // Zkrácený zápis listeneru pro výběr položky ve Spinneru
    private fun Spinner.onItemSelected(action: (Int) -> Unit) {
        onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                action(position)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun deleteNote(note: Note) {
        // spustí se asynchronní úkol na vlákně určeném pro práci s databází
        // a ukončí se automaticky, když se aktivita zničí
        lifecycleScope.launch(Dispatchers.IO) {
            noteDao.delete(note)
        }
    }
}
