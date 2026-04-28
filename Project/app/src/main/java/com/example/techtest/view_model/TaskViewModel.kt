package com.example.techtest.view_model

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import com.example.techtest.model.data.Task
import com.example.techtest.model.repository.TaskRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TaskViewModel(private val repository: TaskRepository) : ViewModel(){

    val dateError = MutableLiveData<String?>()
    val titleError = MutableLiveData<String?>()

    private val _selectedDate = MutableLiveData<String>()
    val selectedDate: LiveData<String> get() = _selectedDate
    private val _isDateValid = MutableLiveData<Boolean>()

    private val _selectedCategory = MutableLiveData<String>("All")
    val selectedCategory: LiveData<String> get() = _selectedCategory

    val tasks: LiveData<List<Task>> = _selectedCategory.switchMap { category ->
        if (category == "All") {
            repository.getAllTask()
        } else {
            repository.getTaskByCategory(category)
        }
    }

    init {
        val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val today = Calendar.getInstance().time
        _selectedDate.value = formatter.format(today)
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    fun addTask(title: String, date: String, category: String){
        val userId = repository.getCurrentUserId()
        val newTask = Task(title = title, date = date, isDone = false, category = category)
        Log.d("Category", "Category in add task = $category")
        repository.addTaskForUser(userId, newTask)
    }

    fun deleteTask(task: Task){
        repository.deleteTaskForUser(task)
    }

    fun editTask(task: Task){
        repository.editTaskForUser(task)
    }

    fun validateDate(): Boolean{
        val isValid = !(_selectedDate.value.isNullOrEmpty())
        _isDateValid.value = isValid

        if (!isValid) {
            dateError.value = "Must input Date"
        } else {
            dateError.value = null
        }

        return isValid
    }

    fun validateTitle(title: String): Boolean{
        if(title.isEmpty()){
            titleError.value = "Title must be fill"
            return false
        }
        else{
            return true
        }
    }

    fun onDateSelected(year: Int, month: Int, day: Int) {
        val calendar = Calendar.getInstance()
        calendar.set(year, month, day)

        val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        _selectedDate.value = formatter.format(calendar.time)
    }

    fun updateTaskDone(task: Task, isDone: Boolean) {
        val updatedTask = task.copy(isDone = isDone)
        repository.updateTask(updatedTask)
    }

}

//class TaskViewModel(private val userId: String): ViewModel() {
//    private val database = FirebaseFirestore.getInstance()
//    private val taskCollection = database.collection("users").document(userId).collection("tasks")
//
//    private val _tasks = MutableLiveData<List<Task>>()
//    val tasks: LiveData<List<Task>> = _tasks
//
//    private val _currentUserId = MutableLiveData<String?>()
//    val currentUserId: LiveData<String?> get() = _currentUserId
//
//    fun fetchTask(category: String){
//        taskCollection.get().addOnSuccessListener { snapsot ->
//            val allTasks = snapsot.documents.mapNotNull { doc ->
//                doc.toObject(Task::class.java)?.copy(id = doc.id)
//            }
//            _tasks.value = if (category == "all"){
//                allTasks.filter { it.category == "all" }
//            } else{
//                allTasks.filter { it.category == category || it.category == "all" }
//            }
//        }
//    }
//
//    fun addTask(task: Task){
//        taskCollection.add(task)
//    }
//
//    fun createTask(title: String, date: Date, category: String): Task?{
//        return if (title.isBlank()){
//            null
//        }
//
//        else{
//            Task(title = title, date = date, category = category)
//        }
//    }
//
//    fun updateTaskDone(taskId: String, isDone: Boolean){
//        taskCollection.document(taskId).update("isDone", isDone)
//    }
//
//    fun updateTaskUnDone(taskId: String, isDone: Boolean){
//        taskCollection.document(taskId).update("notDone", isDone)
//    }
//}