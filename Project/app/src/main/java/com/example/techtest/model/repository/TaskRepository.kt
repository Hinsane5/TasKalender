package com.example.techtest.model.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.example.techtest.model.data.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

class TaskRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    fun getCurrentUserId(): String{
        return userId
    }

    fun addTaskForUser(userId: String, task: Task){
        val docRef = firestore
            .collection("users")
            .document(userId)
            .collection("todos")
            .document()

        val taskWithId = task.copy(id = docRef.id)
        docRef.set(taskWithId)
    }

    fun deleteTaskForUser(task: Task){
        firestore.collection("users")
            .document(userId)
            .collection("todos")
            .document(task.id)
            .delete()
    }

    fun editTaskForUser(task: Task){
        firestore.collection("users")
            .document(userId)
            .collection("todos")
            .document(task.id)
            .set(task)
    }

    fun getAllTask(): LiveData<List<Task>> = callbackFlow{
       val listener = firestore.collection("users")
           .document(userId)
           .collection("todos")
           .addSnapshotListener{ snapshot, _ ->
                val list = snapshot?.toObjects(Task::class.java) ?: emptyList()
               trySend(list).isSuccess
           }

        awaitClose{listener.remove()}
    }.asLiveData()

    fun getTaskByCategory(category: String): LiveData<List<Task>> = callbackFlow{
        val listener = firestore.collection("users")
            .document(userId)
            .collection("todos")
            .whereEqualTo("category", category)
            .addSnapshotListener{snapshot, _ ->
                val list = snapshot?.toObjects(Task::class.java) ?: emptyList()
                trySend(list).isSuccess
            }

        awaitClose{listener.remove()}
    }.asLiveData()

    fun updateTask(task: Task) {
        firestore.collection("users")
            .document(userId)
            .collection("todos")
            .document(task.id)
            .set(task)
    }
}