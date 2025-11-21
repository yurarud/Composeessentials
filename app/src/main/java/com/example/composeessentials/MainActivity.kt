package com.example.composeessentials

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.composeessentials.data.Task
import com.example.composeessentials.data.TaskDatabase
import com.example.composeessentials.pizza.PizzaOrder
import com.example.composeessentials.tasks.TasksViewModel
import com.example.composeessentials.tasks.TasksViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val dao = TaskDatabase.getInstance(applicationContext).taskDao()
        val tasksViewModelFactory = TasksViewModelFactory(dao)

        setContent {
            ComposeEssentialsTheme {
                val tasksViewModel: TasksViewModel = viewModel(factory = tasksViewModelFactory)
                MyApp(tasksViewModel)
            }
        }
    }
}

@Composable
fun ComposeEssentialsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(),
        typography = Typography(),
        content = content
    )
}

enum class MainTab(val title: String) {
    Pizza("Pizza"),
    Tasks("Tasks")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyApp(tasksViewModel: TasksViewModel) {
    var selectedTab by remember { mutableStateOf(MainTab.Pizza) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Jetpack Compose Essentials") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // Вкладки
            TabRow(
                selectedTabIndex = selectedTab.ordinal
            ) {
                MainTab.values().forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        text = { Text(tab.title) }
                    )
                }
            }

            when (selectedTab) {
                MainTab.Pizza -> PizzaScreen(
                    onOrderConfirmed = { order ->
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "Замовлено: ${order.size} ${order.type}, " +
                                        "топінги: ${order.toppings.ifEmpty { setOf("немає") }.joinToString()}, " +
                                        "ціна: ${order.price()} грн"
                            )
                        }
                    },
                    onError = {
                        scope.launch {
                            snackbarHostState.showSnackbar("Будь ласка, оберіть тип піци")
                        }
                    }
                )

                MainTab.Tasks -> TasksScreen(
                    viewModel = tasksViewModel,
                    onTaskAdded = {
                        scope.launch {
                            snackbarHostState.showSnackbar("Завдання додано")
                        }
                    }
                )
            }
        }
    }
}

/* ------------------- Pizza Screen ------------------- */

@Composable
fun PizzaScreen(
    onOrderConfirmed: (PizzaOrder) -> Unit,
    onError: () -> Unit
) {
    var order by remember { mutableStateOf(PizzaOrder()) }

    val pizzaTypes = listOf("Маргарита", "Пепероні", "Гавайська", "Чотири сири")
    val toppings = listOf("Оливки", "Гриби", "Бекон", "Цибуля", "Помідори")
    val sizes = listOf("Small", "Medium", "Large")

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("Замовлення піци", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(16.dp))

            Text("Тип піци")
            Spacer(Modifier.height(8.dp))
            PizzaTypeSelector(
                options = pizzaTypes,
                selected = order.type,
                onSelectedChange = { order = order.copy(type = it) }
            )
            Spacer(Modifier.height(16.dp))

            Text("Додаткові інгредієнти")
            Spacer(Modifier.height(8.dp))
            ToppingsSelector(
                toppings = toppings,
                selected = order.toppings,
                onSelectedChange = { order = order.copy(toppings = it) }
            )
            Spacer(Modifier.height(16.dp))

            Text("Розмір")
            Spacer(Modifier.height(8.dp))
            SizeSelector(
                sizes = sizes,
                selected = order.size,
                onSelectedChange = { order = order.copy(size = it) }
            )

            Spacer(Modifier.height(16.dp))

            Text("Ціна: ${order.price()} грн", style = MaterialTheme.typography.titleMedium)
        }

        Button(
            onClick = {
                if (order.type.isBlank()) {
                    onError()
                } else {
                    onOrderConfirmed(order)
                }
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Підтвердити замовлення")
        }
    }
}

@Composable
fun PizzaTypeSelector(
    options: List<String>,
    selected: String,
    onSelectedChange: (String) -> Unit
) {
    Column {
        options.forEach { option ->
            val isSelected = option == selected
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectedChange(option) }
                    .padding(vertical = 4.dp)
            ) {
                RadioButton(
                    selected = isSelected,
                    onClick = { onSelectedChange(option) }
                )
                Text(
                    text = option,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
fun ToppingsSelector(
    toppings: List<String>,
    selected: Set<String>,
    onSelectedChange: (Set<String>) -> Unit
) {
    Column {
        toppings.forEach { topping ->
            val isChecked = topping in selected
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val newSet = selected.toMutableSet()
                        if (isChecked) newSet.remove(topping) else newSet.add(topping)
                        onSelectedChange(newSet)
                    }
                    .padding(vertical = 4.dp)
            ) {
                Checkbox(
                    checked = isChecked,
                    onCheckedChange = {
                        val newSet = selected.toMutableSet()
                        if (it) newSet.add(topping) else newSet.remove(topping)
                        onSelectedChange(newSet)
                    }
                )
                Text(
                    text = topping,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
fun SizeSelector(
    sizes: List<String>,
    selected: String,
    onSelectedChange: (String) -> Unit
) {
    Row {
        sizes.forEach { size ->
            val selectedSize = size == selected
            AssistChip(
                onClick = { onSelectedChange(size) },
                label = { Text(size) },
                modifier = Modifier.padding(end = 8.dp),
                leadingIcon = {
                    if (selectedSize) {
                        Text("✓")
                    }
                }
            )
        }
    }
}

/* ------------------- Tasks Screen ------------------- */

@Composable
fun TasksScreen(
    viewModel: TasksViewModel,
    onTaskAdded: () -> Unit
) {
    val tasks by viewModel.tasks.collectAsState()
    var text by remember { mutableStateOf("") }

    LaunchedEffect(viewModel.newTaskName) {
        text = viewModel.newTaskName
    }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize()
    ) {
        Text("Список завдань", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = text,
            onValueChange = {
                text = it
                viewModel.onNewTaskNameChange(it)
            },
            label = { Text("Нове завдання") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                viewModel.addTask {
                    onTaskAdded()
                }
                text = ""
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Save Task")
        }

        Spacer(Modifier.height(16.dp))

        TasksList(
            tasks = tasks,
            onTaskDoneChange = { task, done ->
                viewModel.setDone(task, done)
            },
            onDeleteTask = { task ->
                viewModel.deleteTask(task)
            }
        )
    }
}

@Composable
fun TasksList(
    tasks: List<Task>,
    onTaskDoneChange: (Task, Boolean) -> Unit,
    onDeleteTask: (Task) -> Unit
) {
    if (tasks.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Поки що немає завдань")
        }
    } else {
        LazyColumn {
            items(tasks, key = { it.id }) { task ->
                TaskItem(
                    task = task,
                    onTaskDoneChange = onTaskDoneChange,
                    onDeleteTask = onDeleteTask
                )
            }
        }
    }
}

@Composable
fun TaskItem(
    task: Task,
    onTaskDoneChange: (Task, Boolean) -> Unit,
    onDeleteTask: (Task) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isDone,
                onCheckedChange = { onTaskDoneChange(task, it) }
            )

            Text(
                text = task.name,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .weight(1f),
                textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
            )

            Text(
                text = "✕",
                modifier = Modifier
                    .clickable { onDeleteTask(task) }
                    .padding(start = 8.dp)
            )
        }
    }
}
