package ru.university.lab6

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment

class TaskDetailFragment : Fragment(R.layout.fragment_task_detail) {
    private val counter by lazy { ViewModelProvider(this)[CounterViewModel::class.java] }
    private var temporaryCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        counter.restore(savedInstanceState?.getInt(SAVED_COUNT) ?: 0)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val taskId = requireArguments().getInt(TASK_ID)
        view.findViewById<TextView>(R.id.task_title).setText(taskTitle(taskId))

        val savedLabel = view.findViewById<TextView>(R.id.saved_count)
        val temporaryLabel = view.findViewById<TextView>(R.id.temporary_count)
        fun renderCounts() {
            savedLabel.text = getString(R.string.saved_count, counter.count)
            temporaryLabel.text = getString(R.string.temporary_count, temporaryCount)
        }

        renderCounts()
        view.findViewById<View>(R.id.increment).setOnClickListener {
            counter.increment()
            temporaryCount++
            renderCounts()
        }
        view.findViewById<View>(R.id.back_to_list).setOnClickListener {
            NavHostFragment.findNavController(this).popBackStack()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(SAVED_COUNT, counter.count)
    }

    private companion object {
        const val SAVED_COUNT = "savedCount"
    }
}

class CounterViewModel : ViewModel() {
    private var initialized = false
    var count: Int = 0
        private set

    fun restore(savedCount: Int) {
        if (!initialized) {
            count = savedCount
            initialized = true
        }
    }

    fun increment() {
        count++
    }
}
