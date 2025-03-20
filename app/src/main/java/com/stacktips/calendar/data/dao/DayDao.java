package com.stacktips.calendar.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.stacktips.calendar.data.model.Day;

import java.util.List;

@Dao
public interface DayDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Day day);

    @Update
    void update(Day day);

    @Query("SELECT * FROM day_table WHERE date = :date")
    Day getDay(String date);

    @Query("DELETE FROM day_table WHERE date = :date")
    void deleteDay(String date);

    @Query("SELECT * FROM day_table")
    List<Day> getAllDays();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Day> days);
}