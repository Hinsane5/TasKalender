package com.example.techtest.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.techtest.model.repository.NoteRepository
import com.example.techtest.view_model.NoteViewModel

class NoteViewModelFactory(private val repository: NoteRepository):ViewModelProvider.Factory{
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if(modelClass.isAssignableFrom(NoteViewModel::class.java)){
            @Suppress("UNCHECKED_CAST")
            return NoteViewModel(repository) as T
        }

       throw IllegalArgumentException("Unknown ViewModel Class")
    }
}