package com.example.habittracker.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import java.util.Date;

@Entity(tableName = "habits")
public class Habit {
    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "title")
    public String title;

    @ColumnInfo(name = "description")
    public String description;

    @ColumnInfo(name = "category")
    public String category;

    @ColumnInfo(name = "target_days")
    public int targetDays;

    @ColumnInfo(name = "current_streak")
    public int currentStreak;

    @ColumnInfo(name = "best_streak")
    public int bestStreak;

    @ColumnInfo(name = "created_date")
    public Date createdDate;

    @ColumnInfo(name = "is_active")
    public boolean isActive;

    @ColumnInfo(name = "color")
    public String color; // HEX цвет для отображения

    // Конструктор без параметров (обязателен для Room)
    public Habit() {
        this.createdDate = new Date();
        this.isActive = true;
        this.targetDays = 30;
        this.currentStreak = 0;
        this.bestStreak = 0;
        this.color = "#4CAF50";
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getTargetDays() { return targetDays; }
    public void setTargetDays(int targetDays) { this.targetDays = targetDays; }

    public int getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(int currentStreak) { this.currentStreak = currentStreak; }

    public int getBestStreak() { return bestStreak; }
    public void setBestStreak(int bestStreak) { this.bestStreak = bestStreak; }

    public Date getCreatedDate() { return createdDate; }
    public void setCreatedDate(Date createdDate) { this.createdDate = createdDate; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
}
