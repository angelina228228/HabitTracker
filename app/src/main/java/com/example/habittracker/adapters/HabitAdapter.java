package com.example.habittracker.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.habittracker.R;
import com.example.habittracker.database.AppDatabase;
import com.example.habittracker.models.Habit;
import com.example.habittracker.models.HabitRecord;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HabitAdapter extends RecyclerView.Adapter<HabitAdapter.ViewHolder> {

    private List<Habit> habits;
    private Context context;
    private OnHabitClickListener listener;
    private AppDatabase database;

    public interface OnHabitClickListener {
        void onHabitClick(Habit habit);
        void onMarkTodayClick(Habit habit);
    }

    public HabitAdapter(Context context, List<Habit> habits, OnHabitClickListener listener) {
        this.context = context;
        this.habits = habits != null ? habits : new ArrayList<>(); // ← ИСПРАВЛЕНИЕ
        this.listener = listener;
        this.database = AppDatabase.getInstance(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_habit, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Habit habit = habits.get(position);

        // Устанавливаем данные
        holder.tvTitle.setText(habit.getTitle());
        holder.tvDescription.setText(habit.getDescription());

        // Цветовой индикатор
        try {
            holder.colorIndicator.setBackgroundColor(Color.parseColor(habit.getColor()));
        } catch (Exception e) {
            holder.colorIndicator.setBackgroundColor(Color.parseColor("#4CAF50"));
        }

        // Статус
        if (habit.isActive()) {
            holder.tvStatus.setText("Активна");
            holder.tvStatus.setBackgroundColor(Color.parseColor("#4CAF50"));
        } else {
            holder.tvStatus.setText("Неактивна");
            holder.tvStatus.setBackgroundColor(Color.parseColor("#9E9E9E"));
        }

        // Получаем статистику
        int completedCount = database.habitDao().getCompletedCount(habit.getId());
        int progress = habit.getTargetDays() > 0 ?
                (completedCount * 100) / habit.getTargetDays() : 0;

        holder.tvProgress.setText(completedCount + "/" + habit.getTargetDays() + " дней");holder.progressBar.setProgress(progress);

        // Серия
        holder.tvStreak.setText("Серия: " + habit.getCurrentStreak() + " дней");

        // Проверяем, отмечена ли привычка сегодня
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(new Date());
        HabitRecord todayRecord = database.habitDao().getRecordForDate(
                habit.getId(), new Date());

        if (todayRecord != null && todayRecord.isCompleted()) {
            holder.btnMarkToday.setText("✓ Отмечено");
            holder.btnMarkToday.setEnabled(false);
            holder.btnMarkToday.setBackgroundColor(Color.parseColor("#9E9E9E"));
        } else {
            holder.btnMarkToday.setText("Отметить");
            holder.btnMarkToday.setEnabled(true);
            holder.btnMarkToday.setBackgroundColor(Color.parseColor("#4CAF50"));
        }

        // Обработчики кликов
        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onHabitClick(habit);
            }
        });

        holder.btnMarkToday.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMarkTodayClick(habit);
            }
        });
    }

    @Override
    public int getItemCount() {
        return habits != null ? habits.size() : 0; // ← ИСПРАВЛЕНИЕ
    }

    public void updateData(List<Habit> newHabits) {
        this.habits = newHabits != null ? newHabits : new ArrayList<>(); // ← ИСПРАВЛЕНИЕ
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        View colorIndicator;
        TextView tvTitle, tvDescription, tvStatus, tvProgress, tvStreak;
        ProgressBar progressBar;
        Button btnMarkToday;

        ViewHolder(View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            colorIndicator = itemView.findViewById(R.id.colorIndicator);
            tvTitle = itemView.findViewById(R.id.tvHabitTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvProgress = itemView.findViewById(R.id.tvProgress);
            tvStreak = itemView.findViewById(R.id.tvStreak);
            progressBar = itemView.findViewById(R.id.progressBar);
            btnMarkToday = itemView.findViewById(R.id.btnMarkToday);
        }
    }
}
