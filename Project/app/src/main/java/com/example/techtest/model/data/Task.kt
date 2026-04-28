package com.example.techtest.model.data

data class Task (
    val id: String = "",
    var title: String = "",
    var date: String = "",
    var category: String = "",
    var isDone: Boolean = false
)