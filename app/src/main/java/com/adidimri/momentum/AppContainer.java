package com.adidimri.momentum;

import androidx.annotation.NonNull;

import com.adidimri.momentum.data.repository.TaskRepository;

import java.time.Clock;

/**
 * Manual dependency-injection container: the app-wide objects that screens need.
 *
 * <p>A tiny hand-written container keeps the project dependency-free while still letting
 * tests swap in an in-memory database and a fixed {@link Clock}.
 */
public final class AppContainer {

    private final TaskRepository taskRepository;
    private final Clock clock;

    public AppContainer(@NonNull TaskRepository taskRepository, @NonNull Clock clock) {
        this.taskRepository = taskRepository;
        this.clock = clock;
    }

    @NonNull
    public TaskRepository getTaskRepository() {
        return taskRepository;
    }

    @NonNull
    public Clock getClock() {
        return clock;
    }
}
