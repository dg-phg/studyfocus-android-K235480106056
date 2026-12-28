package com.dgphg.studyfocus

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

enum class TimerMode(val label: String, val minutes: Int, val colorHex: Long) {
    FOCUS("Tập trung", 25, 0xFF1A56DB),
    SHORT_BREAK("Nghỉ ngắn", 5, 0xFF0F766E),
    LONG_BREAK("Nghỉ dài", 15, 0xFF7C3AED)
}

enum class TaskPriority(val label: String, val bgHex: Long, val textHex: Long) {
    HIGH("Cao", 0xFFFEE2E2, 0xFFB91C1C),
    MEDIUM("Trung bình", 0xFFFEF3C7, 0xFFB45309),
    LOW("Thấp", 0xFFDCFCE7, 0xFF15803D)
}

enum class TaskFilter(val label: String) {
    ALL("Tất cả"),
    TODO("Chưa xong"),
    DONE("Đã xong")
}

data class StudyTask(
    val id: Int,
    val title: String,
    val subject: String,
    val deadline: String = "",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val isDone: Boolean = false
)

object StudyStorage {
    private const val PREF_NAME = "studyfocus_prefs_v2"
    private const val KEY_TASKS = "tasks_json"
    private const val KEY_SESSIONS = "completed_sessions"
    private const val KEY_MINUTES = "total_focus_minutes"
    private const val KEY_NEXT_ID = "next_task_id"

    fun loadTasks(context: Context): List<StudyTask> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_TASKS, null)
        if (raw == null) {
            return listOf(
                StudyTask(1, "Hoàn thành BTVN MIT App Inventor", "PTUD Di động", "30/12/2026", TaskPriority.MEDIUM, true),
                StudyTask(2, "Nộp Bài tập số 2 Vibe coding Android", "PTUD Di động", "31/12/2026", TaskPriority.HIGH, false),
                StudyTask(3, "Ôn tập Kiểm thử hộp đen Chương 3", "ĐBCL & KTPM", "02/01/2027", TaskPriority.LOW, false)
            )
        }
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                val pName = o.optString("priority", TaskPriority.MEDIUM.name)
                val priority = TaskPriority.values().firstOrNull { it.name == pName } ?: TaskPriority.MEDIUM
                StudyTask(
                    id = o.getInt("id"),
                    title = o.getString("title"),
                    subject = o.optString("subject", "Chung"),
                    deadline = o.optString("deadline", ""),
                    priority = priority,
                    isDone = o.optBoolean("isDone", false)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveTasks(context: Context, tasks: List<StudyTask>, nextId: Int) {
        val arr = JSONArray()
        tasks.forEach { t ->
            arr.put(JSONObject().apply {
                put("id", t.id)
                put("title", t.title)
                put("subject", t.subject)
                put("deadline", t.deadline)
                put("priority", t.priority.name)
                put("isDone", t.isDone)
            })
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TASKS, arr.toString())
            .putInt(KEY_NEXT_ID, nextId)
            .apply()
    }

    fun loadNextId(context: Context): Int =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getInt(KEY_NEXT_ID, 4)

    fun loadSessions(context: Context): Int =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getInt(KEY_SESSIONS, 0)

    fun loadMinutes(context: Context): Int =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getInt(KEY_MINUTES, 0)

    fun saveStats(context: Context, sessions: Int, minutes: Int) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_SESSIONS, sessions)
            .putInt(KEY_MINUTES, minutes)
            .apply()
    }
}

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
                StudyFocusApp(
                    onKeepScreenOn = { keepOn ->
                        if (keepOn) {
                            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        } else {
                            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        }
                    }
                )
            }
        }
    }
}

