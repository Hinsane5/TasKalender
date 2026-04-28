package com.example.techtest.utils

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.techtest.R
import com.example.techtest.databinding.ItemTaskBinding
import com.example.techtest.model.data.Task

class TaskAdapter: RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    private val tasks = mutableListOf<Task>()

    var onCheckChanged: ((Task, Boolean) -> Unit)? = null
    var onTaskLongClick: ((Task) -> Unit)? = null

    fun submitList(newTasks: List<Task>){
        tasks.clear()
        tasks.addAll(newTasks)
        notifyDataSetChanged()
    }

    inner class TaskViewHolder(private val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(task: Task){
            binding.tvTitle.text = task.title
            binding.tvDate.text = task.date
            binding.cbDone.isChecked = task.isDone
        }

        init {
            itemView.setOnLongClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val task = tasks[position]
                    onTaskLongClick?.invoke(task)
                }
                true
            }

            binding.cbDone.setOnCheckedChangeListener { _, isChecked ->
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val task = tasks[position]
                    onCheckChanged?.invoke(task, isChecked)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.bind(task)
    }


    override fun getItemCount(): Int = tasks.size
}