package com.example.habittracker.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Transaction;

import com.example.habittracker.models.Habit;
import com.example.habittracker.models.HabitRecord;

import java.util.Date;
import java.util.List;

@Dao
public interface HabitDao {

    // ========== ОПЕРАЦИИ С ПРИВЫЧКАМИ ==========

    @Insert
    long insertHabit(Habit habit); // Возвращает ID новой привычки

    @Update
    void updateHabit(Habit habit);

    @Delete
    void deleteHabit(Habit habit);

    @Query("SELECT * FROM habits ORDER BY created_date DESC")
    List<Habit> getAllHabits();

    @Query("SELECT * FROM habits WHERE id = :habitId")
    Habit getHabitById(int habitId);

    @Query("SELECT * FROM habits WHERE is_active = 1 ORDER BY created_date DESC")
    List<Habit> getActiveHabits();

    @Query("UPDATE habits SET current_streak = :streak WHERE id = :habitId")
    void updateStreak(int habitId, int streak);

    @Query("UPDATE habits SET best_streak = :streak WHERE id = :habitId AND best_streak < :streak")
    void updateBestStreak(int habitId, int streak);

    // ========== ОПЕРАЦИИ С ОТМЕТКАМИ ==========

    @Insert
    void insertRecord(HabitRecord record);

    @Update
    void updateRecord(HabitRecord record);

    @Delete
    void deleteRecord(HabitRecord record);

    @Query("SELECT * FROM habit_records WHERE habit_id = :habitId ORDER BY record_date DESC")
    List<HabitRecord> getRecordsForHabit(int habitId);

    @Query("SELECT * FROM habit_records WHERE habit_id = :habitId AND date(record_date) = date(:date)")
    HabitRecord getRecordForDate(int habitId, Date date);

    @Query("SELECT COUNT(*) FROM habit_records WHERE habit_id = :habitId AND is_completed = 1")
    int getCompletedCount(int habitId);

    @Query("SELECT COUNT(*) FROM habit_records WHERE habit_id = :habitId AND date(record_date) >= date('now', '-7 days') AND is_completed = 1")
    int getCompletedLast7Days(int habitId);

    // ========== СЛОЖНЫЕ ЗАПРОСЫ ==========

    @Query("SELECT h.*, COUNT(r.id) as completion_count FROM habits h " +
            "LEFT JOIN habit_records r ON h.id = r.habit_id AND r.is_completed = 1 " +
            "GROUP BY h.id ORDER BY completion_count DESC")
    List<Habit> getHabitsWithStats();
}
