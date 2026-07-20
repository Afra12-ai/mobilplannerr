package com.example.mobileplaner.view

import android.app.AlertDialog
import android.widget.Toast
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TimePicker
import androidx.fragment.app.Fragment
import com.example.mobileplaner.adapter.CalendarAdapter
import com.example.mobileplaner.adapter.task_adapter.TaskAdapter
import com.example.mobileplaner.databinding.FragmentFirstBinding
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.lifecycle.lifecycleScope
import com.example.mobileplaner.database.AppDatabase
import com.example.mobileplaner.model.CalendarDay
import com.example.mobileplaner.database.ProfilePrefs
import com.example.mobileplaner.R
import com.example.mobileplaner.model.Task
import com.example.mobileplaner.database.Todo_table
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Date

class FirstFragment : Fragment() {
    // hafıza sızıntısını önlemek için iki aşamalı binding tanımlama yapılır
    private var _binding: FragmentFirstBinding? = null
    private val binding get() = _binding!!

    private lateinit var calendarAdapter: CalendarAdapter
    private val calendarDays = mutableListOf<CalendarDay>()
    private var selectedDateIndex: Int = -1
    // Takvimde hangi günün seçili olduğunu takip eden değişken. Başlangıçta -1 (hiçbiri seçili değil)

    private lateinit var taskAdapter: TaskAdapter
    private val taskList = mutableListOf<Task>()

    private val todoDao by lazy { AppDatabase.getDatabase(requireContext()).todoDao() }
    private lateinit var profilePrefs: ProfilePrefs

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFirstBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        profilePrefs = ProfilePrefs(requireContext())

        setupCalendar()
        setupTasks()

