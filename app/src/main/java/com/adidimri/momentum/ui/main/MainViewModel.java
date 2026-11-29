package com.adidimri.momentum.ui.main;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.adidimri.momentum.MomentumApp;
import com.adidimri.momentum.data.local.Task;
import com.adidimri.momentum.data.repository.TaskRepository;
import com.adidimri.momentum.domain.MomentumCalculator;
import com.adidimri.momentum.domain.TaskRules;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * State holder for the main screen.
 *
 * <p>The selected day drives everything: its task list is a {@code switchMap} over the
 * repository, and the momentum map is derived from the per-day totals stream. The Activity
 * only renders state and forwards user events.
 */
public class MainViewModel extends ViewModel {

    public static final ViewModelInitializer<MainViewModel> INITIALIZER =
            new ViewModelInitializer<>(MainViewModel.class, extras -> {
                MomentumApp app = (MomentumApp) extras.get(ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY);
                if (app == null) {
                    throw new IllegalStateException("MainViewModel requires the MomentumApp application");
                }
                return new MainViewModel(app.getContainer().getTaskRepository(), app.getContainer().getClock());
            });

    private final TaskRepository repository;
    private final Clock clock;

    private final MutableLiveData<LocalDate> selectedDate;
    private final LiveData<List<Task>> tasks;
    private final LiveData<Map<LocalDate, Integer>> momentum;
    private final LiveData<Boolean> canAddTasks;
    private final MediatorLiveData<DaySummary> summary = new MediatorLiveData<>();

    public MainViewModel(@NonNull TaskRepository repository, @NonNull Clock clock) {
        this.repository = repository;
        this.clock = clock;
        this.selectedDate = new MutableLiveData<>(today());

        tasks = Transformations.switchMap(selectedDate, repository::observeTasks);
        momentum = Transformations.map(repository.observeDailyScores(), MomentumCalculator::calculate);
        // "Today" is re-evaluated on every selection, so the rule stays correct after midnight.
        canAddTasks = Transformations.map(selectedDate, date -> !date.isAfter(today()));

        summary.addSource(selectedDate, ignored -> updateSummary());
        summary.addSource(tasks, ignored -> updateSummary());
        summary.addSource(momentum, ignored -> updateSummary());
    }

    // region State

    public LiveData<LocalDate> getSelectedDate() {
        return selectedDate;
    }

    public LiveData<List<Task>> getTasks() {
        return tasks;
    }

    public LiveData<Map<LocalDate, Integer>> getMomentum() {
        return momentum;
    }

    public LiveData<Boolean> getCanAddTasks() {
        return canAddTasks;
    }

    public LiveData<DaySummary> getSummary() {
        return summary;
    }

    // endregion

    // region Events

    public void selectDate(@NonNull LocalDate date) {
        if (!date.equals(selectedDate.getValue())) {
            selectedDate.setValue(date);
        }
    }

    public void addTask(@NonNull String defaultName) {
        LocalDate date = selectedDate.getValue();
        if (date == null || date.isAfter(today())) {
            return;
        }
        repository.addTask(Task.create(date, defaultName, 0));
    }

    /** @return {@code false} if the name is invalid and nothing was saved. */
    public boolean renameTask(@NonNull Task task, @NonNull String newName) {
        String name = TaskRules.normalizeName(newName);
        if (name == null) {
            return false;
        }
        if (!name.equals(task.getName())) {
            repository.updateTask(task.withName(name));
        }
        return true;
    }

    /** @return {@code false} if the score is invalid and nothing was saved. */
    public boolean updateScore(@NonNull Task task, @NonNull String newScore) {
        Integer score = TaskRules.parseScore(newScore);
        if (score == null) {
            return false;
        }
        if (score != task.getScore()) {
            repository.updateTask(task.withScore(score));
        }
        return true;
    }

    public void deleteTask(@NonNull Task task) {
        repository.deleteTask(task);
    }

    /** Re-inserts a deleted task with its original id (used by "Undo"). */
    public void restoreTask(@NonNull Task task) {
        repository.addTask(task);
    }

    // endregion

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private void updateSummary() {
        LocalDate date = selectedDate.getValue();
        if (date == null) {
            return;
        }
        List<Task> dayTasks = tasks.getValue() != null ? tasks.getValue() : Collections.emptyList();
        int dayTotal = 0;
        for (Task task : dayTasks) {
            dayTotal += task.getScore();
        }
        Map<LocalDate, Integer> momentumByDay = momentum.getValue();
        Integer dayMomentum = momentumByDay != null ? momentumByDay.get(date) : null;
        summary.setValue(new DaySummary(date, dayTotal, dayMomentum != null ? dayMomentum : 0));
    }

    /** What the header above the task list shows for the selected day. */
    public static final class DaySummary {
        public final LocalDate date;
        public final int dayScore;
        public final int momentum;

        DaySummary(LocalDate date, int dayScore, int momentum) {
            this.date = date;
            this.dayScore = dayScore;
            this.momentum = momentum;
        }
    }
}
