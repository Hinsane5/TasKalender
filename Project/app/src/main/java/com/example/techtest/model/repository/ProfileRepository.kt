package com.example.techtest.model.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.techtest.model.data.UserProfile
import com.google.firebase.auth.EmailAuthCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    fun getCurrentUserId(): String = auth.currentUser?.uid.orEmpty()

    fun getUserProfile(): LiveData<UserProfile>{
        val userData = MutableLiveData<UserProfile>()
        val userId = getCurrentUserId()

        firestore.collection("users").document(userId)
            .addSnapshotListener{snapshot, _ ->
                snapshot?.toObject(UserProfile::class.java)?.let {
                    userData.value = it
                }
            }

        return userData
    }

    fun updatedProfile(updatedProfile: UserProfile): LiveData<Boolean>{
        val result = MutableLiveData<Boolean>()
        val userId = getCurrentUserId()

        firestore.collection("users")
            .document(userId)
            .set(updatedProfile)
            .addOnSuccessListener { result.value = true }
            .addOnFailureListener { result.value = false}

        return result
    }

    fun updateEmail(newEmail: String): LiveData<Boolean>{
        val result = MutableLiveData<Boolean>()
        auth.currentUser?.updateEmail(newEmail)?.addOnCompleteListener {task -> result.value = task.isSuccessful}
        return result
    }

    fun updatePassword(oldPassword: String, newPassword: String): LiveData<Boolean>{
        val result = MutableLiveData<Boolean>()
        val user = auth.currentUser
        val email = user?.email ?: return result.apply { value = false }

        val credential = EmailAuthProvider.getCredential(email, oldPassword)
        user.reauthenticate(credential)
            .addOnSuccessListener {
                user.updatePassword(newPassword)
                    .addOnSuccessListener { result.value = true }
                    .addOnFailureListener { result.value = false}
            }
            .addOnFailureListener { result.value = false }

        return result
    }

    fun validateOldPassword(oldPassword: String, callback: (Boolean) -> Unit) {
        val user = auth.currentUser ?: return callback(false)
        val email = user.email ?: return callback(false)

        val credential = EmailAuthProvider.getCredential(email, oldPassword)
        user.reauthenticate(credential)
            .addOnSuccessListener { callback(true) }
            .addOnFailureListener { callback(false) }
    }

    fun logout() {
        auth.signOut()
    }

    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }
}