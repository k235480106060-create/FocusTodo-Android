package com.example.focustodo

import android.content.Context
import android.content.res.ColorStateList
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    companion object {
        private const val PREFS_NAME = "focus_todo_prefs"
        private const val KEY_TASKS = "tasks_json"
        private const val KEY_SESSIONS_COUNT = "sessions_count"
        private const val KEY_SESSIONS_DATE = "sessions_date"

        private const val FOCUS_DURATION_MS = 25 * 60 * 1000L
        private const val BREAK_DURATION_MS = 5 * 60 * 1000L
    }

    private lateinit var btnFocusMode: MaterialButton
    private lateinit var btnBreakMode: MaterialButton
    private lateinit var tvTimer: TextView
    private lateinit var progressTimer: ProgressBar
    private lateinit var btnStartPause: MaterialButton
    private lateinit var btnReset: MaterialButton
    private lateinit var tvSessionsToday: TextView

    private lateinit var tvTodoHeader: TextView
    private lateinit var etTaskInput: EditText
    private lateinit var btnAddTask: MaterialButton
    private lateinit var tvEmptyTasks: TextView
    private lateinit var rvTasks: RecyclerView

    private var isFocusMode = true
    private var isRunning = false
    private var hasStarted = false
    private var totalDurationMs = FOCUS_DURATION_MS
    private var timeLeftMs = FOCUS_DURATION_MS
    private var countDownTimer: CountDownTimer? = null
    private var sessionsToday = 0

    private val tasks = mutableListOf<Task>()
    private lateinit var taskAdapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bindViews()
        loadSavedData()
        setupTodoList()
        setupPomodoroControls()
        updateModeUi()
        updateTimerUi()
        updateSessionsUi()
        updateTodoHeaderAndEmptyState()
    }

    private fun bindViews() {
        btnFocusMode = findViewById(R.id.btnFocusMode)
        btnBreakMode = findViewById(R.id.btnBreakMode)
        tvTimer = findViewById(R.id.tvTimer)
        progressTimer = findViewById(R.id.progressTimer)
        btnStartPause = findViewById(R.id.btnStartPause)
        btnReset = findViewById(R.id.btnReset)
        tvSessionsToday = findViewById(R.id.tvSessionsToday)

        tvTodoHeader = findViewById(R.id.tvTodoHeader)
        etTaskInput = findViewById(R.id.etTaskInput)
        btnAddTask = findViewById(R.id.btnAddTask)
        tvEmptyTasks = findViewById(R.id.tvEmptyTasks)
        rvTasks = findViewById(R.id.rvTasks)
    }

    private fun setupTodoList() {
        taskAdapter = TaskAdapter(
            tasks = tasks,
            onToggleDone = { task, isDone ->
                task.isCompleted = isDone
                saveTasks()
                updateTodoHeaderAndEmptyState()
                rvTasks.post { taskAdapter.notifyDataSetChanged() }
            },
            onDelete = { task ->
                val index = tasks.indexOfFirst { it.id == task.id }
                if (index != -1) {
                    tasks.removeAt(index)
                    taskAdapter.notifyItemRemoved(index)
                    saveTasks()
                    updateTodoHeaderAndEmptyState()
                }
            }
        )

        rvTasks.layoutManager = LinearLayoutManager(this)
        rvTasks.adapter = taskAdapter

        btnAddTask.setOnClickListener { addNewTask() }
        etTaskInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addNewTask()
                true
            } else {
                false
            }
        }
    }

    private fun addNewTask() {
        val title = etTaskInput.text.toString().trim()
        if (title.isEmpty()) {
            Toast.makeText(this, getString(R.string.msg_empty_input), Toast.LENGTH_SHORT).show()
            return
        }

        val newTask = Task(id = System.currentTimeMillis(), title = title)
        tasks.add(0, newTask)
        taskAdapter.notifyItemInserted(0)
        etTaskInput.text.clear()
        saveTasks()
        updateTodoHeaderAndEmptyState()
    }

    private fun setupPomodoroControls() {
        btnFocusMode.setOnClickListener { switchMode(focus = true) }
        btnBreakMode.setOnClickListener { switchMode(focus = false) }

        btnStartPause.setOnClickListener {
            if (isRunning) {
                pauseTimer()
            } else {
                startTimer()
            }
        }

        btnReset.setOnClickListener { resetTimer() }
    }

    private fun switchMode(focus: Boolean) {
        if (isFocusMode == focus) return
        isFocusMode = focus
        resetTimer()
        updateModeUi()
    }

    private fun startTimer() {
        countDownTimer?.cancel()
        isRunning = true
        hasStarted = true
        btnStartPause.text = getString(R.string.btn_pause)

        countDownTimer = object : CountDownTimer(timeLeftMs, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeftMs = millisUntilFinished
                updateTimerUi()
            }

            override fun onFinish() {
                isRunning = false
                hasStarted = false
                timeLeftMs = 0L
                updateTimerUi()
                playCompletionTone()

                if (isFocusMode) {
                    sessionsToday += 1
                    saveSessionsToday()
                    updateSessionsUi()
                    Toast.makeText(
                        this@MainActivity,
                        getString(R.string.toast_focus_done),
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        getString(R.string.toast_break_done),
                        Toast.LENGTH_LONG
                    ).show()
                }

                timeLeftMs = totalDurationMs
                btnStartPause.text = getString(R.string.btn_start)
                updateTimerUi()
            }
        }.start()
    }

    private fun pauseTimer() {
        countDownTimer?.cancel()
        isRunning = false
        btnStartPause.text = getString(R.string.btn_resume)
    }

    private fun resetTimer() {
        countDownTimer?.cancel()
        isRunning = false
        hasStarted = false
        totalDurationMs = if (isFocusMode) FOCUS_DURATION_MS else BREAK_DURATION_MS
        timeLeftMs = totalDurationMs
        btnStartPause.text = getString(R.string.btn_start)
        updateTimerUi()
    }

    private fun updateModeUi() {
        val activeColor = ContextCompat.getColor(
            this,
            if (isFocusMode) R.color.focus_primary else R.color.break_primary
        )
        val inactiveBg = ContextCompat.getColor(this, R.color.btn_neutral_bg)
        val inactiveText = ContextCompat.getColor(this, R.color.btn_neutral_text)
        val white = ContextCompat.getColor(this, R.color.white)

        if (isFocusMode) {
            btnFocusMode.backgroundTintList = ColorStateList.valueOf(activeColor)
            btnFocusMode.setTextColor(white)
            btnBreakMode.backgroundTintList = ColorStateList.valueOf(inactiveBg)
            btnBreakMode.setTextColor(inactiveText)
        } else {
            btnBreakMode.backgroundTintList = ColorStateList.valueOf(activeColor)
            btnBreakMode.setTextColor(white)
            btnFocusMode.backgroundTintList = ColorStateList.valueOf(inactiveBg)
            btnFocusMode.setTextColor(inactiveText)
        }

        btnStartPause.backgroundTintList = ColorStateList.valueOf(activeColor)
        progressTimer.progressTintList = ColorStateList.valueOf(activeColor)
    }

    private fun updateTimerUi() {
        val totalSeconds = (timeLeftMs / 1000L).toInt()
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        tvTimer.text = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)

        val progress = if (totalDurationMs > 0) {
            ((timeLeftMs * 100) / totalDurationMs).toInt().coerceIn(0, 100)
        } else {
            0
        }
        progressTimer.progress = progress
    }

    private fun updateSessionsUi() {
        tvSessionsToday.text = getString(R.string.sessions_today_format, sessionsToday)
    }

    private fun updateTodoHeaderAndEmptyState() {
        val completedCount = tasks.count { it.isCompleted }
        tvTodoHeader.text = getString(R.string.todo_header_format, completedCount, tasks.size)
        tvEmptyTasks.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
        rvTasks.visibility = if (tasks.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun playCompletionTone() {
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100)
            toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 500)
        } catch (_: Exception) {
            // Bỏ qua nếu thiết bị không hỗ trợ ToneGenerator
        }
    }

    private fun currentDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    private fun loadSavedData() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        val savedDate = prefs.getString(KEY_SESSIONS_DATE, "")
        val today = currentDateString()
        sessionsToday = if (savedDate == today) {
            prefs.getInt(KEY_SESSIONS_COUNT, 0)
        } else {
            0
        }

        val tasksJson = prefs.getString(KEY_TASKS, "[]") ?: "[]"
        tasks.clear()
        try {
            val array = JSONArray(tasksJson)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                tasks.add(
                    Task(
                        id = obj.getLong("id"),
                        title = obj.getString("title"),
                        isCompleted = obj.optBoolean("isCompleted", false)
                    )
                )
            }
        } catch (_: Exception) {
            tasks.clear()
        }
    }

    private fun saveTasks() {
        val array = JSONArray()
        for (task in tasks) {
            val obj = JSONObject().apply {
                put("id", task.id)
                put("title", task.title)
                put("isCompleted", task.isCompleted)
            }
            array.put(obj)
        }
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TASKS, array.toString())
            .apply()
    }

    private fun saveSessionsToday() {
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SESSIONS_DATE, currentDateString())
            .putInt(KEY_SESSIONS_COUNT, sessionsToday)
            .apply()
    }

    override fun onDestroy() {
        countDownTimer?.cancel()
        super.onDestroy()
    }
}
