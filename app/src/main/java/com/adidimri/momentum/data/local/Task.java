package com.adidimri.momentum.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.time.LocalDate;
import java.util.Objects;

/**
 * A single scored activity on a given day, e.g. "Workout" (+3) or "Skipped sleep" (-4).
 *
 * <p>Instances are immutable; use {@link #withName(String)} / {@link #withScore(int)} to
 * derive an updated copy.
 */
@Entity(tableName = "tasks", indices = {@Index("date")})
public final class Task {

    @PrimaryKey(autoGenerate = true)
    private final long id;

    @NonNull
    private final LocalDate date;

    @NonNull
    private final String name;

    private final int score;

    public Task(long id, @NonNull LocalDate date, @NonNull String name, int score) {
        this.id = id;
        this.date = date;
        this.name = name;
        this.score = score;
    }

    /** Creates a task that has not been persisted yet (Room assigns the id on insert). */
    public static Task create(@NonNull LocalDate date, @NonNull String name, int score) {
        return new Task(0, date, name, score);
    }

    public long getId() {
        return id;
    }

    @NonNull
    public LocalDate getDate() {
        return date;
    }

    @NonNull
    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public Task withName(@NonNull String newName) {
        return new Task(id, date, newName, score);
    }

    public Task withScore(int newScore) {
        return new Task(id, date, name, newScore);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Task)) return false;
        Task other = (Task) o;
        return id == other.id && score == other.score
                && date.equals(other.date) && name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, date, name, score);
    }

    @NonNull
    @Override
    public String toString() {
        return "Task{id=" + id + ", date=" + date + ", name='" + name + "', score=" + score + '}';
    }
}
