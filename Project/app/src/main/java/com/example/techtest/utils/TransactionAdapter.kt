package com.example.techtest.utils

import android.graphics.Color
import android.icu.text.Transliterator.Position
import android.media.Image
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.view.menu.MenuView.ItemView
import androidx.recyclerview.widget.RecyclerView
import com.example.techtest.R
import com.example.techtest.databinding.ItemTransactionBinding
import com.example.techtest.model.data.Transaction

class TransactionAdapter: RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    private  val transactions = mutableListOf<Transaction>()

    fun submitList(newTransaction: List<Transaction>){
        transactions.clear()
        transactions.addAll(newTransaction)
        notifyDataSetChanged()
    }

    inner class TransactionViewHolder(private val binding: ItemTransactionBinding): RecyclerView.ViewHolder(binding.root){
        fun bind(transaction: Transaction){
            binding.tvTitle.text = transaction.title
            binding.tvDate.text = transaction.date
            binding.tvCategory.text = transaction.category

            if(transaction.type == "income"){
                binding.tvAmmount.text = "+Rp${transaction.amount}"
                binding.tvAmmount.setTextColor(Color.parseColor("#4fa853"))
                binding.ivIcon.setImageResource(R.drawable.ic_green_arrow)
            }

            else{
                binding.tvAmmount.text = "-Rp${transaction.amount}"
                binding.tvAmmount.setTextColor(Color.parseColor("#FF0000"))
                binding.ivIcon.setImageResource(R.drawable.ic_red_arrow)
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TransactionAdapter.TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionAdapter.TransactionViewHolder, position: Int) {
        val transaction = transactions[position]
        holder.bind(transaction)
    }

    override fun getItemCount(): Int = transactions.size

    fun getTransactionAt(position: Int): Transaction{
        return transactions[position]
    }
}