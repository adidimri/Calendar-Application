package com.adidimri.momentum.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.time.LocalDate;
import java.util.List;

@Dao
public interface TaskDao {

    /** Tasks of one day, in the order they were created. */
    @Query("SELECT * FROM tasks WHERE date = :date ORDER BY id")
    LiveData<List<Task>> observeTasksForDate(LocalDate date);

    /** One row per day that has at least one task, oldest first. */
    @Query("SELECT date, SUM(score) AS total FROM tasks GROUP BY date ORDER BY date")
    LiveData<List<DailyScore>> observeDailyScores();

    @Query("SELECT * FROM tasks WHERE date = :date ORDER BY id")
    List<Task> getTasksForDate(LocalDate date);

    /** REPLACE lets "undo delete" re-insert a task with its original id. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Task task);

    @Update
    void update(Task task);

    @Delete
    void delete(Task task);
}
