package com.example.techtest.view

import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.example.techtest.R
import com.example.techtest.databinding.FragmentFolderPopupBinding
import com.example.techtest.databinding.FragmentNotePopupBinding
import com.example.techtest.model.data.Note
import com.example.techtest.model.repository.NoteRepository
import com.example.techtest.utils.NoteViewModelFactory
import com.example.techtest.view_model.NoteViewModel

class NotePopupFragment(
) : DialogFragment() {

    private lateinit var binding: FragmentNotePopupBinding
    private lateinit var folderId: String

    private val viewModel: NoteViewModel by lazy {
        val  repository = NoteRepository()
        val factory = NoteViewModelFactory(repository)
        ViewModelProvider(requireActivity(), factory)[NoteViewModel::class.java]
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val inflater = requireActivity().layoutInflater
        binding = FragmentNotePopupBinding.inflate(inflater)

        folderId = arguments?.getString("folderId") ?: ""
        val noteId = arguments?.getString("noteId")
        val noteTitle = arguments?.getString("noteTitle")
        val noteContent = arguments?.getString("noteContent") ?: ""

        if (noteTitle == null) {
            binding.etTitle.setText("New Notes")
        } else {
            binding.etTitle.setText(noteTitle)
        }
        binding.etNoteContent.setText(noteContent)

        val dialog = Dialog(requireContext(), android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        dialog.setContentView(binding.root)

        binding.tvDone.setOnClickListener{
            val title = binding.etTitle.text.toString().trim()
            val content = binding.etNoteContent.text.toString()

            if (noteId.isNullOrEmpty()) {
                viewModel.addNote(folderId, title, content)
            } else {
                val updatedNote = Note(
                    id = noteId,
                    folderId = folderId,
                    title = title,
                    content = content,
                    createdAt = System.currentTimeMillis().toString()
                )
                viewModel.updateNote(updatedNote, folderId)
            }

            Toast.makeText(requireContext(), "Note created", Toast.LENGTH_SHORT).show()
            dismiss()
        }

        binding.ivBack.setOnClickListener{
            dismiss()
        }

        return dialog
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    }


}