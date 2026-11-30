package com.adidimri.momentum;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.VisibleForTesting;

import com.adidimri.momentum.data.local.AppDatabase;
import com.adidimri.momentum.data.repository.RoomTaskRepository;
import com.adidimri.momentum.ui.theme.ThemeSettings;

import java.time.Clock;
import java.util.concurrent.Executors;

public class MomentumApp extends Application {

    private AppContainer container;

    @Override
    public void onCreate() {
        super.onCreate();
        ThemeSettings.applySavedMode(this);
    }

    @NonNull
    public synchronized AppContainer getContainer() {
        if (container == null) {
            AppDatabase database = AppDatabase.create(this);
            container = new AppContainer(
                    new RoomTaskRepository(database.taskDao(), Executors.newSingleThreadExecutor()),
                    Clock.systemDefaultZone());
        }
        return container;
    }

    /** Replaces the dependency graph, e.g. with an in-memory database in tests. */
    @VisibleForTesting
    public synchronized void setContainer(@NonNull AppContainer container) {
        this.container = container;
    }
}
