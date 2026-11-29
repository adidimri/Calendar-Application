package com.adidimri.momentum.ui.main;

import static com.adidimri.momentum.testing.LiveDataTestUtil.observe;
import static com.google.common.truth.Truth.assertThat;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.adidimri.momentum.data.local.Task;
import com.adidimri.momentum.testing.FakeTaskRepository;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

public class MainViewModelTest {

    @Rule
    public final InstantTaskExecutorRule instantExecutor = new InstantTaskExecutorRule();

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 20);

    private FakeTaskRepository repository;
    private MainViewModel viewModel;

    @Before
    public void setUp() {
        repository = new FakeTaskRepository();
        Clock clock = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        viewModel = new MainViewModel(repository, clock);
        // Keep derived LiveData active, as the Activity would.
        observe(viewModel.getTasks());
        observe(viewModel.getMomentum());
        observe(viewModel.getSummary());
        observe(viewModel.getCanAddTasks());
    }

    @Test
    public void startsOnToday_withNoTasks() {
        assertThat(viewModel.getSelectedDate().getValue()).isEqualTo(TODAY);
        assertThat(viewModel.getTasks().getValue()).isEmpty();
        assertThat(viewModel.getCanAddTasks().getValue()).isTrue();
    }

    @Test
    public void addTask_addsZeroScoreTaskToSelectedDay() {
        viewModel.addTask("Task");

        List<Task> tasks = viewModel.getTasks().getValue();
        assertThat(tasks).hasSize(1);
        assertThat(tasks.get(0).getName()).isEqualTo("Task");
        assertThat(tasks.get(0).getScore()).isEqualTo(0);
        assertThat(tasks.get(0).getDate()).isEqualTo(TODAY);
    }

    @Test
    public void futureDays_cannotHaveTasks() {
        viewModel.selectDate(TODAY.plusDays(1));

        assertThat(viewModel.getCanAddTasks().getValue()).isFalse();
        viewModel.addTask("Task");
        assertThat(repository.allTasks()).isEmpty();
    }

    @Test
    public void selectingAnotherDay_showsThatDaysTasks() {
        repository.addTask(Task.create(TODAY.minusDays(2), "Run", 4));
        repository.addTask(Task.create(TODAY, "Read", 2));

        viewModel.selectDate(TODAY.minusDays(2));

        List<Task> tasks = viewModel.getTasks().getValue();
        assertThat(tasks).hasSize(1);
        assertThat(tasks.get(0).getName()).isEqualTo("Run");
    }

    @Test
    public void updateScore_validScore_isSaved() {
        viewModel.addTask("Task");
        Task task = viewModel.getTasks().getValue().get(0);

        assertThat(viewModel.updateScore(task, "7")).isTrue();

        assertThat(viewModel.getTasks().getValue().get(0).getScore()).isEqualTo(7);
    }

    @Test
    public void updateScore_invalidScore_isRejectedAndNotSaved() {
        viewModel.addTask("Task");
        Task task = viewModel.getTasks().getValue().get(0);

        assertThat(viewModel.updateScore(task, "42")).isFalse();
        assertThat(viewModel.updateScore(task, "abc")).isFalse();

        assertThat(viewModel.getTasks().getValue().get(0).getScore()).isEqualTo(0);
    }

    @Test
    public void renameTask_keepsDuplicatesAndNumericNames() {
        viewModel.addTask("Task");
        viewModel.addTask("Task");
        Task first = viewModel.getTasks().getValue().get(0);

        assertThat(viewModel.renameTask(first, " 5 ")).isTrue();
        assertThat(viewModel.renameTask(first, "  ")).isFalse();

        List<Task> tasks = viewModel.getTasks().getValue();
        assertThat(tasks.get(0).getName()).isEqualTo("5");
        assertThat(tasks.get(1).getName()).isEqualTo("Task");
    }

    @Test
    public void deleteAndRestore_bringsBackTheSameTask() {
        viewModel.addTask("Task");
        Task task = viewModel.getTasks().getValue().get(0);
        viewModel.updateScore(task, "3");
        Task scored = viewModel.getTasks().getValue().get(0);

        viewModel.deleteTask(scored);
        assertThat(viewModel.getTasks().getValue()).isEmpty();

        viewModel.restoreTask(scored);
        assertThat(viewModel.getTasks().getValue()).containsExactly(scored);
    }

    @Test
    public void momentumAndSummary_followScores() {
        repository.addTask(Task.create(TODAY.minusDays(1), "Gym", 5));
        repository.addTask(Task.create(TODAY, "Sleep well", 3));
        repository.addTask(Task.create(TODAY, "Junk food", -1));

        assertThat(viewModel.getMomentum().getValue().get(TODAY.minusDays(1))).isEqualTo(5);
        // (5 - 1) + (3 - 1) = 6
        assertThat(viewModel.getMomentum().getValue().get(TODAY)).isEqualTo(6);

        MainViewModel.DaySummary summary = viewModel.getSummary().getValue();
        assertThat(summary.date).isEqualTo(TODAY);
        assertThat(summary.dayScore).isEqualTo(2);
        assertThat(summary.momentum).isEqualTo(6);
    }
}
