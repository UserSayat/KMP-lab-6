package ru.university.lab6

import androidx.annotation.StringRes

internal const val TASK_ID = "taskId"

internal data class Task(val id: Int, @StringRes val title: Int)

internal val tasks = listOf(
    Task(1, R.string.task_first),
    Task(2, R.string.task_second),
    Task(3, R.string.task_third),
    Task(4, R.string.task_fourth)
)

@StringRes
internal fun taskTitle(id: Int): Int =
    tasks.find { it.id == id }?.title ?: R.string.unknown_task
