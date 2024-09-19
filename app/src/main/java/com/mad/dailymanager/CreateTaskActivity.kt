package com.mad.dailymanager

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import android.app.DatePickerDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.widget.DatePicker
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mad.dailymanager.data.models.Task
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

class CreateTaskActivity : AppCompatActivity() {

    // Date and Time storage
    private var dueDateInMillis: Long = 0
    private var dueTimePickerH: Int = 0
    private var dueTimePickerM: Int = 0
    private var reminderDateInMillis: Long = 0
    private var reminderTimePickerH: Int = 0
    private var reminderTimePickerM: Int = 0

    // Access to SharedPreferences & Gson
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var gson: Gson

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_create_task)

        // Initialize SharedPreferences and Gson
        sharedPreferences = getSharedPreferences("TaskPrefs", MODE_PRIVATE)
        gson = Gson()

        // Linking layout elements
        val backButton: TextView = findViewById(R.id.backToHomeTextView)
        val editTextTaskName = findViewById<EditText>(R.id.taskNameEditText)
        val spinnerTaskPriority = findViewById<Spinner>(R.id.prioritySpinner)
        val dueDateButton = findViewById<Button>(R.id.dueDateButton)
        val dueTimeButton = findViewById<Button>(R.id.dueTimeButton)
        val reminderDateButton = findViewById<Button>(R.id.reminderDateButton)
        val reminderTimeButton = findViewById<Button>(R.id.reminderTimeButton)
        val btnAddNewTask = findViewById<Button>(R.id.addTaskButton)

        // Back to home
        backButton.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()
        }

        //new random taskId creation (7 digit)
        fun generateSvenDigitRandomNumber(): Int {
            val min = 1000000
            val max = 9999999

            return Random.nextInt(min, max + 1)
        }

        // Create a Notification Channel
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Reminder Channel"
            val descriptionText = "Channel for Task Reminder"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(channelID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }


        // Create new task
        btnAddNewTask.setOnClickListener {
            val taskId = generateSvenDigitRandomNumber().toString()
            val taskName = editTextTaskName.text.toString()
            val taskPriority = spinnerTaskPriority.selectedItem.toString()
            val dueDate = dueDateInMillis
            val dueTimeH = dueTimePickerH
            val dueTimeM = dueTimePickerM
            val reminderDate = reminderDateInMillis
            val reminderTimeH = reminderTimePickerH
            val reminderTimeM = reminderTimePickerM

            val taskList = getTaskListFromPreferences()

            // Create a new task object
            val task = Task(taskId, false, taskName,taskPriority, dueDate, dueTimeH, dueTimeM, reminderDate, reminderTimeH, reminderTimeM)
            taskList.add(task)

            saveTaskListToPreferences(taskList)

            val reminderTime = Calendar.getInstance().apply {
                timeInMillis = reminderDateInMillis
                set(Calendar.HOUR_OF_DAY, reminderTimePickerH)
                set(Calendar.MINUTE, reminderTimePickerM)
            }.timeInMillis

            scheduleNotification(reminderTime, taskName, "Reminder for $taskName")
        }

        // Getting date for dueDate
        dueDateButton.setOnClickListener {
            val c = Calendar.getInstance()
            val mYear = c.get(Calendar.YEAR)
            val mMonth = c.get(Calendar.MONTH)
            val mDay = c.get(Calendar.DAY_OF_MONTH)

            // Initialize date picker dialog
            val datePickerDialog = DatePickerDialog(
                this,
                { _: DatePicker, year: Int, monthOfYear: Int, dayOfMonth: Int ->

                    val calendar = Calendar.getInstance()
                    calendar.set(year, monthOfYear, dayOfMonth)
                    dueDateInMillis = calendar.timeInMillis

                    dueDateButton.text = "$dayOfMonth/${monthOfYear + 1}/$year"
                },
                mYear, mMonth, mDay
            )
            datePickerDialog.show()
        }


        // Getting time for dueTime
        dueTimeButton.setOnClickListener {
            val calendar = Calendar.getInstance()
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            val timePickerDialog = TimePickerDialog(this,
                { _, selectedHour, selectedMinute ->
                    dueTimePickerH = selectedHour
                    dueTimePickerM = selectedMinute

                    // Format the time
                    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                    calendar.set(Calendar.HOUR_OF_DAY, selectedHour)
                    calendar.set(Calendar.MINUTE, selectedMinute)
                    dueTimeButton.text = timeFormat.format(calendar.time)
                },
                hour, minute, true // Yes 24 hour time
            )
            timePickerDialog.setTitle("Select Time")
            timePickerDialog.show()
        }

    // Getting date for reminder
    reminderDateButton.setOnClickListener {
        val c = Calendar.getInstance()
        val mYear = c.get(Calendar.YEAR)
        val mMonth = c.get(Calendar.MONTH)
        val mDay = c.get(Calendar.DAY_OF_MONTH)

        // Initialize date picker dialog
        val datePickerDialog = DatePickerDialog(
            this,
            { _: DatePicker, year: Int, monthOfYear: Int, dayOfMonth: Int ->

                val calendar = Calendar.getInstance()
                calendar.set(year, monthOfYear, dayOfMonth)
                reminderDateInMillis = calendar.timeInMillis
                reminderDateButton.text = "$dayOfMonth/${monthOfYear + 1}/$year"
            },
            mYear, mMonth, mDay
        )
        datePickerDialog.show()
    }


    // Getting time for reminder
    reminderTimeButton.setOnClickListener {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(this,
            { _, selectedHour, selectedMinute ->
                reminderTimePickerH = selectedHour
                reminderTimePickerM = selectedMinute

                // Format the time
                val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                calendar.set(Calendar.HOUR_OF_DAY, selectedHour)
                calendar.set(Calendar.MINUTE, selectedMinute)
                reminderTimeButton.text = timeFormat.format(calendar.time)
            },
            hour, minute, true // Yes 24 hour time
        )
        timePickerDialog.setTitle("Select Time")
        timePickerDialog.show()
    }
}

    private fun saveTaskListToPreferences(taskList: MutableList<Task>) {
        val editor = sharedPreferences.edit()
        val json = gson.toJson(taskList)
        editor.putString("taskList", json)
        editor.apply()

        // Display toast message when data is saved
        Toast.makeText(this, "Task list saved successfully", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        finish()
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

    private fun scheduleNotification(reminderTime: Long, title: String, message: String) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

        try {
            // Create an Intent for the Notification receiver
            val intent = Intent(applicationContext, Notification::class.java)
            intent.putExtra(titleExtra, title)
            intent.putExtra(messageExtra, message)

            // Create a PendingIntent for the AlarmManager
            val pendingIntent = PendingIntent.getBroadcast(
                applicationContext,
                notificationID,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Schedule the exact alarm
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                reminderTime,
                pendingIntent
            )
        } catch (e: SecurityException) {
            Toast.makeText(this, "Unable to schedule exact alarms due to security restrictions.", Toast.LENGTH_LONG).show()
        }
    }

}
