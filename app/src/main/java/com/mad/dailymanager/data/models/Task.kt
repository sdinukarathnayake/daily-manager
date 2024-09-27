package com.mad.dailymanager.data.models

data class Task(
    var taskId: String,
    var taskStatus: Boolean,
    var taskName: String,
    var taskPriority: String,
    var dueDate: Long,
    var dueTimeH: Int,
    var dueTimeM: Int,
    var reminderDate: Long,
    var reminderTimeH: Int,
    var reminderTimeM: Int
)