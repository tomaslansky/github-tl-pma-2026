package com.example.myapp009amynotehub

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp009amynotehub.data.NOTE_CATEGORIES
import com.example.myapp009amynotehub.data.Note
import com.example.myapp009amynotehub.data.formatDate
import com.example.myapp009amynotehub.databinding.ItemNoteBinding

// DOPLNĚNO: callbacky pro editaci a mazání
class NoteAdapter(
    private val onEditClick: (Note) -> Unit,
    private val onDeleteClick: (Note) -> Unit
) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    // Seznam poznámek, které se mají zobrazit
    private var notes: List<Note> = emptyList()

    // ViewHolder drží binding jednoho itemu (jedné poznámky)
    class NoteViewHolder(val binding: ItemNoteBinding) :
        RecyclerView.ViewHolder(binding.root)

    // Vytvoří nový ViewHolder – tedy grafiku jedné položky v seznamu
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return NoteViewHolder(binding)
    }

    // Naplní jednu položku daty z konkrétní poznámky (title + content)
    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val currentNote = notes[position]

        holder.binding.tvNoteTitle.text = currentNote.title
        holder.binding.tvNoteContent.text = currentNote.content

        // Kategorie + štítek + datum (poznámky z doby před migrací mají createdAt = 0 → datum neznáme)
        // kategorie se zobrazí přeloženě (v DB je uložená hodnota z NOTE_CATEGORIES)
        val categoryLabels = holder.itemView.resources.getStringArray(R.array.note_categories)
        val categoryLabel = categoryLabels.getOrElse(NOTE_CATEGORIES.indexOf(currentNote.category)) {
            currentNote.category
        }
        val info = mutableListOf(categoryLabel)
        if (currentNote.tag.isNotEmpty()) info.add("#${currentNote.tag}")
        if (currentNote.createdAt > 0) info.add(formatDate(currentNote.createdAt))
        holder.binding.tvNoteCategory.text = info.joinToString(" · ")

        // DOPLNĚNO: Kliknutí na EDIT ikonu
        holder.binding.ivEdit.setOnClickListener {
            onEditClick(currentNote)
        }

        // DOPLNĚNO: Kliknutí na DELETE ikonu
        holder.binding.ivDelete.setOnClickListener {
            onDeleteClick(currentNote)
        }
    }

    // Vrátí počet poznámek → RecyclerView ví, kolik řádků má vykreslit
    override fun getItemCount(): Int = notes.size

    // Aktualizuje seznam poznámek a obnoví zobrazení
    fun submitList(newNotes: List<Note>) {
        notes = newNotes
        notifyDataSetChanged() // oznámí RecyclerView, že má překreslit data
    }
}
