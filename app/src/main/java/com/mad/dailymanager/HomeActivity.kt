package com.mad.dailymanager

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mad.dailymanager.data.models.Task

class HomeActivity : AppCompatActivity() {

    private lateinit var taskAdapter: TaskDataAdapter
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var gson: Gson

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)

        //link with layout
        val recyclerViewTasks:RecyclerView = findViewById(R.id.rvList)
        val addNewTask:Button = findViewById(R.id.addNewTaskButton)
        val emptyTaskTextView = findViewById<TextView>(R.id.emptyTaskTextView)


        sharedPreferences = getSharedPreferences("TaskPrefs", Context.MODE_PRIVATE)
        gson = Gson()

        val taskList = getTaskListFromPreferences()

        // Check if taskList is empty
        if (taskList.isEmpty()) {
            emptyTaskTextView.isEnabled = true
            Toast.makeText(this, "No records available", Toast.LENGTH_SHORT).show()
        }

        //code sets  adapter to the RecyclerView
        recyclerViewTasks.layoutManager = LinearLayoutManager(this)
        taskAdapter = TaskDataAdapter(taskList) { updatedTaskList ->
            saveTaskListToPreferences(updatedTaskList)
        }
        recyclerViewTasks.adapter = taskAdapter


        //create new task
        addNewTask.setOnClickListener {
            val intent = Intent(this, CreateTaskActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun getTaskListFromPreferences(): MutableList<Task> {
        val json = sharedPreferences.getString("taskList", null)
        val type = object : TypeToken<MutableList<Task>>() {}.type
        return if (json != null) {
            gson.fromJson(json, type)
        } else {
            mutableListOf()
        }
    }

    private fun saveTaskListToPreferences(taskList: MutableList<Task>) {
        val editor = sharedPreferences.edit()
        val json = gson.toJson(taskList)
        editor.putString("taskList", json)
        editor.apply()
    }
}