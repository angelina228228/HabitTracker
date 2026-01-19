package com.example.habittracker;


import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.habittracker.adapters.CalendarAdapter;
import com.example.habittracker.database.AppDatabase;
import com.example.habittracker.models.Habit;
import com.example.habittracker.models.HabitRecord;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HabitDetailActivity extends AppCompatActivity {

    private TextView tvTitle, tvDescription, tvCompletedTotal, tvSuccessRate;
    private GridView gridCalendar;
    private Button btnEdit, btnDelete;
    private AppDatabase database;
    private Habit habit;
    private CalendarAdapter calendarAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_habit_detail);

        database = AppDatabase.getInstance(this);

        int habitId = getIntent().getIntExtra("HABIT_ID", -1);
        if (habitId == -1) {
            finish();
            return;
        }

        habit = database.habitDao().getHabitById(habitId);
        if (habit == null) {
            finish();
            return;
        }

        initViews();
        setupClickListeners();
        loadHabitData();
        loadCalendar();
        loadStatistics();
    }

    private void initViews() {
        tvTitle = findViewById(R.id.tvHabitTitle);
        tvDescription = findViewById(R.id.tvDescription);
        tvCompletedTotal = findViewById(R.id.tvCompletedTotal);
        tvSuccessRate = findViewById(R.id.tvSuccessRate);
        gridCalendar = findViewById(R.id.gridCalendar);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
    }

    private void setupClickListeners() {
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditHabitActivity.class);
            intent.putExtra("HABIT_ID", habit.getId());
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> showDeleteDialog());
    }

    private void loadHabitData() {
        tvTitle.setText(habit.getTitle());
        tvDescription.setText(habit.getDescription());
    }

    private void loadCalendar() {
        calendarAdapter = new CalendarAdapter(this);
        gridCalendar.setAdapter(calendarAdapter);

        // Загружаем отметки для календаря
        new Thread(() -> {
            List<HabitRecord> records = database.habitDao().getRecordsForHabit(habit.getId());
            runOnUiThread(() -> {
                for (HabitRecord record : records) {
                    if (record.isCompleted()) {
                        calendarAdapter.setCompletionForDate(record.getRecordDate(), true);
                    }
                }
            });
        }).start();
    }

    private void loadStatistics() {
        new Thread(() -> {
            int completedCount = database.habitDao().getCompletedCount(habit.getId());
            int last7Days = database.habitDao().getCompletedLast7Days(habit.getId());

            // Рассчитываем процент успешности
            int totalDays = (int) ((System.currentTimeMillis() -
                    habit.getCreatedDate().getTime()) / (1000 * 60 * 60 * 24));
            int successRate = totalDays > 0 ? (completedCount * 100) / totalDays : 0;

            runOnUiThread(() -> {
                tvCompletedTotal.setText(String.valueOf(completedCount));
                tvSuccessRate.setText(successRate + "%");
            });
        }).start();
    }

    private void showDeleteDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Удаление привычки")
                .setMessage("Вы уверены, что хотите удалить привычку \"" +
                        habit.getTitle() + "\"? Все данные будут удалены.")
                .setPositiveButton("Удалить", (dialog, which) -> deleteHabit())
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void deleteHabit() {
        new Thread(() -> {
            database.habitDao().deleteHabit(habit);
            runOnUiThread(() -> {
                Toast.makeText(this, "Привычка удалена", Toast.LENGTH_SHORT).show();
                finish();
            });
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (habit != null) {
            // Обновляем данные, если вернулись из редактирования
            habit = database.habitDao().getHabitById(habit.getId());
            loadHabitData();
            loadStatistics();
        }
    }
}
