package com.example.techtest.model.repository

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.liveData
import com.example.techtest.model.data.Folder
import com.example.techtest.model.data.Note
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NoteRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val userid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    fun getCurrentUser(): String{
        return userid
    }

    fun getFolders(userId: String): LiveData<List<Folder>> = callbackFlow {
        val listener = firestore.collection("users")
            .document(userId)
            .collection("folders")
            .addSnapshotListener { snapshot, _ ->
                val folders = snapshot?.toObjects(Folder::class.java) ?: emptyList()
                trySend(folders).isSuccess
            }
        awaitClose { listener.remove() }
    }.asLiveData()

    fun addFolder(userId: String, folder: Folder) {
        val docRef = firestore
            .collection("users")
            .document(userId)
            .collection("folders")
            .document()
        val folderWithId = folder.copy(id = docRef.id)
        docRef.set(folderWithId)
    }

    fun getNotesByFolder(userId: String, folderId: String): LiveData<Map<String, List<Note>>> = callbackFlow {
        val listener = firestore.collection("users")
            .document(userId)
            .collection("folders")
            .document(folderId)
            .collection("notes")
            .addSnapshotListener { snapshot, _ ->
                val notes = snapshot?.toObjects(Note::class.java) ?: emptyList()
                Log.d("FirestoreDebug", "Notes fetched: ${notes.size}")
                val grouped = notes.groupBy {
                    try {
                        val millis = it.createdAt.toLong()
                        val output = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                        output.format(Date(millis))
                    } catch (e: Exception){
                        "Unknown"
                    }
                }
                trySend(grouped).isSuccess
            }
        awaitClose { listener.remove() }
    }.asLiveData()

    fun updateNote(note: Note) {
        firestore
            .collection("users")
            .document(userid)
            .collection("folders")
            .document(note.folderId)
            .collection("notes")
            .document(note.id)
            .set(note)
    }

    fun addNotes(userId: String, folderId:String, note: Note){
        val docRef = firestore
            .collection("users")
            .document(userId)
            .collection("folders")
            .document(folderId)
            .collection("notes")
            .document()

        val noteWithId = note.copy(id = docRef.id)
        docRef.set(noteWithId)
            .addOnSuccessListener {
                incrementNoteCount(folderId)
            }
    }

    fun deleteNote(folderId: String, noteId: String) {
        val noteRef = firestore.collection("users")
            .document(userid)
            .collection("folders")
            .document(folderId)
            .collection("notes")
            .document(noteId)

        Log.d("DeleteNote", "Trying to delete note: $noteId in folder: $folderId")

        val folderRef = firestore.collection("users")
            .document(userid)
            .collection("folders")
            .document(folderId)

        firestore.runTransaction { transaction ->
            val folderSnap = transaction.get(folderRef)
            val currentCount = folderSnap.getLong("noteCount") ?: 1

            transaction.delete(noteRef)

            transaction.update(folderRef, "noteCount", (currentCount - 1).coerceAtLeast(0))
        }.addOnSuccessListener {
            decrementNoteCount(folderId)
            Log.d("DeleteNote", "Note successfully deleted!")
        }.addOnFailureListener {
            Log.e("DeleteNote", "Failed to delete note", it)
        }
    }


    fun incrementNoteCount(folderId: String){
        val folderRef = firestore.collection("users")
            .document(userid)
            .collection("folders")
            .document(folderId)

        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(folderRef)
            val currentCount = snapshot.getLong("noteCount") ?: 0
            transaction.update(folderRef, "noteCount", currentCount + 1)
        }
    }

    fun decrementNoteCount(folderId: String) {
        val folderRef = firestore.collection("users")
            .document(userid)
            .collection("folders")
            .document(folderId)

        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(folderRef)
            val currentCount = snapshot.getLong("noteCount") ?: 0
            val newCount = if (currentCount > 0) currentCount - 1 else 0
            transaction.update(folderRef, "noteCount", newCount)
        }
    }

    fun updateFolderTitle(folderId: String, newTitle: String) {
        firestore.collection("users")
            .document(userid)
            .collection("folders")
            .document(folderId)
            .update("title", newTitle)
    }

    fun deleteFolder(folderId: String) {
        val folderRef = firestore.collection("users")
            .document(userid)
            .collection("folders")
            .document(folderId)

        val notesRef = folderRef.collection("notes")

        notesRef.get().addOnSuccessListener { querySnapshot ->
            val batch = firestore.batch()

            for (doc in querySnapshot.documents) {
                batch.delete(doc.reference)
            }

            batch.delete(folderRef)

            batch.commit()
                .addOnSuccessListener {
                    Log.d("DeleteFolder", "Folder and all notes successfully deleted.")
                }
                .addOnFailureListener {
                    Log.e("DeleteFolder", "Failed to delete folder and notes", it)
                }
        }.addOnFailureListener {
            Log.e("DeleteFolder", "Failed to get notes from folder", it)
        }
    }


}