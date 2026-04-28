package com.example.techtest.model.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.example.techtest.model.data.Category
import com.google.android.gms.tasks.Task
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

class CategoryRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private val defaultCategories = listOf("Shopping", "Loan", "Others", "Gifts", "Salary", "Transport", "Food & Drink", "Bills")

    fun getCategories(callback: (List<String>) -> Unit) {
        firestore.collection("users")
            .document(userId)
            .collection("categories")
            .get()
            .addOnSuccessListener { result ->
                val firestoreCategories = result.mapNotNull { it.getString("name") }
                val combined = (defaultCategories + firestoreCategories).distinct()
                callback(combined)
            }
            .addOnFailureListener {
                callback(emptyList())
            }
    }

    fun addCategory(name: String): Task<Void> {
        val category = hashMapOf("name" to name)
        val docRef = firestore.collection("users")
            .document(userId)
            .collection("categories")
            .document(name)
        return docRef.set(category)
    }

}