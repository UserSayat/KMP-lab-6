package ru.university.lab6

import androidx.compose.ui.window.ComposeUIViewController
import platform.Foundation.NSUserDefaults

fun MainViewController() = ComposeUIViewController {
    val preferences = NSUserDefaults.standardUserDefaults
    Lab6App(
        loadCounter = { taskId -> preferences.integerForKey("counter.$taskId").toInt() },
        saveCounter = { taskId, count -> preferences.setInteger(count.toLong(), forKey = "counter.$taskId") }
    )
}
