package com.example.techtest.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.techtest.model.data.Folder
import com.example.techtest.model.data.Note
import com.example.techtest.model.repository.NoteRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NoteViewModel(private val repository: NoteRepository): ViewModel() {

    val titleError = MutableLiveData<String?>()

    private val userId = repository.getCurrentUser()
    val folders: LiveData<List<Folder>> = repository.getFolders(userId)

    private val _notes = MutableLiveData<Map<String, List<Note>>>()
    val notes: LiveData<Map<String, List<Note>>> get() = _notes

    private var currentFolderId: String = ""

    fun addFolder(title: String){
        if(title.isNotBlank()){
            val newFolder = Folder(title = title)
            repository.addFolder(userId, newFolder)
        }
    }

    fun addNote(folderId: String, title: String, content: String) {
        val createdAt = System.currentTimeMillis().toString()
        val note = Note(
            folderId = folderId,
            content = content,
            title = title,
            createdAt = createdAt,
            userId = repository.getCurrentUser()
        )

        repository.addNotes(userId, folderId, note)
        loadNotes(folderId)
    }

    fun loadNotes(folderId: String) {
        currentFolderId = folderId
        repository.getNotesByFolder(userId, folderId).observeForever {
            _notes.value = it
        }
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

    fun updateNote(note: Note, folderId: String) {
        viewModelScope.launch {
            repository.updateNote(note)
            loadNotes(folderId)
        }
    }

    fun deleteNote(folderId: String, noteId: String) {
        repository.deleteNote(folderId, noteId)
    }

    fun updateFolderTitle(folderId: String, newTitle: String) {
        repository.updateFolderTitle(folderId, newTitle)
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            val notesLiveData = repository.getNotesByFolder(userId, folderId)
            notesLiveData.observeForever { notesMap ->
                val allNotes = notesMap.values.flatten()
                for (note in allNotes) {
                    repository.deleteNote(folderId, note.id)
                }
                repository.deleteFolder(folderId)
                notesLiveData.removeObserver {}
            }
        }
    }

}