private fun playCompletionTone() {
    try {
        val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90)
        tone.startTone(ToneGenerator.TONE_PROP_ACK, 400)
    } catch (_: Exception) {
        // Ignore if device audio is unavailable
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyFocusApp(onKeepScreenOn: (Boolean) -> Unit) {
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var currentMode by remember { mutableStateOf(TimerMode.FOCUS) }
    var totalSeconds by remember { mutableIntStateOf(TimerMode.FOCUS.minutes * 60) }
    var secondsLeft by remember { mutableIntStateOf(TimerMode.FOCUS.minutes * 60) }
    var isRunning by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var lastCompletedMode by remember { mutableStateOf(TimerMode.FOCUS) }

    var completedSessions by remember { mutableIntStateOf(StudyStorage.loadSessions(context)) }
    var totalFocusMinutes by remember { mutableIntStateOf(StudyStorage.loadMinutes(context)) }
    var nextTaskId by remember { mutableIntStateOf(StudyStorage.loadNextId(context)) }
    val tasks = remember {
        mutableStateListOf<StudyTask>().apply {
            addAll(StudyStorage.loadTasks(context))
        }
    }

    LaunchedEffect(isRunning) {
        onKeepScreenOn(isRunning)
    }

    LaunchedEffect(isRunning, secondsLeft) {
        if (isRunning && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        } else if (isRunning && secondsLeft == 0) {
            isRunning = false
            lastCompletedMode = currentMode
            if (currentMode == TimerMode.FOCUS) {
                completedSessions += 1
                totalFocusMinutes += currentMode.minutes
                StudyStorage.saveStats(context, completedSessions, totalFocusMinutes)
            }
            playCompletionTone()
            showFinishDialog = true
        }
    }

    if (showFinishDialog) {
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = {
                Text(
                    text = if (lastCompletedMode == TimerMode.FOCUS) "Hoàn thành phiên tập trung!" else "Hết giờ nghỉ!",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    if (lastCompletedMode == TimerMode.FOCUS)
                        "Chúc mừng! Bạn vừa hoàn thành ${lastCompletedMode.minutes} phút học tập. Hãy nghỉ ngắn 5 phút để nạp năng lượng nhé."
                    else
                        "Thời gian nghỉ đã kết thúc. Sẵn sàng quay lại phiên tập trung mới chưa?"
                )
            },
            confirmButton = {
                Button(onClick = {
                    showFinishDialog = false
                    val nextMode = if (lastCompletedMode == TimerMode.FOCUS) TimerMode.SHORT_BREAK else TimerMode.FOCUS
                    currentMode = nextMode
                    totalSeconds = nextMode.minutes * 60
                    secondsLeft = nextMode.minutes * 60
                    isRunning = false
                }) {
                    Text(if (lastCompletedMode == TimerMode.FOCUS) "Chuyển sang Nghỉ ngắn" else "Bắt đầu Tập trung")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) {
                    Text("Đóng")
                }
            }
        )
    }

    val activeTaskTitle = tasks.firstOrNull { !it.isDone }?.title

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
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
                    activeTaskTitle = activeTaskTitle,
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
                    },
                    onQuickComplete = {
                        isRunning = false
                        secondsLeft = 0
                        lastCompletedMode = currentMode
                        if (currentMode == TimerMode.FOCUS) {
                            completedSessions += 1
                            totalFocusMinutes += currentMode.minutes
                            StudyStorage.saveStats(context, completedSessions, totalFocusMinutes)
                        }
                        playCompletionTone()
                        showFinishDialog = true
                    }
                )
                1 -> TaskScreen(
                    tasks = tasks,
                    onAddTask = { title, subject, deadline, priority ->
                        tasks.add(0, StudyTask(nextTaskId++, title, subject, deadline, priority, false))
                        StudyStorage.saveTasks(context, tasks, nextTaskId)
                    },
                    onToggleTask = { id ->
                        val idx = tasks.indexOfFirst { it.id == id }
                        if (idx >= 0) {
                            tasks[idx] = tasks[idx].copy(isDone = !tasks[idx].isDone)
                            StudyStorage.saveTasks(context, tasks, nextTaskId)
                        }
                    },
                    onDeleteTask = { id ->
                        tasks.removeAll { it.id == id }
                        StudyStorage.saveTasks(context, tasks, nextTaskId)
                    }
                )
                2 -> StatsScreen(
                    completedSessions = completedSessions,
                    totalFocusMinutes = totalFocusMinutes,
                    doneTasks = tasks.count { it.isDone },
                    totalTasks = tasks.size,
                    onResetStats = {
                        completedSessions = 0
                        totalFocusMinutes = 0
                        StudyStorage.saveStats(context, 0, 0)
                    }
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
    activeTaskTitle: String?,
    onModeChange: (TimerMode) -> Unit,
    onToggleRun: () -> Unit,
    onReset: () -> Unit,
    onQuickComplete: () -> Unit
) {
    val progress = if (totalSeconds > 0) secondsLeft.toFloat() / totalSeconds.toFloat() else 0f
    val minutes = secondsLeft / 60
    val seconds = secondsLeft % 60
    val timeFormatted = String.format("%02d:%02d", minutes, seconds)
    val modeColor = Color(currentMode.colorHex)

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            TimerMode.values().forEach { mode ->
                FilterChip(
                    selected = mode == currentMode,
                    onClick = { onModeChange(mode) },
                    label = { Text("${mode.label} (${mode.minutes}p)", fontSize = 11.sp) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (activeTaskTitle != null) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Đang ưu tiên: ", fontSize = 13.sp, color = Color(0xFF6B7280))
                    Text(
                        text = activeTaskTitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = modeColor,
                        maxLines = 1
                    )
                }
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(240.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = Color(0xFFE5E7EB),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = modeColor,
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
                    fontSize = 15.sp,
                    color = modeColor,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onToggleRun,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = modeColor),
                modifier = Modifier.height(50.dp).width(155.dp)
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isRunning) "Tạm dừng" else "Bắt đầu", fontSize = 15.sp)
            }

            OutlinedButton(
                onClick = onReset,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(50.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Đặt lại")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Đặt lại")
            }
        }

        TextButton(onClick = onQuickComplete) {
            Icon(Icons.Default.FastForward, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Hoàn thành phiên ngay", fontSize = 13.sp)
        }
    }
}

