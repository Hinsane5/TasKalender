package com.example.techtest.view

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import com.example.techtest.R
import com.example.techtest.databinding.FragmentFolderDeletePopupBinding
import com.example.techtest.model.repository.NoteRepository
import com.example.techtest.utils.NoteViewModelFactory
import com.example.techtest.view_model.NoteViewModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class FolderDeletePopup : BottomSheetDialogFragment() {

    private lateinit var binding: FragmentFolderDeletePopupBinding

    private val viewModel: NoteViewModel by lazy {
        val  repository = NoteRepository()
        val factory = NoteViewModelFactory(repository)
        ViewModelProvider(requireActivity(), factory)[NoteViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentFolderDeletePopupBinding.inflate(inflater, container, false)

        val folderId = arguments?.getString("folderId") ?: ""
        val folderTitle = arguments?.getString("folderTitle") ?: ""

        binding.etTitle.setText(folderTitle)

        binding.btnEditFolder.setOnClickListener {
            val newTitle = binding.etTitle.text.toString().trim()
            if (newTitle.isNotEmpty()) {
                viewModel.updateFolderTitle(folderId, newTitle)
                dismiss()
            }
        }

        binding.btnDeleteFolder.setOnClickListener {
            viewModel.deleteFolder(folderId)
            dismiss()
        }

        return binding.root
    }

}