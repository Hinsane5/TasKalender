package com.example.techtest.utils

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.techtest.R
import com.example.techtest.databinding.ItemNoteBinding
import com.example.techtest.model.data.Note
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NoteAdapter : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    private val notes = mutableListOf<Note>()

    fun setData(noteList: List<Note>) {
        notes.clear()
        notes.addAll(noteList)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_note_content, parent, false)
        return NoteViewHolder(view)
    }

    override fun getItemCount(): Int = notes.size

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(notes[position])
    }

    class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle = itemView.findViewById<TextView>(R.id.tv_title)
        private val tvDate = itemView.findViewById<TextView>(R.id.tv_date)

        fun bind(note: Note) {
            tvTitle.text = note.title
            val formatterInput = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val formatterOutput = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

            val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            val date = try {
                Date(note.createdAt.toLong())
            } catch (e: Exception) {
                null
            }

            tvDate.text = date?.let { formatter.format(it) } ?: "-"
        }

    }
}


