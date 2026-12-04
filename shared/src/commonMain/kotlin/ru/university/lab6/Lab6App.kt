package ru.university.lab6

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import ru.university.lab6.resources.Res
import ru.university.lab6.resources.back_to_list
import ru.university.lab6.resources.compose_tasks
import ru.university.lab6.resources.increment
import ru.university.lab6.resources.open_views
import ru.university.lab6.resources.saved_count
import ru.university.lab6.resources.task_first
import ru.university.lab6.resources.task_fourth
import ru.university.lab6.resources.task_second
import ru.university.lab6.resources.task_third
import ru.university.lab6.resources.temporary_count
import ru.university.lab6.resources.unknown_task

@Serializable
private data object TaskListRoute

@Serializable
private data class TaskDetailRoute(val taskId: Int)

private val taskTitles: Map<Int, StringResource> = mapOf(
    1 to Res.string.task_first,
    2 to Res.string.task_second,
    3 to Res.string.task_third,
    4 to Res.string.task_fourth
)

private val lightColors = lightColorScheme(
    primary = Color(0xFF365B9D),
    onPrimary = Color.White,
    background = Color(0xFFF7F9FF),
    onBackground = Color(0xFF182033),
    surface = Color(0xFFF7F9FF),
    onSurface = Color(0xFF182033)
)

private val darkColors = darkColorScheme(
    primary = Color(0xFFAEC7FF),
    onPrimary = Color(0xFF123061),
    background = Color(0xFF101622),
    onBackground = Color(0xFFDFE7FA),
    surface = Color(0xFF101622),
    onSurface = Color(0xFFDFE7FA)
)

@Composable
fun Lab6App(
    columns: Int? = null,
    screenPadding: Dp? = null,
    onOpenViews: (() -> Unit)? = null,
    loadCounter: (taskId: Int) -> Int = { 0 },
    saveCounter: (taskId: Int, count: Int) -> Unit = { _, _ -> }
) {
    val navController = rememberNavController()
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColors else lightColors) {
        Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { insets ->
            BoxWithConstraints(Modifier.fillMaxSize().padding(insets)) {
                val listColumns = columns ?: if (maxWidth < 600.dp) 1 else 2
                val padding = screenPadding ?: if (maxWidth > maxHeight) 12.dp else 20.dp
                NavHost(
                    navController = navController,
                    startDestination = TaskListRoute,
                    modifier = Modifier.fillMaxSize(),
                    enterTransition = { EnterTransition.None },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { ExitTransition.None }
                ) {
                    composable<TaskListRoute> {
                        TaskList(listColumns, padding, onOpenViews) { id ->
                            navController.navigate(TaskDetailRoute(id))
                        }
                    }
                    composable<TaskDetailRoute> { entry ->
                        val id = entry.toRoute<TaskDetailRoute>().taskId
                        TaskDetail(
                            taskId = id,
                            padding = padding,
                            initialCount = { loadCounter(id) },
                            onCountChanged = { count -> saveCounter(id, count) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskList(
    columns: Int,
    padding: Dp,
    onOpenViews: (() -> Unit)?,
    onTaskClick: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(top = padding),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(Res.string.compose_tasks),
            modifier = Modifier.padding(horizontal = padding),
            style = MaterialTheme.typography.headlineSmall
        )
        if (onOpenViews != null) {
            OutlinedButton(
                onClick = onOpenViews,
                modifier = Modifier.fillMaxWidth().padding(horizontal = padding)
            ) {
                Text(stringResource(Res.string.open_views))
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(start = padding, end = padding, bottom = padding),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(taskTitles.keys.toList(), key = { it }) { id ->
                Button(onClick = { onTaskClick(id) }) {
                    Text(stringResource(taskTitles.getValue(id)))
                }
            }
        }
    }
}

@Composable
private fun TaskDetail(
    taskId: Int,
    padding: Dp,
    initialCount: () -> Int,
    onCountChanged: (Int) -> Unit,
    onBack: () -> Unit
) {
    var savedCount by rememberSaveable(taskId) { mutableIntStateOf(initialCount()) }
    var temporaryCount by remember(taskId) { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(padding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(taskTitles[taskId] ?: Res.string.unknown_task),
            style = MaterialTheme.typography.headlineSmall
        )
        Text(stringResource(Res.string.saved_count, savedCount))
        Text(stringResource(Res.string.temporary_count, temporaryCount))
        Button(onClick = {
            savedCount++
            temporaryCount++
            onCountChanged(savedCount)
        }) {
            Text(stringResource(Res.string.increment))
        }
        OutlinedButton(onClick = onBack) {
            Text(stringResource(Res.string.back_to_list))
        }
    }
}
