package com.example.techtest.model.repository

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.example.techtest.model.data.Note
import com.example.techtest.model.data.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val userid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    fun getCurrentUser(): String{
        return userid
    }

    fun getAllNotes(): LiveData<List<Note>> = callbackFlow {
        val listener = firestore
            .collectionGroup("notes")
            .whereEqualTo("userId", userid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreError", "Error fetching notes: ${error.message}")
                    return@addSnapshotListener
                }

                val notes = snapshot?.toObjects(Note::class.java) ?: emptyList()
                trySend(notes).isSuccess
            }

        awaitClose { listener.remove() }
    }.asLiveData()


    fun getTaskByDate(selectedDate: String): LiveData<List<Task>> = callbackFlow {
        Log.d("FirestoreDebug", "Querying for date: $selectedDate")

        val listener = firestore
            .collection("users")
            .document(userid)
            .collection("todos")
            .whereEqualTo("date", selectedDate)
            .addSnapshotListener { snapshot, _ ->
                val tasks = snapshot?.toObjects(Task::class.java) ?: emptyList()
                trySend(tasks).isSuccess
            }
        awaitClose { listener.remove()}
    }.asLiveData()

    fun updateTask(task: Task) {
        firestore.collection("users")
            .document(userid)
            .collection("todos")
            .document(task.id)
            .set(task)
    }

}