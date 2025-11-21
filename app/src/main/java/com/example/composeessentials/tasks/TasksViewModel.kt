package com.example.composeessentials.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.composeessentials.data.Task
import com.example.composeessentials.data.TaskDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TasksViewModel(
    private val dao: TaskDao
) : ViewModel() {

    val tasks: StateFlow<List<Task>> =
        dao.getAll()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    var newTaskName: String = ""
        private set

    fun onNewTaskNameChange(value: String) {
        newTaskName = value
    }

    fun addTask(onAdded: () -> Unit = {}) {
        val name = newTaskName.trim()
        if (name.isEmpty()) return
        viewModelScope.launch {
            dao.insert(Task(name = name))
            newTaskName = ""
            onAdded()
        }
    }

    fun setDone(task: Task, done: Boolean) {
        viewModelScope.launch {
            dao.update(task.copy(isDone = done))
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            dao.delete(task)
        }
    }
}

class TasksViewModelFactory(
    private val dao: TaskDao
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TasksViewModel::class.java)) {
            return TasksViewModel(dao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
