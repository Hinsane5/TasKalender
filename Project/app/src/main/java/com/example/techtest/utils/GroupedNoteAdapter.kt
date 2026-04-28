package com.example.techtest.utils

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.techtest.R
import com.example.techtest.databinding.ItemNoteContentBinding
import com.example.techtest.databinding.ItemNoteHeaderBinding
import com.example.techtest.model.data.Note
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.Inflater


sealed class NoteItem{
    data class Header(val month: String): NoteItem()
    data class NoteContent(val note: Note): NoteItem()
}

class GroupedNoteAdapter(
    private val onNoteClicked: (Note) -> Unit,
    private val onLongClick: (Note) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<NoteItem>()

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is NoteItem.Header -> 0
            is NoteItem.NoteContent -> 1
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == 0) {
            val binding = ItemNoteHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            HeaderViewHolder(binding)
        } else {
            val binding = ItemNoteContentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            NoteViewHolder(binding)
        }
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is NoteItem.Header -> (holder as HeaderViewHolder).bind(item)
            is NoteItem.NoteContent -> (holder as NoteViewHolder).bind(item)
        }
    }

    inner class HeaderViewHolder(private val binding: ItemNoteHeaderBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(header: NoteItem.Header) {
            binding.tvHeader.text = header.month
        }
    }

    inner class NoteViewHolder(private val binding: ItemNoteContentBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(noteItem: NoteItem.NoteContent) {
            val note = noteItem.note
            binding.tvTitle.text = note.title
            val dateText = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(note.createdAt.toLong())
            binding.tvDate.text = dateText

            binding.root.setOnClickListener {
                onNoteClicked(note)
            }

            binding.root.setOnLongClickListener {
                onLongClick(note)
                true
            }
        }
    }

    fun submitGroupedNotes(groupedNotes: Map<String, List<Note>>) {
        items.clear()
        groupedNotes.forEach { (month, notesInMonth) ->
            items.add(NoteItem.Header(month))
            notesInMonth.forEach { note ->
                items.add(NoteItem.NoteContent(note))
            }
        }
        notifyDataSetChanged()
    }
}
