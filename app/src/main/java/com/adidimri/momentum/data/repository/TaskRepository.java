package com.adidimri.momentum.data.repository;

import androidx.lifecycle.LiveData;

import com.adidimri.momentum.data.local.DailyScore;
import com.adidimri.momentum.data.local.Task;

import java.time.LocalDate;
import java.util.List;

/**
 * Single source of truth for tasks. Reads are observable; writes are fire-and-forget and run
 * off the main thread. The UI layer depends only on this interface, which keeps the
 * ViewModel testable with an in-memory fake.
 */
public interface TaskRepository {

    LiveData<List<Task>> observeTasks(LocalDate date);

    LiveData<List<DailyScore>> observeDailyScores();

    void addTask(Task task);

    void updateTask(Task task);

    void deleteTask(Task task);
}
