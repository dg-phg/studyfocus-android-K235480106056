package com.dgphg.studyfocus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

enum class TimerMode(val label: String, val minutes: Int) {
    FOCUS("Tập trung", 25),
    SHORT_BREAK("Nghỉ ngắn", 5),
    LONG_BREAK("Nghỉ dài", 15)
}

data class StudyTask(
    val id: Int,
    val title: String,
    val subject: String,
    val isDone: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF1A56DB),
                    secondary = Color(0xFF0F766E),
                    background = Color(0xFFF6F8FB),
                    surface = Color.White
                )
            ) {
                StudyFocusApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyFocusApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var currentMode by remember { mutableStateOf(TimerMode.FOCUS) }
    var totalSeconds by remember { mutableIntStateOf(TimerMode.FOCUS.minutes * 60) }
    var secondsLeft by remember { mutableIntStateOf(TimerMode.FOCUS.minutes * 60) }
    var isRunning by remember { mutableStateOf(false) }
    var completedSessions by remember { mutableIntStateOf(0) }
    var totalFocusMinutes by remember { mutableIntStateOf(0) }

    var nextTaskId by remember { mutableIntStateOf(4) }
    val tasks = remember {
        mutableStateListOf(
            StudyTask(1, "Hoàn thành BTVN MIT App Inventor", "PTUD Di động", true),
            StudyTask(2, "Vibe coding app Android với AI Studio", "PTUD Di động", false),
            StudyTask(3, "Ôn tập Kiểm thử hộp đen Chương 3", "ĐBCL & KTPM", false)
        )
    }

    LaunchedEffect(isRunning, secondsLeft) {
        if (isRunning && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        } else if (isRunning && secondsLeft == 0) {
            isRunning = false
            if (currentMode == TimerMode.FOCUS) {
                completedSessions += 1
                totalFocusMinutes += currentMode.minutes
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "StudyFocus",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Timer, contentDescription = "Pomodoro") },
                    label = { Text("Pomodoro") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Nhiệm vụ") },
                    label = { Text("Nhiệm vụ") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.BarChart, contentDescription = "Thống kê") },
                    label = { Text("Thống kê") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            when (selectedTab) {
                0 -> PomodoroScreen(
                    currentMode = currentMode,
                    totalSeconds = totalSeconds,
                    secondsLeft = secondsLeft,
                    isRunning = isRunning,
                    onModeChange = { mode ->
                        currentMode = mode
                        totalSeconds = mode.minutes * 60
                        secondsLeft = mode.minutes * 60
                        isRunning = false
                    },
                    onToggleRun = { isRunning = !isRunning },
                    onReset = {
                        isRunning = false
                        secondsLeft = totalSeconds
                    }
                )
                1 -> TaskScreen(
                    tasks = tasks,
                    onAddTask = { title, subject ->
                        tasks.add(0, StudyTask(nextTaskId++, title, subject, false))
                    },
                    onToggleTask = { id ->
                        val idx = tasks.indexOfFirst { it.id == id }
                        if (idx >= 0) {
                            tasks[idx] = tasks[idx].copy(isDone = !tasks[idx].isDone)
                        }
                    },
                    onDeleteTask = { id ->
                        tasks.removeAll { it.id == id }
                    }
                )
                2 -> StatsScreen(
                    completedSessions = completedSessions,
                    totalFocusMinutes = totalFocusMinutes,
                    doneTasks = tasks.count { it.isDone },
                    totalTasks = tasks.size
                )
            }
        }
    }
}

@Composable
fun PomodoroScreen(
    currentMode: TimerMode,
    totalSeconds: Int,
    secondsLeft: Int,
    isRunning: Boolean,
    onModeChange: (TimerMode) -> Unit,
    onToggleRun: () -> Unit,
    onReset: () -> Unit
) {
    val progress = if (totalSeconds > 0) secondsLeft.toFloat() / totalSeconds.toFloat() else 0f
    val minutes = secondsLeft / 60
    val seconds = secondsLeft % 60
    val timeFormatted = String.format("%02d:%02d", minutes, seconds)

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            TimerMode.values().forEach { mode ->
                val selected = mode == currentMode
                FilterChip(
                    selected = selected,
                    onClick = { onModeChange(mode) },
                    label = { Text("${mode.label} (${mode.minutes}p)", fontSize = 12.sp) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(250.dp)
        ) {
            val primaryColor = MaterialTheme.colorScheme.primary
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = Color(0xFFE5E7EB),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = primaryColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = timeFormatted,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )
                Text(
                    text = currentMode.label,
                    fontSize = 16.sp,
                    color = Color(0xFF6B7280)
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onToggleRun,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(52.dp).width(160.dp)
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isRunning) "Tạm dừng" else "Bắt đầu", fontSize = 16.sp)
            }

            OutlinedButton(
                onClick = onReset,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(52.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Đặt lại")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Đặt lại")
            }
        }
    }
}

@Composable
fun TaskScreen(
    tasks: List<StudyTask>,
    onAddTask: (String, String) -> Unit,
    onToggleTask: (Int) -> Unit,
    onDeleteTask: (Int) -> Unit
) {
    var titleInput by remember { mutableStateOf("") }
    var subjectInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Thêm bài tập / Deadline mới", fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text("Tên công việc") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subjectInput,
                    onValueChange = { subjectInput = it },
                    label = { Text("Môn học (tùy chọn)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        if (titleInput.isNotBlank()) {
                            onAddTask(
                                titleInput.trim(),
                                subjectInput.trim().ifEmpty { "Chung" }
                            )
                            titleInput = ""
                            subjectInput = ""
                        }
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Thêm nhiệm vụ")
                }
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(tasks, key = { it.id }) { task ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = task.isDone,
                            onCheckedChange = { onToggleTask(task.id) }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                fontWeight = FontWeight.Medium,
                                textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (task.isDone) Color.Gray else Color(0xFF111827)
                            )
                            Text(
                                text = task.subject,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        IconButton(onClick = { onDeleteTask(task.id) }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Xóa",
                                tint = Color(0xFFDC2626)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatsScreen(
    completedSessions: Int,
    totalFocusMinutes: Int,
    doneTasks: Int,
    totalTasks: Int
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Tổng quan học tập hôm nay",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            StatCard("Phiên Pomodoro", "$completedSessions", Modifier.weight(1f))
            StatCard("Phút tập trung", "$totalFocusMinutes phút", Modifier.weight(1f))
        }

        StatCard(
            title = "Nhiệm vụ đã hoàn thành",
            value = "$doneTasks / $totalTasks bài tập",
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Thông tin tác giả",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 16.sp
                )
                Text("Họ và tên: Dương Thị Anh Phương")
                Text("MSSV: K235480106056")
                Text("Lớp: K59KTP (Học phần TEE0419 - 59KMT)")
                Text(
                    text = "Sản phẩm Bài tập số 2 — Vibe coding ứng dụng Android",
                    fontSize = 13.sp,
                    color = Color(0xFF6B7280)
                )
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, fontSize = 13.sp, color = Color(0xFF6B7280))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
