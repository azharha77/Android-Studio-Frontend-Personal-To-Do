package com.example.dailytaskmanager

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class Task(
    val title: String,
    val deadline: Long,
    var isDone: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface (
                    modifier = Modifier.fillMaxSize()
                ) {
                    TodoApp()
                }
            }
        }
    }
}

@Composable
fun TodoApp() {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    val dateFormat = remember {
        SimpleDateFormat(
            "dd MMM yyyy • HH:mm",
            Locale.getDefault()
        )
    }

    var taskTitle by remember {
        mutableStateOf("")
    }

    var selectedDate by remember {
        mutableLongStateOf(System.currentTimeMillis())
    }

    val tasks = remember {
        mutableStateListOf(
            Task(
                "Implement Android UI",
                selectedDate + 86400000, // 1 Day
                false
            ),
            Task(
                "Study Kotlin Compose",
                selectedDate + 172800000, // 2 Days
                true
            ),
            Task(
                "Project Presentation",
                selectedDate + 259200000, // 3 Days
                false
            )
        )
    }

    var sortMode by remember {
        mutableIntStateOf(0)
    }

    val todayText = remember {
        SimpleDateFormat(
            "EEEE, dd MMMM yyyy",
            Locale.getDefault()
        ).format(Date())
    }

    val pendingTasks = tasks.filter { !it.isDone }

    var showDialog by remember {
        mutableStateOf(false)
    }

    var deleteMode by remember {
        mutableStateOf(false)
    }

    val selectedForDelete = remember {
        mutableStateListOf<String>()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF7F7F7))
                .padding(48.dp)
        ) {
            Text(
                text = "Daily Task Manager",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(text = todayText, fontSize = 18.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(text = "Today's Pending Task:")

                    Spacer(modifier = Modifier.height(4.dp))

                    if (pendingTasks.isEmpty()) {
                        Text("No Task Available")
                    } else {
                        pendingTasks.take(3).forEach {
                            Text("• ${it.title}")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tasks",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text =
                        if (sortMode == 0)
                            "Sort By: Deadline"
                        else
                            "Sort By: Status",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clickable {
                            if (sortMode == 0) {
                                sortMode = 1

                                val sorted =
                                    tasks.sortedBy { it.isDone }

                                tasks.clear()
                                tasks.addAll(sorted)
                            } else {
                                sortMode = 0

                                val sorted =
                                    tasks.sortedBy { it.deadline }

                                tasks.clear()
                                tasks.addAll(sorted)
                            }
                        }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (deleteMode) {
                        tasks.removeAll { task ->
                            selectedForDelete.contains(
                                task.title + task.deadline
                            )
                        }
                        selectedForDelete.clear()
                        deleteMode = false
                    } else {
                        deleteMode = true
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor =
                        if (deleteMode)
                            Color.Red
                        else
                            MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text =
                        if (deleteMode)
                            "Confirm Delete"
                        else
                            "Delete Task"
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn {
                itemsIndexed(
                    items = tasks,
                    key = { _, task ->
                        task.title + task.deadline
                    }
                ) { index, task ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(text = task.title, fontWeight = FontWeight.Bold)

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = "Deadline",
                                        modifier = Modifier.size(16.dp),
                                        tint = Color.Gray
                                    )

                                    Spacer(modifier = Modifier.width(6.dp))

                                    Text(
                                        text = dateFormat.format(Date(task.deadline)),
                                        fontSize = 14.sp
                                    )
                                }

                                Text(
                                    text =
                                        if (task.isDone)
                                            "Completed"
                                        else
                                            "Pending",
                                    fontSize = 14.sp
                                )
                            }

                            val taskId = task.title + task.deadline

                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(
                                        if (deleteMode)
                                            RoundedCornerShape(6.dp)
                                        else
                                            CircleShape
                                    )
                                    .background(
                                        when {
                                            deleteMode && selectedForDelete.contains(taskId)
                                            -> Color.Red

                                            !deleteMode && task.isDone
                                            -> Color(0xFF4CAF50)

                                            else -> Color.Transparent
                                        }
                                    )
                                    .border(
                                        width = 2.dp,
                                        color =
                                            when {
                                                deleteMode -> Color.Red
                                                else -> Color.Gray
                                            },
                                        shape =
                                            if (deleteMode)
                                                RoundedCornerShape(6.dp)
                                            else
                                                CircleShape
                                    )
                                    .clickable {
                                        if (deleteMode) {
                                            if (selectedForDelete.contains(taskId))
                                                selectedForDelete.remove(taskId)
                                            else
                                                selectedForDelete.add(taskId)
                                        } else {
                                            tasks[index] =
                                                task.copy(isDone = !task.isDone)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (
                                    (deleteMode && selectedForDelete.contains(taskId)) ||
                                    (!deleteMode && task.isDone)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                showDialog = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(40.dp)
                .padding(bottom = 40.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Task"
            )
        }

        if (showDialog) {
            Dialog (
                onDismissRequest = {
                    showDialog = false
                }
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .wrapContentHeight(),
                    shape = RoundedCornerShape(18.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {

                        Text(
                            text = "New Task",
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = taskTitle,
                            onValueChange = {
                                taskTitle = it
                            },
                            label = {
                                Text("Task Name")
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                DatePickerDialog(
                                    context,
                                    { _, year, month, day ->
                                        calendar.set(Calendar.YEAR, year)
                                        calendar.set(Calendar.MONTH, month)
                                        calendar.set(Calendar.DAY_OF_MONTH, day)

                                        TimePickerDialog(
                                            context,
                                            { _, hour, minute ->
                                                calendar.set(Calendar.HOUR_OF_DAY, hour)
                                                calendar.set(Calendar.MINUTE, minute)
                                                calendar.set(Calendar.SECOND, 0)

                                                selectedDate = calendar.timeInMillis
                                            },
                                            calendar.get(Calendar.HOUR_OF_DAY),
                                            calendar.get(Calendar.MINUTE),
                                            true
                                        ).show()
                                    },
                                    calendar.get(Calendar.YEAR),
                                    calendar.get(Calendar.MONTH),
                                    calendar.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Deadline: ${
                                    dateFormat.format(
                                        Date(selectedDate)
                                    )
                                }"
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            TextButton(
                                onClick = {
                                    showDialog = false
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel")
                            }

                            Spacer(
                                modifier = Modifier.width(8.dp)
                            )

                            Button(
                                onClick = {
                                    if (taskTitle.isNotBlank()) {

                                        tasks.add(
                                            Task(
                                                title = taskTitle,
                                                deadline = selectedDate,
                                                isDone = false
                                            )
                                        )

                                        taskTitle = ""
                                        selectedDate =
                                            System.currentTimeMillis()

                                        showDialog = false
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Add")
                            }
                        }
                    }
                }
            }
        }
    }
}