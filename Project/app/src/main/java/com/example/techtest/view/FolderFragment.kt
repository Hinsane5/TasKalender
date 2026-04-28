package com.example.techtest.view

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.example.techtest.R
import com.example.techtest.databinding.FragmentFolderBinding
import com.example.techtest.model.repository.NoteRepository
import com.example.techtest.utils.FolderAdapter
import com.example.techtest.utils.NoteViewModelFactory
import com.example.techtest.view_model.NoteViewModel

class FolderFragment : Fragment() {

    private lateinit var binding: FragmentFolderBinding
    private lateinit var folderAdapter: FolderAdapter

    private val viewModel: NoteViewModel by lazy {
        val  repository = NoteRepository()
        val factory = NoteViewModelFactory(repository)
        ViewModelProvider(requireActivity(), factory)[NoteViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentFolderBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        folderAdapter = FolderAdapter (
            onClick = { folder ->
                val fragment = NoteFragment()
                val bundle = Bundle()
                bundle.putString("folderId", folder.id)
                fragment.arguments = bundle

                parentFragmentManager.beginTransaction()
                    .replace(R.id.frame_layout, fragment)
                    .addToBackStack(null)
                    .commit()
            },
            onLongClick = { folder ->
                val dialog = FolderDeletePopup()
                val bundle = Bundle().apply {
                    putString("folderId", folder.id)
                    putString("folderTitle", folder.title)
                }
                dialog.arguments = bundle
                dialog.show(parentFragmentManager, "EditDeleteFolderPopup")
            }
        )



        binding.folderRecyclerView.adapter = folderAdapter
        binding.folderRecyclerView.layoutManager = GridLayoutManager(requireContext(), 2)

        viewModel.folders.observe(viewLifecycleOwner){folderList ->
            folderAdapter.submitList(folderList)
        }

        binding.fabAddTask.setOnClickListener{
            showAddFolderDialog()
        }

    }

    private fun showAddFolderDialog(){
        val dialog = FolderPopup()
        dialog.show(parentFragmentManager, "FolderPopupDialog")
    }
}