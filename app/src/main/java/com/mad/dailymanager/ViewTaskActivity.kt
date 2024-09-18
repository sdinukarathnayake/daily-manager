package com.mad.dailymanager

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CalendarView
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.TimePicker
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mad.dailymanager.data.models.Task
import java.util.Calendar

class ViewTaskActivity : AppCompatActivity() {

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var gson: Gson
    private var selectedDueDateInMillis: Long = 0
    private var selectedReminderDateInMillis: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_view_task)


        sharedPreferences = getSharedPreferences("TaskPrefs", MODE_PRIVATE)
        gson = Gson()

        //back to home
        val backButton: TextView = findViewById(R.id.backToHomeTextView)
        backButton.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()
        }

        val taskList = getTaskListFromPreferences()

        //getting task name from home screen
        val taskId = intent.getStringExtra("taskId")
        val searchedTask = taskList.find { it.taskId == taskId }

        //link with design
        val editTextTaskName = findViewById<EditText>(R.id.taskNameEditText)
        val spinnerTaskPriority = findViewById<Spinner>(R.id.prioritySpinner)
        val dueDateCalendarView = findViewById<CalendarView>(R.id.dueDateCalendarView)
        val dueTimePickerView = findViewById<TimePicker>(R.id.timePickerDueTime)
        val reminderDateCalendarView = findViewById<CalendarView>(R.id.reminderCalendarView)
        val reminderTimePickerView = findViewById<TimePicker>(R.id.timePickerReminderTime)

        val updateImageView = findViewById<ImageView>(R.id.updateImageView)
        val deleteImageView = findViewById<ImageView>(R.id.deleteImageView)

        //priority spinner values
        val priorities = arrayOf("Select Priority", "None", "Low", "Medium", "High")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, priorities)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        //time picker to 24Hrs
        dueTimePickerView.setIs24HourView(true)
        reminderTimePickerView.setIs24HourView(true)

        // Set the adapter for the spinner first
        spinnerTaskPriority.adapter = adapter

        //view selected task
        if (searchedTask != null) {
            val searchedTaskId: String = searchedTask.taskName
            editTextTaskName.setText(searchedTaskId)

            val taskPriority = searchedTask.taskPriority
            val priorityIndex = priorities.indexOf(taskPriority)

            if (priorityIndex >= 0) {
                spinnerTaskPriority.setSelection(priorityIndex)
            }

            dueDateCalendarView.date = searchedTask.dueDate
            dueTimePickerView.hour = searchedTask.dueTimeH
            dueTimePickerView.minute = searchedTask.dueTimeM

            reminderDateCalendarView.date = searchedTask.reminderDate
            reminderTimePickerView.hour = searchedTask.reminderTimeH
            reminderTimePickerView.minute = searchedTask.reminderTimeM
        } else {
            val searchedTaskName = "Not found" // assuming this is a String
            editTextTaskName.setText(searchedTaskName)
        }

        //selected calender date - due date
        dueDateCalendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val calendar = Calendar.getInstance()
            calendar.set(year, month, dayOfMonth)
            selectedDueDateInMillis = calendar.timeInMillis
        }

        //selected calender date - reminder date
        reminderDateCalendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val calendar = Calendar.getInstance()
            calendar.set(year, month, dayOfMonth)
            selectedReminderDateInMillis = calendar.timeInMillis
        }


        //update task details
        updateImageView.setOnClickListener {
            //get inputs from layout
            val updatedTaskName = editTextTaskName.text.toString()
            val updatedPriority = spinnerTaskPriority.selectedItem.toString()
            val updatedDueDate = selectedDueDateInMillis
            val updatedDueTimeH = dueTimePickerView.hour
            val updatedDueTimeM = dueTimePickerView.minute
            val updatedReminderDate = selectedReminderDateInMillis
            val updatedReminderTimeH = reminderTimePickerView.hour
            val updatedReminderTimeM = reminderTimePickerView.minute

            // update task details
            if (searchedTask != null) {
                searchedTask.taskName = updatedTaskName
                searchedTask.taskPriority = updatedPriority
                searchedTask.dueDate = updatedDueDate
                searchedTask.dueTimeH = updatedDueTimeH
                searchedTask.dueTimeM = updatedDueTimeM
                searchedTask.reminderDate = updatedReminderDate
                searchedTask.reminderTimeH = updatedReminderTimeH
                searchedTask.reminderTimeM = updatedReminderTimeM

                // save updated task
                saveTaskListToPreferences(taskList)

                Toast.makeText(this, "Task Updated Successfully", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, HomeActivity::class.java)
                startActivity(intent)
                finish()

            } else {
                Toast.makeText(this, "Task Not Found", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, HomeActivity::class.java)
                startActivity(intent)
                finish()
            }
        }

        //delete task details
        deleteImageView.setOnClickListener {
            if (taskId != null) {
                deleteTaskFromPreferences(taskId)
            }
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    //save data to shared preferences
    private fun saveTaskListToPreferences(taskList: MutableList<Task>) {
        val editor = sharedPreferences.edit()
        val json = gson.toJson(taskList)
        editor.putString("taskList", json)
        editor.apply()
    }


    //data read from shared preferences
    private fun getTaskListFromPreferences(): MutableList<Task> {
        val json = sharedPreferences.getString("taskList", null)
        val type = object : TypeToken<MutableList<Task>>() {}.type
        return if (json != null) {
            gson.fromJson(json, type)
        } else {
            mutableListOf()
        }
    }

    //delete task
    private fun deleteTaskFromPreferences(taskId: String) {
        val json = sharedPreferences.getString("taskList", null)
        val type = object : TypeToken<MutableList<Task>>() {}.type
        val taskList: MutableList<Task> = if (json != null) {
            gson.fromJson(json, type)
        } else {
            mutableListOf()
        }

        val taskToRemove = taskList.find { it.taskId == taskId }
        if (taskToRemove != null) {
            taskList.remove(taskToRemove)

            val editor = sharedPreferences.edit()
            val updatedJson = gson.toJson(taskList)
            editor.putString("taskList", updatedJson)
            editor.apply()

            Toast.makeText(this, "Task Deleted Successfully", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}