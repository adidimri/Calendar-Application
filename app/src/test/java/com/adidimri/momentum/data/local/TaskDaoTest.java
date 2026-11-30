package com.adidimri.momentum.data.local;

import static com.adidimri.momentum.testing.LiveDataTestUtil.observe;
import static com.google.common.truth.Truth.assertThat;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.annotation.Config;

import java.time.LocalDate;
import java.util.List;

/** Runs the real Room/SQLite queries against an in-memory database. */
@RunWith(AndroidJUnit4.class)
@Config(sdk = {28, 35})
public class TaskDaoTest {

    @Rule
    public final InstantTaskExecutorRule instantExecutor = new InstantTaskExecutorRule();

    private static final LocalDate DAY = LocalDate.of(2026, 1, 15);

    private AppDatabase database;
    private TaskDao dao;

    @Before
    public void setUp() {
        database = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase.class)
                .allowMainThreadQueries()
                .build();
        dao = database.taskDao();
    }

    @After
    public void tearDown() {
        database.close();
    }

    @Test
    public void insertAndQueryByDate() {
        dao.insert(Task.create(DAY, "Run", 3));
        dao.insert(Task.create(DAY, "Read", 2));
        dao.insert(Task.create(DAY.plusDays(1), "Other day", 1));

        List<Task> tasks = dao.getTasksForDate(DAY);

        assertThat(tasks).hasSize(2);
        assertThat(tasks.get(0).getName()).isEqualTo("Run");
        assertThat(tasks.get(1).getName()).isEqualTo("Read");
        assertThat(tasks.get(0).getId()).isGreaterThan(0L);
    }

    @Test
    public void dailyScores_areSummedPerDay_andOrderedChronologically() {
        // Dates chosen so string order of the old dd.MM.yyyy format would be wrong.
        dao.insert(Task.create(LocalDate.of(2026, 2, 1), "a", 4));
        dao.insert(Task.create(LocalDate.of(2025, 12, 31), "b", -2));
        dao.insert(Task.create(LocalDate.of(2026, 2, 1), "c", 1));

        List<DailyScore> scores = observe(dao.observeDailyScores());

        assertThat(scores).containsExactly(
                new DailyScore(LocalDate.of(2025, 12, 31), -2),
                new DailyScore(LocalDate.of(2026, 2, 1), 5)).inOrder();
    }

    @Test
    public void updateAndDelete() {
        long id = dao.insert(Task.create(DAY, "Run", 3));
        Task stored = dao.getTasksForDate(DAY).get(0);
        assertThat(stored.getId()).isEqualTo(id);

        dao.update(stored.withScore(-5).withName("Skipped run"));
        Task updated = dao.getTasksForDate(DAY).get(0);
        assertThat(updated.getScore()).isEqualTo(-5);
        assertThat(updated.getName()).isEqualTo("Skipped run");

        dao.delete(updated);
        assertThat(dao.getTasksForDate(DAY)).isEmpty();
    }

    @Test
    public void reinsertingDeletedTask_keepsItsId() {
        long id = dao.insert(Task.create(DAY, "Run", 3));
        Task stored = dao.getTasksForDate(DAY).get(0);
        dao.delete(stored);

        dao.insert(stored);

        assertThat(dao.getTasksForDate(DAY)).containsExactly(new Task(id, DAY, "Run", 3));
    }
}
