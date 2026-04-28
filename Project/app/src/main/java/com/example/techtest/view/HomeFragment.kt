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
import com.example.techtest.databinding.FragmentHomeBinding
import com.example.techtest.model.repository.HomeRepository
import com.example.techtest.utils.HomeViewModelFactory
import com.example.techtest.utils.NoteAdapter
import com.example.techtest.utils.TaskAdapter
import com.example.techtest.view_model.HomeViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    private val viewModel: HomeViewModel by lazy {
        val  repository = HomeRepository()
        val factory = HomeViewModelFactory(repository)
        ViewModelProvider(requireActivity(), factory)[HomeViewModel::class.java]
    }
    private val taskAdapter = TaskAdapter()
    private val noteAdapter = NoteAdapter()

    private var selectedDate: String = getTodayDate()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvTasks.adapter = taskAdapter
        binding.rvTasks.layoutManager = LinearLayoutManager(requireContext())

        binding.rvNotes.adapter = noteAdapter
        binding.rvNotes.layoutManager = LinearLayoutManager(requireContext())

        binding.calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            selectedDate = formatDate(year, month, dayOfMonth)
            observeTasks()
        }

        observeTasks()
        observeNotes()

        taskAdapter.onCheckChanged = { task, isChecked ->
            viewModel.updateTaskDone(task, isChecked)
        }

    }

    private fun observeTasks() {
        Log.d("HomeFragment", "Observing for date: $selectedDate")
        viewModel.getTasksByDate(selectedDate).observe(viewLifecycleOwner) { tasks ->
            taskAdapter.submitList(tasks)
            Log.d("HomeFragment", "selectedDate: $selectedDate")

            if (tasks.isEmpty()) {
                binding.rvTasks.visibility = View.GONE
                binding.tvNoTasks.visibility = View.VISIBLE
            } else {
                binding.rvTasks.visibility = View.VISIBLE
                binding.tvNoTasks.visibility = View.GONE
            }
        }
    }

    private fun observeNotes(){
        viewModel.allNotes.observe(viewLifecycleOwner){notes ->
            Log.d("NoteObserver", "Total notes: ${notes.size}")
            noteAdapter.setData(notes)
        }
    }

    private fun getTodayDate(): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun formatDate(year: Int, month: Int, day: Int): String {
        val calendar = Calendar.getInstance()
        calendar.set(year, month, day)
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(calendar.time)
    }

}