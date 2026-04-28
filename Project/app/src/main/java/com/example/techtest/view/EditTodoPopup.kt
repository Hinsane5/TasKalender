package com.example.techtest.view

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Context
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.example.techtest.databinding.FragmentEditTodoPopupBinding
import com.example.techtest.model.data.Task
import com.example.techtest.model.repository.TaskRepository
import com.example.techtest.utils.TaskViewModelFactory
import com.example.techtest.view_model.TaskViewModel
import java.util.Calendar

class EditTodoPopup(
    context: Context,
    private val task: Task,
    private val onEdit: (Task) -> Unit,
    private val onDelete: (Task) -> Unit
) : DialogFragment() {

    private val viewModel: TaskViewModel by lazy {
        val repository = TaskRepository()
        val factory = TaskViewModelFactory(repository)
        ViewModelProvider(requireActivity(), factory)[TaskViewModel::class.java]
    }

    private lateinit var binding: FragmentEditTodoPopupBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val inflater = requireActivity().layoutInflater

        binding = FragmentEditTodoPopupBinding.inflate(inflater)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .create()

        setupListeners()
        observerViewModel()

        viewModel.selectedDate.observe(this, Observer { date ->
            binding.etDate.setText(date)
        })

        binding.etDate.setOnClickListener {
            showDatePicker()
        }

        binding.btnEditTask.setOnClickListener{
            val editedTask = task.copy(
                title = binding.etTitle.text.toString(),
                date = binding.etDate.text.toString(),
            )

            onEdit(editedTask)
            dismiss()
        }

        binding.btnDeleteTask.setOnClickListener{
            onDelete(task)
            dismiss()
        }

        return dialog
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val dialog = DatePickerDialog(requireContext(), { _, selectedYear, selectedMonth, selectedDay ->
            viewModel.onDateSelected(selectedYear, selectedMonth, selectedDay)
        }, year, month, day)

        dialog.show()
    }

    private fun observerViewModel() {
        viewModel.titleError.observe(this) { error ->
            binding.tilTitle.error = error
            binding.tilTitle.isErrorEnabled = error != null
        }

        viewModel.dateError.observe(this) { error ->
            binding.tilDate.error = error
            binding.tilDate.isErrorEnabled = error != null
        }
    }

    private fun setupListeners() {
        binding.etTitle.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                viewModel.validateTitle(binding.etTitle.text.toString())
            }
        }
    }

}