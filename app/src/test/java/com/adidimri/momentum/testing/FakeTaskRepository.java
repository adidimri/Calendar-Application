package com.adidimri.momentum.testing;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.adidimri.momentum.data.local.DailyScore;
import com.adidimri.momentum.data.local.Task;
import com.adidimri.momentum.data.repository.TaskRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** In-memory, synchronous {@link TaskRepository} for ViewModel tests. */
public final class FakeTaskRepository implements TaskRepository {

    private final Map<Long, Task> tasks = new TreeMap<>();
    private final Map<LocalDate, MutableLiveData<List<Task>>> byDate = new HashMap<>();
    private final MutableLiveData<List<DailyScore>> dailyScores = new MutableLiveData<>(new ArrayList<>());
    private long nextId = 1;

    @Override
    public LiveData<List<Task>> observeTasks(LocalDate date) {
        return byDate.computeIfAbsent(date, d -> new MutableLiveData<>(tasksOn(d)));
    }

    @Override
    public LiveData<List<DailyScore>> observeDailyScores() {
        return dailyScores;
    }

    @Override
    public void addTask(Task task) {
        Task stored = task.getId() == 0 ? new Task(nextId++, task.getDate(), task.getName(), task.getScore()) : task;
        nextId = Math.max(nextId, stored.getId() + 1);
        tasks.put(stored.getId(), stored);
        publish();
    }

    @Override
    public void updateTask(Task task) {
        tasks.put(task.getId(), task);
        publish();
    }

    @Override
    public void deleteTask(Task task) {
        tasks.remove(task.getId());
        publish();
    }

    public List<Task> allTasks() {
        return new ArrayList<>(tasks.values());
    }

    private List<Task> tasksOn(LocalDate date) {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (task.getDate().equals(date)) {
                result.add(task);
            }
        }
        return result;
    }

    private void publish() {
        for (Map.Entry<LocalDate, MutableLiveData<List<Task>>> entry : byDate.entrySet()) {
            entry.getValue().setValue(tasksOn(entry.getKey()));
        }
        TreeMap<LocalDate, Integer> totals = new TreeMap<>();
        for (Task task : tasks.values()) {
            totals.merge(task.getDate(), task.getScore(), Integer::sum);
        }
        List<DailyScore> scores = new ArrayList<>();
        totals.forEach((date, total) -> scores.add(new DailyScore(date, total)));
        dailyScores.setValue(scores);
    }
}
