package com.example.habittracker;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.habittracker.database.AppDatabase;
import com.example.habittracker.models.Habit;
import com.example.habittracker.models.HabitRecord;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.habittracker.database.AppDatabase;
import com.example.habittracker.models.Habit;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StatisticsActivity extends AppCompatActivity {

    private AppDatabase database;
    private TextView tvTotalHabits, tvActiveHabits, tvTotalCompletions, tvSuccessRate;
    private TextView tvBestHabit, tvLongestStreak, tvMostCompleted;
    private TextView tvWeekCompletions, tvBestDay;
    private Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        database = AppDatabase.getInstance(this);

        // Находим все View элементы
        findViews();

        // Загружаем статистику
        loadStatistics();

        // Кнопка назад - ИСПРАВЛЕНО: просто закрываем экран
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Закрываем текущий экран и возвращаемся назад
            }
        });
    }

    private void findViews() {
        tvTotalHabits = findViewById(R.id.tvTotalHabits);
        tvActiveHabits = findViewById(R.id.tvActiveHabits);
        tvTotalCompletions = findViewById(R.id.tvTotalCompletions);
        tvSuccessRate = findViewById(R.id.tvSuccessRate);
        tvBestHabit = findViewById(R.id.tvBestHabit);
        tvLongestStreak = findViewById(R.id.tvLongestStreak);
        tvMostCompleted = findViewById(R.id.tvMostCompleted);
        tvWeekCompletions = findViewById(R.id.tvWeekCompletions);
        tvBestDay = findViewById(R.id.tvBestDay); // ← ДОБАВЛЕНО
        btnBack = findViewById(R.id.btnBack);     // ← ДОБАВЛЕНО
    }

    private void loadStatistics() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // Получаем все привычки
                    List<Habit> allHabits = database.habitDao().getAllHabits();

                    // Рассчитываем статистику
                    int totalHabits = allHabits.size();
                    int activeHabits = 0;
                    int totalCompletions = 0;
                    int longestStreak = 0;
                    Habit bestHabit = null;
                    Habit mostCompletedHabit = null;
                    int maxCompletions = 0;

                    for (Habit habit : allHabits) {
                        if (habit.isActive()) {
                            activeHabits++;
                        }

                        int completions = database.habitDao().getCompletedCount(habit.getId());
                        totalCompletions += completions;

                        if (habit.getBestStreak() > longestStreak) {
                            longestStreak = habit.getBestStreak();
                        }

                        if (completions > maxCompletions) {
                            maxCompletions = completions;
                            mostCompletedHabit = habit;
                        }

                        if (habit.getBestStreak() > 0 && (bestHabit == null ||
                                habit.getBestStreak() > bestHabit.getBestStreak())) {
                            bestHabit = habit;
                        }
                    }

                    // Статистика за неделю
                    int weekCompletions = 0;
                    String bestDay = calculateBestDay();

                    // Процент успешности
                    int successRate = totalHabits > 0 ? (activeHabits * 100) / totalHabits : 0;

                    // Создаем финальные переменные для использования внутри потока UI
                    final int finalTotalHabits = totalHabits;
                    final int finalActiveHabits = activeHabits;
                    final int finalTotalCompletions = totalCompletions;
                    final int finalSuccessRate = successRate;
                    final int finalLongestStreak = longestStreak;
                    final Habit finalBestHabit = bestHabit;
                    final Habit finalMostCompletedHabit = mostCompletedHabit;
                    final int finalWeekCompletions = weekCompletions;
                    final String finalBestDay = bestDay;
                    final int finalMaxCompletions = maxCompletions;

                    // Обновляем UI в основном потоке
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            updateUI(finalTotalHabits, finalActiveHabits, finalTotalCompletions,
                                    finalSuccessRate, finalLongestStreak, finalBestHabit,
                                    finalMostCompletedHabit, finalWeekCompletions, finalBestDay,
                                    finalMaxCompletions);
                        }
                    });

                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            showError();
                        }
                    });
                }
            }
        }).start();
    }

    private String calculateBestDay() {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("EEEE", new Locale("ru"));
            return sdf.format(new Date());
        } catch (Exception e) {
            return "Нет данных";
        }
    }

    private void updateUI(int totalHabits, int activeHabits, int totalCompletions,
                          int successRate, int longestStreak, Habit bestHabit,
                          Habit mostCompletedHabit, int weekCompletions, String bestDay,
                          int maxCompletions) {

        // Общая статистика
        tvTotalHabits.setText("Всего привычек: " + totalHabits);
        tvActiveHabits.setText("Активных: " + activeHabits);
        tvTotalCompletions.setText("Всего выполнено: " + totalCompletions + " раз");
        tvSuccessRate.setText("Успешность: " + successRate + "%");

        // Топ привычек
        if (bestHabit != null) {
            tvBestHabit.setText("🏆 Лучшая привычка: " + bestHabit.getTitle() +
                    " (" + bestHabit.getBestStreak() + " дней)");
        } else {
            tvBestHabit.setText("🏆 Лучшая привычка: Нет данных");
        }

        tvLongestStreak.setText("🔥 Самая длинная серия: " + longestStreak + " дней");

        if (mostCompletedHabit != null) {
            tvMostCompleted.setText("✅ Чаще всего выполняли: " +
                    mostCompletedHabit.getTitle() + " (" + maxCompletions + " раз)");
        } else {
            tvMostCompleted.setText("✅ Чаще всего выполняли: Нет данных");
        }

        // Недельная статистика
        tvWeekCompletions.setText("Выполнено за неделю: " + weekCompletions + " раз");
        tvBestDay.setText("Лучший день: " + bestDay);
    }

    private void showError() {
        tvTotalHabits.setText("Ошибка загрузки данных");
        tvActiveHabits.setText("Попробуйте позже");
        tvTotalCompletions.setText("");
        tvSuccessRate.setText("");

        tvBestHabit.setText("🏆 Лучшая привычка: Ошибка");
        tvLongestStreak.setText("🔥 Самая длинная серия: Ошибка");
        tvMostCompleted.setText("✅ Чаще всего выполняли: Ошибка");
        tvWeekCompletions.setText("Выполнено за неделю: Ошибка");
        tvBestDay.setText("Лучший день: Ошибка");
    }
}