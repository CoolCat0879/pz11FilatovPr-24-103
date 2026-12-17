package com.example.pz11filatovpr_24_103

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.CalendarContract
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pz11filatovpr_24_103.ui.theme.Pz11FilatovPr_24_103Theme
import kotlinx.coroutines.launch

val AppFont = FontFamily(Font(R.font.my_font))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Pz11FilatovPr_24_103Theme {
                TaskScreen()
            }
        }
    }
}

@Composable
fun TaskScreen() {
    var taskName by remember { mutableStateOf("") }
    val tasks = remember { mutableStateListOf<Task>() }
    var nextId by remember { mutableIntStateOf(1) }
    val completedCount = tasks.count { it.completed }

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val maxLength = 100

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Мои задачи",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = AppFont
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = taskName,
                onValueChange = { if (it.length <= maxLength) taskName = it },
                label = { Text("Введите задачу") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (taskName.isBlank()) {
                        scope.launch {
                            snackbarHostState.showSnackbar("Нельзя добавить пустую задачу")
                        }
                    } else {
                        tasks.add(Task(id = nextId, title = taskName.trim()))
                        nextId++
                        taskName = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Добавить задачу")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Выполнено: $completedCount из ${tasks.size}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tasks, key = { it.id }) { task ->
                    TaskItem(
                        task = task,
                        onCheckedChange = { checked ->
                            val index = tasks.indexOfFirst { it.id == task.id }
                            if (index != -1) {
                                tasks[index] = task.copy(completed = checked)
                            }
                        },
                        onDelete = {
                            tasks.removeAll { it.id == task.id }
                        },
                        onCalendar = {
                            addEventToCalendar(context, task.title)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TaskItem(
    task: Task,
    onCheckedChange: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onCalendar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.completed,
                onCheckedChange = onCheckedChange
            )

            Text(
                text = task.title,
                modifier = Modifier.weight(1f),
                fontFamily = AppFont,
                textDecoration = if (task.completed) {
                    TextDecoration.LineThrough
                } else {
                    TextDecoration.None
                }
            )

            TextButton(onClick = onCalendar) {
                Text("Календарь")
            }

            TextButton(onClick = onDelete) {
                Text("Удалить")
            }
        }
    }
}

fun addEventToCalendar(context: Context, title: String) {
    val beginTime = System.currentTimeMillis()
    val endTime = beginTime + 60 * 60 * 1000
    val intent = Intent(Intent.ACTION_INSERT).apply {
        data = CalendarContract.Events.CONTENT_URI
        putExtra(CalendarContract.Events.TITLE, title)
        putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, beginTime)
        putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endTime)
        putExtra(CalendarContract.Events.DESCRIPTION, "Задача из списка задач")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}