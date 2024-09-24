package com.mad.dailymanager

import android.content.Intent
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.mad.dailymanager.data.models.Task

class TaskDataAdapter(
    private var taskList: MutableList<Task>,
    private val onTaskStatusChanged: (taskList: MutableList<Task>) -> Unit
): RecyclerView.Adapter<TaskDataAdapter.TaskViewHolder>() {

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val taskStatusCheckBox: CheckBox = itemView.findViewById(R.id.taskStatusCheckBox)
        val textViewTaskName: TextView = itemView.findViewById(R.id.taskNameTextView)
        val taskPriorityView: ImageView = itemView.findViewById(R.id.taskPriorityView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.activity_task, parent, false)
        return TaskViewHolder(view)
    }


    override fun getItemCount(): Int {
        return taskList.size
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = taskList[position]

        holder.taskStatusCheckBox.isChecked = task.taskStatus
        holder.textViewTaskName.text = task.taskName

        // Set OnClickListener textViewTaskName
        holder.textViewTaskName.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, ViewTaskActivity::class.java)
            intent.putExtra("taskId", task.taskId)
            context.startActivity(intent)
        }

        //go to stop watch
        holder.taskPriorityView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, StopWatchActivity::class.java)
            intent.putExtra("taskId", task.taskId)
            context.startActivity(intent)
        }

        // strikethrough for already checked status
        if (task.taskStatus) {
            holder.textViewTaskName.paintFlags = holder.textViewTaskName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.textViewTaskName.paintFlags = holder.textViewTaskName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        // strikethrough for status changes & save
        holder.taskStatusCheckBox.setOnCheckedChangeListener { _, isChecked ->
            task.taskStatus = isChecked

            if (isChecked) {
                holder.textViewTaskName.paintFlags = holder.textViewTaskName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                holder.textViewTaskName.paintFlags = holder.textViewTaskName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }

            onTaskStatusChanged(taskList)
        }

        when (task.taskPriority) {
            "Low" -> {
                holder.taskPriorityView.setImageResource(R.drawable.start_circle_green)
            }
            "Medium" -> {
                holder.taskPriorityView.setImageResource(R.drawable.start_circle_yellow)
            }
            "High" -> {
                holder.taskPriorityView.setImageResource(R.drawable.start_circle_red)
            }
            else -> {
                holder.taskPriorityView.setImageResource(R.drawable.start_circle_blue)
            }
        }
    }
}