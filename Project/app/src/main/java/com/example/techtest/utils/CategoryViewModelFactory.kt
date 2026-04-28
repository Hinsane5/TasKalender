package com.example.techtest.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.techtest.model.repository.CategoryRepository
import com.example.techtest.view_model.CategoryViewModel

class CategoryViewModelFactory(private val repository: CategoryRepository):ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if(modelClass.isAssignableFrom(CategoryViewModel::class.java)){
            @Suppress
            return CategoryViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknow viewmodel class")
    }
}