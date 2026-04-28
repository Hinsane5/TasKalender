package com.example.techtest.view

import android.app.AlertDialog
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
import com.example.techtest.databinding.FragmentAddTransactionPopupBinding
import com.example.techtest.databinding.FragmentFolderPopupBinding
import com.example.techtest.model.repository.NoteRepository
import com.example.techtest.utils.NoteViewModelFactory
import com.example.techtest.view_model.NoteViewModel

class FolderPopup : DialogFragment() {

    private lateinit var binding: FragmentFolderPopupBinding

    private val viewModel: NoteViewModel by lazy {
        val  repository = NoteRepository()
        val factory = NoteViewModelFactory(repository)
        ViewModelProvider(requireActivity(), factory)[NoteViewModel::class.java]
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {

        val inflater = requireActivity().layoutInflater
        binding = FragmentFolderPopupBinding.inflate(inflater)

        val dialog = Dialog(requireContext(), android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        dialog.setContentView(binding.root)

        observerViewModel()

        binding.tvCancel.setOnClickListener{
            dismiss()
        }

        binding.tvAdd.setOnClickListener{
            val title = binding.etTitle.text.toString().trim()

            val isTitleValid = viewModel.validateTitle(title)
            if(isTitleValid){
                viewModel.addFolder(title)
                Toast.makeText(requireActivity(), "Folder Created", Toast.LENGTH_SHORT).show()
                dismiss()
            }

        }

        return dialog
    }

    private fun observerViewModel() {
        viewModel.titleError.observe(this) { error ->
            binding.tilFolderTitle.error = error
            binding.tilFolderTitle.isErrorEnabled = error != null
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    }


}