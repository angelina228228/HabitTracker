package com.example.habittracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.habittracker.adapters.HabitAdapter;
import com.example.habittracker.database.AppDatabase;
import com.example.habittracker.models.Habit;
import com.example.habittracker.models.HabitRecord;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements HabitAdapter.OnHabitClickListener {

    private RecyclerView recyclerView;
    private HabitAdapter adapter;
    private AppDatabase database;
    private ProgressBar progressBar;
    private TextView tvStats;
    private Button btnAll, btnActive, btnStatistics;
    private FloatingActionButton fabAdd;

    private boolean showActiveOnly = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация базы данных
        database = AppDatabase.getInstance(this);

        // Находим все View элементы
        recyclerView = findViewById(R.id.recyclerViewHabits);
        progressBar = findViewById(R.id.progressBar);
        tvStats = findViewById(R.id.tvStats);
        btnAll = findViewById(R.id.btnAllHabits);
        btnActive = findViewById(R.id.btnActiveHabits);
        btnStatistics = findViewById(R.id.btnStatistics);
        fabAdd = findViewById(R.id.fabAdd);

        // Настройка RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // ВАЖНО: Передаем пустой список вместо null
        List<Habit> initialHabits = new ArrayList<>();
        adapter = new HabitAdapter(this, initialHabits, this);
        recyclerView.setAdapter(adapter);

        // Загрузка данных
        loadHabits();

        // Обработчики кликов
        setupClickListeners();
    }

    private void setupClickListeners() {
        fabAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AddEditHabitActivity.class);
                startActivity(intent);
            }
        });

        btnAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showActiveOnly = false;
                updateButtonStates();
                loadHabits();
            }
        });

        btnActive.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showActiveOnly = true;
                updateButtonStates();
                loadHabits();
            }
        });

        btnStatistics.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Intent intent = new Intent(MainActivity.this, StatisticsActivity.class);
                    startActivity(intent);
                } catch (Exception e) {
                    // Если экран статистики не готов, покажем диалог
                    showSimpleStatistics();
                }
            }
        });
    }

    private void showSimpleStatistics() {
        // Простой диалог со статистикой
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("📊 Статистика");builder.setMessage("Статистика загружается...\n\n(Экран статистики в разработке)");
        builder.setPositiveButton("OK", null);
        builder.show();
    }

    private void updateButtonStates() {
        int activeColor = getResources().getColor(R.color.primary);
        int inactiveColor = getResources().getColor(R.color.secondary_text);

        btnAll.setTextColor(showActiveOnly ? inactiveColor : activeColor);
        btnActive.setTextColor(showActiveOnly ? activeColor : inactiveColor);
    }

    private void loadHabits() {
        progressBar.setVisibility(View.VISIBLE);

        // Запускаем в отдельном потоке
        new Thread(new Runnable() {
            @Override
            public void run() {
                List<Habit> habits;

                try {
                    if (showActiveOnly) {
                        habits = database.habitDao().getActiveHabits();
                    } else {
                        habits = database.habitDao().getAllHabits();
                    }

                    // ВАЖНО: Убеждаемся, что список не null
                    if (habits == null) {
                        habits = new ArrayList<>();
                    }

                    final List<Habit> finalHabits = habits;

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setVisibility(View.GONE);
                            adapter.updateData(finalHabits);
                            updateStats(finalHabits);
                        }
                    });

                } catch (Exception e) {
                    e.printStackTrace();

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(MainActivity.this,
                                    "Ошибка загрузки данных",
                                    Toast.LENGTH_SHORT).show();
                            adapter.updateData(new ArrayList<Habit>());
                            updateStats(new ArrayList<Habit>());
                        }
                    });
                }
            }
        }).start();
    }

    private void updateStats(List<Habit> habits) {
        if (habits == null) {
            tvStats.setText("Всего привычек: 0");
            return;
        }

        int total = habits.size();
        int active = 0;
        int totalCompleted = 0;

        for (Habit habit : habits) {
            if (habit.isActive()) active++;
            try {
                totalCompleted += database.habitDao().getCompletedCount(habit.getId());
            } catch (Exception e) {
                // Игнорируем ошибки для отдельных привычек
            }
        }

        tvStats.setText(String.format(Locale.getDefault(),
                "Всего: %d | Активных: %d | Выполнено: %d",
                total, active, totalCompleted));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHabits(); // Обновляем список при возвращении в приложение
    }

    // Реализация методов интерфейса HabitAdapter.OnHabitClickListener
    @Override
    public void onHabitClick(Habit habit) {
        Intent intent = new Intent(this, HabitDetailActivity.class);
        intent.putExtra("HABIT_ID", habit.getId());
        startActivity(intent);
    }

    @Override
    public void onMarkTodayClick(Habit habit) {
        markHabitForToday(habit);
    }

    private void markHabitForToday(Habit habit) {
        if (habit == null) return;

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // Проверяем, не отмечена ли уже сегодня
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    String today = sdf.format(new Date());

                    HabitRecord existingRecord = database.habitDao().getRecordForDate(
                            habit.getId(), new Date());

                    if (existingRecord == null) {
                        // Создаем новую запись
                        HabitRecord record = new HabitRecord();
                        record.setHabitId(habit.getId());
                        record.setRecordDate(new Date());
                        record.setCompleted(true);
                        record.setNotes("Отмечено " + today);

                        database.habitDao().insertRecord(record);

                        // Обновляем серию
                        updateStreak(habit, true);

                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                loadHabits(); // Обновляем список
                                Toast.makeText(MainActivity.this,
                                        "Привычка отмечена!",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(MainActivity.this,
                                        "Привычка уже отмечена сегодня",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(MainActivity.this,
                                    "Ошибка при отметке",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        }).start();
    }

    private void updateStreak(Habit habit, boolean completedToday) {
        if (!completedToday || habit == null) return;

        try {
            int newStreak = habit.getCurrentStreak() + 1;
            habit.setCurrentStreak(newStreak);

            if (newStreak > habit.getBestStreak()) {
                habit.setBestStreak(newStreak);
                database.habitDao().updateBestStreak(habit.getId(), newStreak);
            }

            database.habitDao().updateStreak(habit.getId(), newStreak);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
