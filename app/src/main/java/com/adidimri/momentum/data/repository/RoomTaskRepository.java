package com.adidimri.momentum.data.repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.adidimri.momentum.data.local.DailyScore;
import com.adidimri.momentum.data.local.Task;
import com.adidimri.momentum.data.local.TaskDao;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Executor;

/**
 * {@link TaskRepository} backed by Room. All writes go through a single serial executor so
 * they are applied in order; Room's {@link LiveData} queries re-emit automatically after each
 * write, so there is no need for manual refreshes.
 */
public final class RoomTaskRepository implements TaskRepository {

    private final TaskDao dao;
    private final Executor ioExecutor;

    public RoomTaskRepository(@NonNull TaskDao dao, @NonNull Executor ioExecutor) {
        this.dao = dao;
        this.ioExecutor = ioExecutor;
    }

    @Override
    public LiveData<List<Task>> observeTasks(LocalDate date) {
        return dao.observeTasksForDate(date);
    }

    @Override
    public LiveData<List<DailyScore>> observeDailyScores() {
        return dao.observeDailyScores();
    }

    @Override
    public void addTask(Task task) {
        ioExecutor.execute(() -> dao.insert(task));
    }

    @Override
    public void updateTask(Task task) {
        ioExecutor.execute(() -> dao.update(task));
    }

    @Override
    public void deleteTask(Task task) {
        ioExecutor.execute(() -> dao.delete(task));
    }
}
