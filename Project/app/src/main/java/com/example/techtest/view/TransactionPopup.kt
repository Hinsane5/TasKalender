package com.example.techtest.view

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.example.techtest.R
import com.example.techtest.databinding.FragmentAddTransactionPopupBinding
import com.example.techtest.model.repository.CategoryRepository
import com.example.techtest.model.repository.TransactionRepository
import com.example.techtest.utils.CategoryViewModelFactory
import com.example.techtest.utils.TransactionViewModelFactory
import com.example.techtest.view_model.CategoryViewModel
import com.example.techtest.view_model.TaskViewModel
import com.example.techtest.view_model.TransactionViewModel
import java.util.Calendar

class TransactionPopup : DialogFragment() {

    private lateinit var binding: FragmentAddTransactionPopupBinding
    private val ADD_NEW_CATEGORY = "New Category"

    private val viewModel: TransactionViewModel by lazy {
        val repository = TransactionRepository()
        val factory = TransactionViewModelFactory(repository)
        ViewModelProvider(requireActivity(), factory)[TransactionViewModel::class.java]
    }

    private val viewModelCategory: CategoryViewModel by lazy {
        val repository = CategoryRepository()
        val factory = CategoryViewModelFactory(repository)
        ViewModelProvider(requireActivity(), factory)[CategoryViewModel::class.java]
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {

        val inflater = requireActivity().layoutInflater
        binding = FragmentAddTransactionPopupBinding.inflate(inflater)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .create()

        viewModel.selectedDate.observe(this, Observer { date ->
            binding.etDate.setText(date)
        })

        binding.etDate.setOnClickListener {
            showDatePicker()
        }

        observerViewModel()

        binding.btnAddTransaction.setOnClickListener{
            val selectedRadioId = binding.radioGroup.checkedRadioButtonId

            val title = binding.etTitle.text.toString().trim()
            val date = binding.etDate.text.toString()
            val amount = binding.etAmount.text.toString()
            val category = viewModelCategory.selectedCategory.value ?: "other"
            val type = binding.root.findViewById<RadioButton>(selectedRadioId).text.toString().lowercase()

            val isDateValid = viewModel.validateDate()
            val isTitleValid = viewModel.validateTitle(title)
            val isAmountValid = viewModel.validateAmmount(amount);

            if(isTitleValid && isDateValid && isAmountValid){
                viewModel.addTransaction(title, amount.toDouble(), type, category, date)
                dismiss()
            }
        }

        viewModelCategory.allCategories.observe(this){categories ->
            val extendedList = categories + ADD_NEW_CATEGORY
            val adapter = object : ArrayAdapter<String>(
                requireContext(),
                R.layout.dropdown_item,
                extendedList
            ) {
                override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val view = convertView ?: LayoutInflater.from(context)
                        .inflate(R.layout.dropdown_item, parent, false)
                    val textView = view.findViewById<TextView>(R.id.tv_text)
                    textView.text = getItem(position)
                    return view
                }

                override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                    return getView(position, convertView, parent)
                }
            }
            binding.autoCompleteTextView.setAdapter(adapter)
        }

        binding.autoCompleteTextView.setOnItemClickListener{ _, _, position, _ ->
            val selected = binding.autoCompleteTextView.adapter.getItem(position).toString()
            if(selected == ADD_NEW_CATEGORY){
                showAddCategoryDialog()
            }else{
                viewModelCategory.setCategory(selected)
            }
        }
        return dialog
    }

    private fun showAddCategoryDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_category, null)
        val input = dialogView.findViewById<EditText>(R.id.tie_category)
        val btnAdd = dialogView.findViewById<Button>(R.id.btn_add_category)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        btnAdd.setOnClickListener{
           val newCategory = input.text.toString().trim()
           if(newCategory.isNotEmpty()){
               viewModelCategory.addCategory(newCategory)
               binding.autoCompleteTextView.setText(newCategory)
               dialog.dismiss()
           }else{
               input.error = "Category must be fill"
           }
        }

        dialog.show()
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val dialog = DatePickerDialog(requireContext(), { _, selectedYear, selectedMonth, selectedDay ->
            viewModel.onDateSelected(selectedYear, selectedMonth, selectedDay)
        }, year, month, day)

        dialog.show()
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    private fun observerViewModel() {
        viewModel.titleError.observe(this) { error ->
            binding.tilTitle.error = error
            binding.tilTitle.isErrorEnabled = error != null
        }

        viewModel.dateError.observe(this) { error ->
            binding.tilDate.error = error
            binding.tilDate.isErrorEnabled = error != null
        }
    }
}