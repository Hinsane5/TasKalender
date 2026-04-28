package com.example.techtest.model.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.example.techtest.model.data.Transaction
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

class TransactionRepository {

    private val firestore = FirebaseFirestore.getInstance()

    private val userid = FirebaseAuth.getInstance().currentUser?.uid?: ""

    fun getCurrentUserId(): String{
        return userid
    }

    fun getUserTransaction(): LiveData<List<Transaction>> = callbackFlow{
        val listener = firestore.collection("users")
            .document(userid)
            .collection("transactions")
            .addSnapshotListener{snapshot, _->
                val list = snapshot?.toObjects(Transaction::class.java) ?: emptyList()
                trySend(list).isSuccess
            }

        awaitClose{listener.remove()}
    }.asLiveData()

    fun addTransaction(userId: String, transaction: Transaction){
        val docref = firestore
            .collection("users")
            .document(userId)
            .collection("transactions")
            .document()

        val transactionWithId = transaction.copy(id = docref.id)
        docref.set(transactionWithId)
    }

    fun deleteTransaction(userId: String, transaction: Transaction){
        val docId = transaction.id
        if(docId != null){
            firestore.collection("users")
                .document(userId)
                .collection("transactions")
                .document(docId)
                .delete()
        }
    }

}