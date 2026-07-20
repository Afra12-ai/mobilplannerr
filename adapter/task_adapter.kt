package com.example.mobileplaner.adapter.task_adapter
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mobileplaner.R
import com.example.mobileplaner.model.Task
import com.google.android.material.checkbox.MaterialCheckBox

class TaskAdapter(
    private val taskList: MutableList<Task>,//dinamik bi liste
    private val onTaskChanged: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titleText: TextView = view.findViewById(R.id.taskTitleText)
        val timeText: TextView = view.findViewById(R.id.taskTimeText)
        val checkBox: MaterialCheckBox = view.findViewById(R.id.taskCheckBox)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = taskList[position]

        holder.titleText.text = task.title
        holder.timeText.text = task.timeRange

        // Dinleyiciyi temizle ki isChecked atandığında tetikleme yapmasın
        holder.checkBox.setOnCheckedChangeListener(null)
        holder.checkBox.isChecked = task.isComplated

        // Üstünü çizme efekti (Tamamlandıysa üstünü çiz)
        applyStrikeThrough(holder.titleText, task.isComplated)

        // CheckBox tıklandığında veriyi güncelle ve kaydet
        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            task.isComplated = isChecked
            applyStrikeThrough(holder.titleText, isChecked)
            onTaskChanged(task)
        }
    }

    override fun getItemCount(): Int = taskList.size

    fun addTask(newTask: Task) {
        taskList.add(0, newTask) // En başa ekler
        notifyItemInserted(0)
        onTaskChanged(newTask)
    }
    fun removeTask(position: Int) {
        if (position >= 0 && position < taskList.size) {
            val task = taskList.removeAt(position)
            notifyItemRemoved(position)
            onTaskChanged(task)
        }
    }
    fun updateTaskList(newTaskList: List<Task>) {
        taskList.clear()
        taskList.addAll(newTaskList)
        notifyDataSetChanged() // Adaptöre "Liste tamamen değişti, ekranı baştan çiz" diyoruz
    }

    private fun applyStrikeThrough(textView: TextView, isCompleted: Boolean) {
        if (isCompleted) {
            textView.paintFlags = textView.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            textView.alpha = 0.5f
        } else {
            textView.paintFlags = textView.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            textView.alpha = 1.0f
        }
    }
}