package com.example.techtest.utils

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.techtest.R
import com.example.techtest.databinding.ItemFolderBinding
import com.example.techtest.model.data.Folder

class FolderAdapter(
    private val onClick: (Folder) -> Unit,
    private val onLongClick: (Folder) -> Unit
) : RecyclerView.Adapter<FolderAdapter.FolderViewHolder>() {

    private val folders = mutableListOf<Folder>()

    fun submitList(newList: List<Folder>) {
        folders.clear()
        folders.addAll(newList)
        notifyDataSetChanged()
    }

    inner class FolderViewHolder(private val binding: ItemFolderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(folder: Folder) {
            binding.tvTitle.text = folder.title
            binding.tvNoteCount.text = "${folder.noteCount} notes"

            binding.root.setOnClickListener {
                onClick(folder)
            }

            binding.root.setOnLongClickListener {
                onLongClick(folder)
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FolderViewHolder {
        val binding = ItemFolderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FolderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FolderViewHolder, position: Int) {
        holder.bind(folders[position])
    }

    override fun getItemCount(): Int = folders.size


}

