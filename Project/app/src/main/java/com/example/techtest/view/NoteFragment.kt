package com.example.techtest.view

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.techtest.R
import com.example.techtest.databinding.FragmentNoteBinding
import com.example.techtest.model.data.Note
import com.example.techtest.model.repository.NoteRepository
import com.example.techtest.utils.GroupedNoteAdapter
import com.example.techtest.utils.NoteViewModelFactory
import com.example.techtest.view_model.NoteViewModel

class NoteFragment : Fragment() {

    private lateinit var binding: FragmentNoteBinding
    private val viewModel: NoteViewModel by lazy {
        val  repository = NoteRepository()
        val factory = NoteViewModelFactory(repository)
        ViewModelProvider(requireActivity(), factory)[NoteViewModel::class.java]
    }
    private val adapter = GroupedNoteAdapter (
        onNoteClicked = { note -> showAddNoteDialog(note) },
        onLongClick = { note -> showDeleteNoteDialog(note) }
    )

    private lateinit var folderId: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View{
        binding = FragmentNoteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        folderId = arguments?.getString("folderId") ?: return

        binding.noteRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.noteRecyclerView.adapter = adapter

        viewModel.loadNotes(folderId)

        binding.fabAddTask.setOnClickListener{
            showAddNoteDialog()
        }

        viewModel.notes.observe(viewLifecycleOwner) { groupedNotes ->
            Log.d("NoteFragment", "Grouped notes: $groupedNotes")
            adapter.submitGroupedNotes(groupedNotes)
        }

    }

    private fun showAddNoteDialog(note: Note){
        val dialog = NotePopupFragment()

        val bundle = Bundle()
        bundle.putString("folderId", folderId)
        bundle.putString("noteId", note.id)
        bundle.putString("noteTitle", note.title)
        bundle.putString("noteContent", note.content)
        dialog.arguments = bundle

        dialog.show(parentFragmentManager, "NotePopup")
    }

    private fun showAddNoteDialog() {
        val dialog = NotePopupFragment()

        val bundle = Bundle()
        bundle.putString("folderId", folderId)
        dialog.arguments = bundle

        dialog.show(parentFragmentManager, "NotePopup")
    }

    private fun showDeleteNoteDialog(note: Note){
        val dialog = NoteDeletePopup()

        dialog.arguments = Bundle().apply {
            putString("folderId", folderId)
            putString("noteId", note.id)
        }

        dialog.show(parentFragmentManager, "NotePopup")
    }
}