@Composable
fun TaskScreen(
    tasks: List<StudyTask>,
    onAddTask: (String, String, String, TaskPriority) -> Unit,
    onToggleTask: (Int) -> Unit,
    onDeleteTask: (Int) -> Unit
) {
    var titleInput by remember { mutableStateOf("") }
    var subjectInput by remember { mutableStateOf("") }
    var deadlineInput by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(TaskPriority.MEDIUM) }
    var selectedFilter by remember { mutableStateOf(TaskFilter.ALL) }

    val filteredTasks = remember(tasks.toList(), selectedFilter) {
        when (selectedFilter) {
            TaskFilter.ALL -> tasks
            TaskFilter.TODO -> tasks.filter { !it.isDone }
            TaskFilter.DONE -> tasks.filter { it.isDone }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Thêm bài tập / Deadline mới", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text("Tên công việc") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = subjectInput,
                        onValueChange = { subjectInput = it },
                        label = { Text("Môn học") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = deadlineInput,
                        onValueChange = { deadlineInput = it },
                        label = { Text("Hạn nộp") },
                        placeholder = { Text("31/12") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TaskPriority.values().forEach { p ->
                        FilterChip(
                            selected = selectedPriority == p,
                            onClick = { selectedPriority = p },
                            label = { Text(p.label, fontSize = 11.sp) }
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = {
                            if (titleInput.isNotBlank()) {
                                onAddTask(
                                    titleInput.trim(),
                                    subjectInput.trim().ifEmpty { "Chung" },
                                    deadlineInput.trim(),
                                    selectedPriority
                                )
                                titleInput = ""
                                subjectInput = ""
                                deadlineInput = ""
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Thêm", fontSize = 13.sp)
                    }
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            TaskFilter.values().forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter.label, fontSize = 12.sp) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filteredTasks, key = { it.id }) { task ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = task.isDone,
                            onCheckedChange = { onToggleTask(task.id) }
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = task.title,
                                fontWeight = FontWeight.Medium,
                                textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (task.isDone) Color.Gray else Color(0xFF111827)
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = task.subject,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Medium
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(task.priority.bgHex))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = task.priority.label,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(task.priority.textHex)
                                    )
                                }
                                if (task.deadline.isNotBlank()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.Event,
                                            contentDescription = null,
                                            modifier = Modifier.size(13.dp),
                                            tint = Color(0xFF6B7280)
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(
                                            text = task.deadline,
                                            fontSize = 11.sp,
                                            color = Color(0xFF6B7280)
                                        )
                                    }
                                }
                            }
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
    totalTasks: Int,
    onResetStats: () -> Unit
) {
    val taskRatio = if (totalTasks > 0) doneTasks.toFloat() / totalTasks.toFloat() else 0f
    val percent = (taskRatio * 100).toInt()
    var showResetConfirm by remember { mutableStateOf(false) }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Đặt lại thống kê?") },
            text = { Text("Số phiên Pomodoro và tổng phút tập trung sẽ được đặt về 0.") },
            confirmButton = {
                Button(onClick = {
                    showResetConfirm = false
                    onResetStats()
                }) { Text("Đồng ý") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Hủy") }
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tổng quan học tập",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = { showResetConfirm = true }) {
                Text("Đặt lại", fontSize = 13.sp)
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            StatCard("Phiên Pomodoro", "$completedSessions", Modifier.weight(1f))
            StatCard("Phút tập trung", "$totalFocusMinutes phút", Modifier.weight(1f))
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tiến độ nhiệm vụ", fontSize = 14.sp, color = Color(0xFF6B7280))
                    Text(
                        "$doneTasks / $totalTasks ($percent%)",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                LinearProgressIndicator(
                    progress = { taskRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            }
        }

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
                Text("Lớp: K59KTP")
                Text(
                    text = "StudyFocus v2.0 — Vibe coding ứng dụng Android",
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
