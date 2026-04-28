package com.example.techtest.view

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.techtest.databinding.FragmentTaskBinding
import com.example.techtest.model.data.Task
import com.example.techtest.model.repository.TaskRepository
import com.example.techtest.utils.TaskAdapter
import com.example.techtest.utils.TaskViewModelFactory
import com.example.techtest.view_model.TaskViewModel

class TaskFragment : Fragment() {

    private lateinit var binding: FragmentTaskBinding
    private val viewModel: TaskViewModel by lazy {
        val repository = TaskRepository()
        val factory = TaskViewModelFactory(repository)
        ViewModelProvider(requireActivity(), factory)[TaskViewModel::class.java]
    }
    private lateinit var taskAdapter: TaskAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?


    ): View {
        binding = FragmentTaskBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        taskAdapter = TaskAdapter()
        binding.recyclerView.adapter = taskAdapter
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())

        viewModel.tasks.observe(viewLifecycleOwner){ tasks->
            Log.d("TaskDebug", "Jumlah task: ${tasks.size}")
            taskAdapter.submitList(tasks)
        }

        taskAdapter.onCheckChanged = { task, isChecked ->
            viewModel.updateTaskDone(task, isChecked)
        }

        binding.fabAddTask.setOnClickListener {
            showAddTodoDialog()
        }


        taskAdapter.onTaskLongClick = {task ->
            showEditTodoDialog(task)
        }

        viewModel.selectedCategory.observe(viewLifecycleOwner){category ->
            updateCategory(category)
        }

        setupCategoryButtons()
    }

    private fun showAddTodoDialog() {
        val dialog = AddTodoPopup()
        dialog.show(parentFragmentManager, "AddTodoDialog")
    }

    private fun showEditTodoDialog(task: Task){
        val dialog = EditTodoPopup(
            requireContext(),
            task,
            onEdit = {editedTask -> viewModel.editTask(editedTask)},
            onDelete = {deletedTask -> viewModel.deleteTask(deletedTask)}
        )
        dialog.show(parentFragmentManager, "EditTodoDialog")
    }

    private fun updateCategory(selected: String){
        binding.btnAll.isSelected = selected == "All"
        binding.btnHome.isSelected = selected == "Home"
        binding.btnWork.isSelected = selected == "Work"
        binding.btnOther.isSelected = selected == "Other"
    }

    private fun setupCategoryButtons() {
        val buttons = listOf(
            binding.btnAll to "All",
            binding.btnHome to "Home",
            binding.btnWork to "Work",
            binding.btnOther to "Other"
        )

        for ((button, category) in buttons) {
            button.setOnClickListener {
                viewModel.setCategory(category)
            }
        }
    }


}