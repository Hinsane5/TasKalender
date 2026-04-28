package com.example.techtest.model.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.techtest.utils.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Date

class AuthRepository {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    fun login(email: String, password: String): LiveData<Resource<FirebaseUser?>> {
        val result = MutableLiveData<Resource<FirebaseUser?>>()
        result.value = Resource.Loading

        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(){task ->
            if(task.isSuccessful){
                result.value = Resource.Success(auth.currentUser)
            }

            else{
                val errorMessage =
                    if(task.exception?.message != null){
                        "User not found or wrong password"
                    }

                    else{
                        "Login failed"
                    }

                result.value = Resource.Error(errorMessage)
            }
        }

        return result
    }

    fun register(
        email: String,
        password: String,
        phoneNumber: String,
        username: String,
        dob: String
    ): LiveData<Resource<FirebaseUser?>> {
        val result = MutableLiveData<Resource<FirebaseUser?>>()
        result.value = Resource.Loading

        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val user = auth.currentUser
                val userId = user?.uid ?: ""

                val userMap = mapOf(
                    "username" to username,
                    "email" to email,
                    "phone" to phoneNumber,
                    "dob" to dob
                )

                val userDoc = firestore.collection("users").document(userId)

                userDoc.set(userMap).addOnSuccessListener {
                    result.value = Resource.Success(user)
                }.addOnFailureListener {
                    result.value = Resource.Error("Failed to save user in Firestore")
                }

            } else {
                val errorMessage = task.exception?.message ?: "Error in registration"
                result.value = Resource.Error(errorMessage)
            }
        }

        return result
    }

    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }

}