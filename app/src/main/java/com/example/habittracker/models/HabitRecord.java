package com.example.habittracker.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
import androidx.room.ColumnInfo;
import androidx.room.Index;
import java.util.Date;

@Entity(
        tableName = "habit_records",
        foreignKeys = @ForeignKey(
                entity = Habit.class,
                parentColumns = "id",
                childColumns = "habit_id",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("habit_id")}
)
public class HabitRecord {
    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "habit_id")
    public int habitId;

    @ColumnInfo(name = "record_date")
    public Date recordDate;

    @ColumnInfo(name = "is_completed")
    public boolean isCompleted;

    @ColumnInfo(name = "notes")
    public String notes;

    @ColumnInfo(name = "rating")
    public int rating; // Оценка от 1 до 5

    // Конструктор
    public HabitRecord() {
        this.recordDate = new Date();
        this.isCompleted = false;
        this.rating = 3;
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getHabitId() { return habitId; }
    public void setHabitId(int habitId) { this.habitId = habitId; }

    public Date getRecordDate() { return recordDate; }
    public void setRecordDate(Date recordDate) { this.recordDate = recordDate; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
}
