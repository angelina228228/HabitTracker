package com.example.habittracker;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.example.habittracker.database.AppDatabase;
import com.example.habittracker.models.Habit;
import java.util.Arrays;
import java.util.List;

public class AddEditHabitActivity extends AppCompatActivity {

    private EditText etTitle, etDescription;
    private TextView tvTargetDays;
    private SwitchMaterial switchActive;
    private Button btnDecrease, btnIncrease, btnSave, btnCancel;
    private TextView tvSelectedColor;

    private AppDatabase database;
    private Habit habit;
    private boolean isEditMode = false;
    private int targetDays = 30;

    private List<String> colors = Arrays.asList(
            "#4CAF50", "#2196F3", "#FF9800", "#F44336",
            "#9C27B0", "#00BCD4", "#FFC107", "#795548"
    );
    private int selectedColorIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_habit);

        database = AppDatabase.getInstance(this);

        // Получаем ID привычки, если редактируем
        int habitId = getIntent().getIntExtra("HABIT_ID", -1);
        if (habitId != -1) {
            isEditMode = true;
            habit = database.habitDao().getHabitById(habitId);
            if (habit == null) {
                finish();
                return;
            }
        } else {
            habit = new Habit();
        }

        initViews();
        setupClickListeners();
        if (isEditMode) {
            loadHabitData();
        }
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        tvTargetDays = findViewById(R.id.tvTargetDays);
        switchActive = findViewById(R.id.switchActive);
        btnDecrease = findViewById(R.id.btnDecrease);
        btnIncrease = findViewById(R.id.btnIncrease);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        tvSelectedColor = findViewById(R.id.tvSelectedColor);
    }

    private void setupClickListeners() {
        btnDecrease.setOnClickListener(v -> {
            if (targetDays > 1) {
                targetDays--;
                tvTargetDays.setText(String.valueOf(targetDays));
            }
        });

        btnIncrease.setOnClickListener(v -> {
            targetDays++;
            tvTargetDays.setText(String.valueOf(targetDays));
        });

        btnSave.setOnClickListener(v -> saveHabit());

        btnCancel.setOnClickListener(v -> finish());

        // Обработчик выбора цвета
        tvSelectedColor.setOnClickListener(v -> {
            selectedColorIndex = (selectedColorIndex + 1) % colors.size();
            updateSelectedColor();
        });
    }

    private void updateSelectedColor() {
        String color = colors.get(selectedColorIndex);
        tvSelectedColor.setBackgroundColor(android.graphics.Color.parseColor(color));
    }

    private void loadHabitData() {
        if (habit != null) {
            etTitle.setText(habit.getTitle());
            etDescription.setText(habit.getDescription());
            targetDays = habit.getTargetDays();
            tvTargetDays.setText(String.valueOf(targetDays));
            switchActive.setChecked(habit.isActive());

            // Находим индекс цвета
            String habitColor = habit.getColor();
            for (int i = 0; i < colors.size(); i++) {
                if (colors.get(i).equalsIgnoreCase(habitColor)) {
                    selectedColorIndex = i;
                    break;
                }
            }
            updateSelectedColor();
        }
    }

    private void saveHabit() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        // Валидация
        if (title.isEmpty()) {
            etTitle.setError("Введите название привычки");
            return;
        }

        // Заполняем объект привычки
        habit.setTitle(title);
        habit.setDescription(description);
        habit.setTargetDays(targetDays);
        habit.setActive(switchActive.isChecked());
        habit.setColor(colors.get(selectedColorIndex));

        new Thread(() -> {
            if (isEditMode) {
                database.habitDao().updateHabit(habit);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Привычка обновлена", Toast.LENGTH_SHORT).show();
                    finish();
                });
            } else {
                long id = database.habitDao().insertHabit(habit);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Привычка добавлена", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        }).start();
    }
}
