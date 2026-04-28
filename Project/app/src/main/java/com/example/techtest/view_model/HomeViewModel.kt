package com.example.techtest.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.techtest.model.data.Note
import com.example.techtest.model.data.Task
import com.example.techtest.model.repository.HomeRepository

class HomeViewModel(private val repository: HomeRepository): ViewModel() {

    fun getTasksByDate(date: String): LiveData<List<Task>> {
        return repository.getTaskByDate(date).map { tasks ->
            tasks.filter { !it.isDone }
        }
    }

    fun updateTaskDone(task: Task, isDone: Boolean) {
        val updatedTask = task.copy(isDone = isDone)
        repository.updateTask(updatedTask)
    }

    val allNotes: LiveData<List<Note>> = repository.getAllNotes().map { notes ->
        notes.take(5)
    }

}