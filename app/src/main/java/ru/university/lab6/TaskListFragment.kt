package ru.university.lab6

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.GridLayout
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.NavHostFragment

class TaskListFragment : Fragment(R.layout.fragment_task_list) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<View>(R.id.open_compose).setOnClickListener {
            startActivity(Intent(requireContext(), ComposeActivity::class.java))
        }

        val grid = view.findViewById<GridLayout>(R.id.task_grid)
        tasks.forEach { task ->
            val button = AppCompatButton(requireContext()).apply {
                setText(task.title)
                setAllCaps(false)
                setOnClickListener {
                    val arguments = Bundle().apply { putInt(TASK_ID, task.id) }
                    NavHostFragment.findNavController(this@TaskListFragment)
                        .navigate(R.id.open_task_detail, arguments)
                }
            }

            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            }
            grid.addView(button, params)
        }
    }
}
