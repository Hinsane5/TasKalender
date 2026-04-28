package com.example.techtest.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.techtest.model.repository.CategoryRepository

class CategoryViewModel(private val repository: CategoryRepository): ViewModel() {
    private val _allCategories = MutableLiveData<List<String>>()
    val allCategories: LiveData<List<String>> = _allCategories

    private val _selectedCategory = MutableLiveData<String>()
    val selectedCategory: LiveData<String> get() = _selectedCategory

    init {
        fetchCategories()
    }

    fun fetchCategories() {
        repository.getCategories { categories ->
            _allCategories.value = categories
        }
    }

    fun setCategory(category: String){
        _selectedCategory.value = category
    }

    fun addCategory(name: String) {
        repository.addCategory(name)
            .addOnSuccessListener {
                fetchCategories()
            }
            .addOnFailureListener {
            }
    }
}
