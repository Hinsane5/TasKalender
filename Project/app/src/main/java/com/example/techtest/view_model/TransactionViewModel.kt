package com.example.techtest.view_model

import android.view.View
import androidx.lifecycle.*
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.techtest.model.data.Transaction
import com.example.techtest.model.repository.TransactionRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TransactionViewModel(private val repository: TransactionRepository): ViewModel() {

    val dateError = MutableLiveData<String?>()
    val titleError = MutableLiveData<String?>()

    private val _selectedCategory = MutableLiveData<String>("other")
    val selectedCategory: LiveData<String> get() = _selectedCategory

    private val _selectedDate = MutableLiveData<String>()
    val selectedDate: LiveData<String> get() = _selectedDate
    private val _isDateValid = MutableLiveData<Boolean>()

    val allTranscations = repository.getUserTransaction()

    init {
        val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val today = Calendar.getInstance().time
        _selectedDate.value = formatter.format(today)
    }

    val totalIncome:LiveData<Double> = allTranscations.map { txs ->
        txs.filter { it.type == "income" }.sumOf { it.amount }
    }

    val totalExpense:LiveData<Double> = allTranscations.map{txs ->
        txs.filter { it.type == "expense"}.sumOf { it.amount }
    }

    val balance: LiveData<Double> = MediatorLiveData<Double>().apply {
        addSource(totalIncome) {income ->
            val expense = totalExpense.value ?: 0.0
            value = income - expense
        }

        addSource(totalExpense){expense ->
            val income = totalIncome.value ?: 0.0
            value = income - expense
        }
    }

    fun addTransaction(title: String, amount: Double, type: String, category: String, date: String){
        val userid = repository.getCurrentUserId()
        val newTransaction = Transaction(title = title, amount = amount, type = type, category = category, date = date)
        repository.addTransaction(userid, newTransaction)
    }

    fun validateDate(): Boolean{
        val isValid = !(_selectedDate.value.isNullOrEmpty())
        _isDateValid.value = isValid

        if (!isValid) {
            dateError.value = "Must input Date"
        } else {
            dateError.value = null
        }

        return isValid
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

    fun validateAmmount(amount: String): Boolean{
        val currency = amount.toDoubleOrNull() ?: ""
        if(currency == ""){
            return false
        }
        else{
            return true
        }
    }

    fun setCategory(category: String){
        _selectedCategory.value = category
    }

    fun onDateSelected(year: Int, month: Int, day: Int) {
        val calendar = Calendar.getInstance()
        calendar.set(year, month, day)

        val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        _selectedDate.value = formatter.format(calendar.time)
    }

    fun deleteTransaction(transaction: Transaction){
        val userId = repository.getCurrentUserId()
        repository.deleteTransaction(userId, transaction)
    }

}