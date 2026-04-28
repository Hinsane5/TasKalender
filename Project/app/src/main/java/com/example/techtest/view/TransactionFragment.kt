package com.example.techtest.view

import android.content.ClipData.Item
import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.techtest.R
import com.example.techtest.databinding.FragmentTransactionBinding
import com.example.techtest.model.repository.CategoryRepository
import com.example.techtest.model.repository.TaskRepository
import com.example.techtest.model.repository.TransactionRepository
import com.example.techtest.utils.CategoryViewModelFactory
import com.example.techtest.utils.TaskViewModelFactory
import com.example.techtest.utils.TransactionAdapter
import com.example.techtest.utils.TransactionViewModelFactory
import com.example.techtest.view_model.CategoryViewModel
import com.example.techtest.view_model.TaskViewModel
import com.example.techtest.view_model.TransactionViewModel
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry

class TransactionFragment : Fragment() {

    private lateinit var binding: FragmentTransactionBinding
    private lateinit var transactionAdapter: TransactionAdapter
    private val viewModel: TransactionViewModel by lazy {
        val repository = TransactionRepository()
        val factory = TransactionViewModelFactory(repository)
        ViewModelProvider(requireActivity(), factory)[TransactionViewModel::class.java]
    }

    private lateinit var pieChart: PieChart

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentTransactionBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        transactionAdapter = TransactionAdapter()
        binding.recyclerView.adapter = transactionAdapter
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        pieChart = binding.pieChart

        viewModel.totalIncome.observe(viewLifecycleOwner) { income ->
            viewModel.totalExpense.observe(viewLifecycleOwner) { expense ->
                setupPieChart(income, expense)
            }
        }

        viewModel.allTranscations.observe(viewLifecycleOwner){transactions ->
            transactionAdapter.submitList(transactions)
        }

        binding.fabAddTask.setOnClickListener{
            showAddTransactionDialog()
        }

        viewModel.totalIncome.observe(viewLifecycleOwner){income ->
            binding.tvIncome.text = "+Rp ${income}"
        }

        viewModel.totalExpense.observe(viewLifecycleOwner){expense ->
            binding.tvOutcome.text = "-Rp ${expense}"
        }

        viewModel.balance.observe(viewLifecycleOwner){balance ->
            binding.tvBalance.text = "Rp ${balance}"
        }

        val itemTouchHelper = object: ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT){
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                if(position != RecyclerView.NO_POSITION){
                    val item = transactionAdapter.getTransactionAt(position)
                    viewModel.deleteTransaction(item)

                }
            }
        }

        ItemTouchHelper(itemTouchHelper).attachToRecyclerView(binding.recyclerView)

    }

    fun showAddTransactionDialog(){
        val dialog = TransactionPopup()
        dialog.show(parentFragmentManager, "AddTransactionDialog")
    }

    private fun setupPieChart(income: Double, expense: Double) {
        val entries = ArrayList<PieEntry>()
        if (income > 0) entries.add(PieEntry(income.toFloat(), "Income"))
        if (expense > 0) entries.add(PieEntry(expense.toFloat(), "Expense"))

        val dataSet = PieDataSet(entries, "")
        dataSet.colors = listOf(
            Color.parseColor("#AFDC8F"),
            Color.parseColor("#DB615B")
        )

        val data = PieData(dataSet)
        data.setDrawValues(false)

        pieChart.data = data
        pieChart.setUsePercentValues(true)
        pieChart.isDrawHoleEnabled = false
        pieChart.description.isEnabled = false
        pieChart.legend.isEnabled = false
        pieChart.setDrawEntryLabels(false)
        pieChart.invalidate()
    }


}