        binding.topAppBar.setOnClickListener {
            scrollToToday()
        }
    }

    override fun onResume() {
        super.onResume()
        updateAppBarTitle()
    }

    private fun updateAppBarTitle() {
        val userName = profilePrefs.getKullaniciAdi().trim()
        val displayTitle = if (userName.isEmpty() || userName == "kullanıcı adı" || userName == "kullanıccı adı") {
            "Mobil Planlayıcı"
        } else {
            "Hoşgeldiniz $userName"
        }
        binding.topAppBar.title = displayTitle
    }

    private fun setupCalendar() {
        val calendar = Calendar.getInstance()
        val todayDayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)

        calendarDays.clear()

        calendar.set(Calendar.DAY_OF_MONTH, 1)
        val maxDays = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        val dayNames = arrayOf("Paz", "Pzt", "Sal", "Çar", "Per", "Cum", "Cmt")

        var todayIndex = 0
        for (i in 1..maxDays) {
            val date = calendar.time
            val dayOfWeekIndex = calendar.get(Calendar.DAY_OF_WEEK) - 1
            val dayName = dayNames[dayOfWeekIndex]
            val dayNumber = i.toString()

            val isToday = (i == todayDayOfMonth)
            val day = CalendarDay(date, dayName, dayNumber, isToday)
            calendarDays.add(day)

            if (isToday) {
                todayIndex = i - 1
            }

            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        selectedDateIndex = todayIndex

        calendarAdapter = CalendarAdapter(calendarDays) { _, position ->
            selectDate(position)
        }

        binding.calendarRecyclerView.adapter = calendarAdapter

        binding.calendarRecyclerView.post {
            binding.calendarRecyclerView.scrollToPosition(todayIndex)
        }
    }

    private fun selectDate(position: Int) {
        if (selectedDateIndex != -1 && selectedDateIndex < calendarDays.size) {
            calendarDays[selectedDateIndex].isSelected = false
            calendarAdapter.notifyItemChanged(selectedDateIndex)
        }

        selectedDateIndex = position
        calendarDays[selectedDateIndex].isSelected = true
        calendarAdapter.notifyItemChanged(selectedDateIndex)

        binding.calendarRecyclerView.smoothScrollToPosition(position)

        updateTasksForSelectedDate()
    }

    private fun updateTasksForSelectedDate() {
        if (selectedDateIndex != -1 && selectedDateIndex < calendarDays.size) {
            val selectedDay = calendarDays[selectedDateIndex]
            loadTasksForDate(selectedDay.date)
        }
    }

    fun scrollToToday() {
        val todayCalendar = Calendar.getInstance()
        val todayDayNumber = todayCalendar.get(Calendar.DAY_OF_MONTH)

        val todayIndex = calendarDays.indexOfFirst { day ->
            val cal = Calendar.getInstance()
            cal.time = day.date
            cal.get(Calendar.DAY_OF_MONTH) == todayDayNumber
        }

        if (todayIndex != -1) {
            selectDate(todayIndex)
        }
    }

    private fun getDateKey(date: Date): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(date)
    }

    // VERİTABANINDAN GÖREV OKUMA
    private fun loadTasksForDate(date: Date) {
        val dateKey = getDateKey(date)
        viewLifecycleOwner.lifecycleScope.launch {
            val todos = withContext(Dispatchers.IO) {
                todoDao.getTodosByDate(dateKey)
            }
            val tasks = todos.map { todo ->
                Task(
                    id = todo.id,
                    title = todo.taskName,
                    timeRange = todo.timeRange,
                    isComplated = todo.isCompleted
                )
            }

            taskAdapter.updateTaskList(tasks)
        }
    }

    private fun setupTasks() {
        taskList.clear()

        taskAdapter = TaskAdapter(taskList) { task ->
            // Checkbox / tamamlanma durumu değişince güncelliyoruz
            viewLifecycleOwner.lifecycleScope.launch {
                withContext(Dispatchers.IO) {
                    todoDao.updateCompletion(task.id, task.isComplated)
                }
            }
        }
        binding.tasksRecyclerView.adapter = taskAdapter

        if (selectedDateIndex != -1 && selectedDateIndex < calendarDays.size) {
            val selectedDay = calendarDays[selectedDateIndex]
            loadTasksForDate(selectedDay.date)
        }

        // Swipe to Delete (Sağa veya Sola kaydırarak silme)
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val task = taskList[position]
                val selectedDay = calendarDays[selectedDateIndex]

                AlertDialog.Builder(requireContext())
                    .setTitle("Görevi Sil")
                    .setMessage("Bu görevi silmek istediğinize emin misiniz?")
                    .setPositiveButton("Evet") { dialog, _ ->
                        viewLifecycleOwner.lifecycleScope.launch {
                            withContext(Dispatchers.IO) {
                                todoDao.deleteTodo(
                                    Todo_table(
                                        id = task.id,
                                        date = getDateKey(selectedDay.date),
                                        taskName = task.title,
                                        timeRange = task.timeRange,
                                        isCompleted = task.isComplated
                                    )
                                )
                            }
                            taskList.removeAt(position)
                            taskAdapter.notifyItemRemoved(position)
                        }
                        dialog.dismiss()
                    }
                    .setNegativeButton("Hayır") { dialog, _ ->
                        taskAdapter.notifyItemChanged(position)
                        dialog.dismiss()
                    }
                    .setCancelable(false)
                    .show()
            }
        }
        val itemTouchHelper = ItemTouchHelper(itemTouchHelperCallback)
        itemTouchHelper.attachToRecyclerView(binding.tasksRecyclerView)
    }

    // Görev Ekleme Diyaloğu
    fun showAddTaskDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_task, null)
        val editTaskName = dialogView.findViewById<TextInputEditText>(R.id.editTaskName)
        val timePicker = dialogView.findViewById<TimePicker>(R.id.timePicker)
        val btnSaveTask = dialogView.findViewById<MaterialButton>(R.id.btnSaveTask)

        // TimePicker 24 saat modunda gösterilsin
        timePicker.setIs24HourView(true)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        btnSaveTask.setOnClickListener {
            val taskName = editTaskName.text.toString().trim()
            
            val hour = timePicker.hour
            val minute = timePicker.minute
            val taskTime = String.format(Locale.getDefault(), "%02d:%02d", hour, minute)

            if (taskName.isNotEmpty()) {
                if (selectedDateIndex != -1 && selectedDateIndex < calendarDays.size) {
                    val selectedDay = calendarDays[selectedDateIndex]
                    val dateKey = getDateKey(selectedDay.date)
                    val newTodo = Todo_table(
                        date = dateKey,
                        taskName = taskName,
                        timeRange = taskTime,
                        isCompleted = false
                    )
                    viewLifecycleOwner.lifecycleScope.launch {
                        withContext(Dispatchers.IO) {
                            todoDao.insertTodo(newTodo)
                        }
                        loadTasksForDate(selectedDay.date)
                        dialog.dismiss()
                    }
                } else {
                    Toast.makeText(requireContext(), "Lütfen bir gün seçin", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "Görev adı boş olamaz", Toast.LENGTH_SHORT).show()
            }
        }
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}