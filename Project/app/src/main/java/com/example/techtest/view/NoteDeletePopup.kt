package com.example.techtest.view

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.example.techtest.R
import com.example.techtest.databinding.FragmentNoteDeletePopupBinding
import com.example.techtest.databinding.FragmentNotePopupBinding
import com.example.techtest.model.repository.NoteRepository
import com.example.techtest.utils.NoteViewModelFactory
import com.example.techtest.view_model.NoteViewModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class NoteDeletePopup : BottomSheetDialogFragment() {

    private lateinit var binding: FragmentNoteDeletePopupBinding

    private val viewModel: NoteViewModel by lazy {
        val  repository = NoteRepository()
        val factory = NoteViewModelFactory(repository)
        ViewModelProvider(requireActivity(), factory)[NoteViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentNoteDeletePopupBinding.inflate(inflater, container, false)

        val noteId = arguments?.getString("noteId") ?: ""
        val folderId = arguments?.getString("folderId") ?: ""

        binding.btnDeteleNote.setOnClickListener {
            viewModel.deleteNote(folderId, noteId)
            dismiss()
        }

        return binding.root
    }


}