package com.mad.dailymanager

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mad.dailymanager.data.models.Task
import com.mad.dailymanager.databinding.ActivityStopWatchBinding
import java.util.Date
import java.util.Timer
import java.util.TimerTask

class StopWatchActivity : AppCompatActivity() {

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var gson: Gson

    lateinit var binding: ActivityStopWatchBinding
    lateinit var dataHelper: DataHelper

    private val timer = Timer()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityStopWatchBinding.inflate(layoutInflater)
        setContentView(binding.root)
        dataHelper = DataHelper(applicationContext)

        binding.startButton.setOnClickListener{startStopAction()}
        binding.resetButton.setOnClickListener{resetAction()}

        if(dataHelper.timerCounting())
        {
            startTimer()
        }
        else
        {
            stopTimer()
            if(dataHelper.startTime() != null && dataHelper.stopTime() != null)
            {
                val time = Date().time - calcRestartTime().time
                binding.timeTV.text = timeStringFromLong(time)
            }
        }

        //refresh screen
        timer.schedule(TimeTask(), 0, 500)


        sharedPreferences = getSharedPreferences("TaskPrefs", Context.MODE_PRIVATE)
        gson = Gson()

        val taskList = getTaskListFromPreferences()

        //link with design
        val textViewTaskName: TextView = findViewById(R.id.taskName)

        //getting task name from home screen
        val taskId = intent.getStringExtra("taskId")
        val searchedTask = taskList.find { it.taskId == taskId }

        //searing details from array and display
        if (searchedTask != null) {
            textViewTaskName.text = searchedTask.taskName
        } else {
            textViewTaskName.text = buildString {append("Not found")}
        }

        // back button
        val btnBack = findViewById<TextView>(R.id.backToHomeTextView)
        btnBack.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private inner class TimeTask: TimerTask(){
        override fun run() {
            if(dataHelper.timerCounting()){
                val time = Date().time - dataHelper.startTime()!!.time
                binding.timeTV.text = timeStringFromLong(time)
            }
        }
    }

    private fun resetAction() {
        dataHelper.setStartTime(null)
        dataHelper.setStopTime(null)
        stopTimer()
        binding.timeTV.text = timeStringFromLong(0)
    }

    private fun timeStringFromLong(ms: Long): String {
        val seconds = (ms / 1000) % 60
        val minutes = (ms / (1000 * 60) % 60)
        val hours = (ms / (1000 * 60 * 60) % 24)

        return makeTimeString(hours, minutes, seconds)
    }

    @SuppressLint("DefaultLocale")
    private fun makeTimeString(hours: Long, minutes: Long, seconds: Long): String {
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    private fun stopTimer() {
        dataHelper.setTimerCounting(false)
        binding.startButton.text = getString(R.string.btn_start)
        binding.startButton.setBackgroundColor(Color.parseColor("#4CAF50"))
    }

    private fun startTimer() {
        dataHelper.setTimerCounting(true)
        binding.startButton.text = getString(R.string.btn_stop)
        binding.startButton.setBackgroundColor(Color.parseColor("#E91E63"))
    }

    private fun startStopAction() {
        if (dataHelper.timerCounting()) {
            dataHelper.setStopTime(Date())
            stopTimer()
        } else {
            if (dataHelper.stopTime() != null) {
                dataHelper.setStartTime(calcRestartTime())
                dataHelper.setStopTime(null)
            } else {
                dataHelper.setStartTime(Date())
            }
            startTimer()
        }
    }

    private fun calcRestartTime(): Date {
        val diff = dataHelper.startTime()!!.time - dataHelper.stopTime()!!.time
        return Date(System.currentTimeMillis() + diff)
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


}