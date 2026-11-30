package com.adidimri.momentum.ui.theme;

import static com.google.common.truth.Truth.assertThat;
import static org.robolectric.Shadows.shadowOf;

import android.os.Looper;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.room.Room;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.adidimri.momentum.AppContainer;
import com.adidimri.momentum.MomentumApp;
import com.adidimri.momentum.R;
import com.adidimri.momentum.data.local.AppDatabase;
import com.adidimri.momentum.data.repository.RoomTaskRepository;
import com.adidimri.momentum.ui.main.MainActivity;
import com.google.android.material.appbar.MaterialToolbar;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.annotation.Config;

import java.time.Clock;
import java.util.concurrent.atomic.AtomicBoolean;

/** The overflow menu's "Dark mode" toggle and the saved light/dark choice. */
@RunWith(AndroidJUnit4.class)
@Config(sdk = 35)
public class DarkModeTest {

    private MomentumApp app;
    private AppDatabase database;

    @Before
    public void setUp() {
        app = ApplicationProvider.getApplicationContext();
        database = Room.inMemoryDatabaseBuilder(app, AppDatabase.class)
                .allowMainThreadQueries()
                .build();
        app.setContainer(new AppContainer(
                new RoomTaskRepository(database.taskDao(), Runnable::run), Clock.systemDefaultZone()));
    }

    @After
    public void tearDown() {
        database.close();
        // The night mode is process-wide static state; don't leak it into other tests.
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    @Test
    public void followsSystemUntilTheUserChooses() {
        assertThat(ThemeSettings.savedMode(app)).isEqualTo(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    @Test
    public void choiceIsSavedAndApplied() {
        ThemeSettings.setDarkMode(app, true);
        assertThat(ThemeSettings.savedMode(app)).isEqualTo(AppCompatDelegate.MODE_NIGHT_YES);
        assertThat(AppCompatDelegate.getDefaultNightMode()).isEqualTo(AppCompatDelegate.MODE_NIGHT_YES);

        ThemeSettings.setDarkMode(app, false);
        assertThat(ThemeSettings.savedMode(app)).isEqualTo(AppCompatDelegate.MODE_NIGHT_NO);
        assertThat(AppCompatDelegate.getDefaultNightMode()).isEqualTo(AppCompatDelegate.MODE_NIGHT_NO);
    }

    @Test
    public void savedChoiceIsAppliedAtStartup() {
        ThemeSettings.setDarkMode(app, true);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        ThemeSettings.applySavedMode(app);

        assertThat(AppCompatDelegate.getDefaultNightMode()).isEqualTo(AppCompatDelegate.MODE_NIGHT_YES);
    }

    @Test
    public void toggleInOverflowMenuSwitchesToDarkAndBack() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            idle();
            assertThat(darkModeItemChecked(scenario)).isFalse();

            clickDarkModeItem(scenario);
            idle();
            assertThat(ThemeSettings.savedMode(app)).isEqualTo(AppCompatDelegate.MODE_NIGHT_YES);
            assertThat(darkModeItemChecked(scenario)).isTrue();
            scenario.onActivity(activity ->
                    assertThat(ThemeSettings.isDarkModeActive(activity)).isTrue());

            clickDarkModeItem(scenario);
            idle();
            assertThat(ThemeSettings.savedMode(app)).isEqualTo(AppCompatDelegate.MODE_NIGHT_NO);
            assertThat(darkModeItemChecked(scenario)).isFalse();
            scenario.onActivity(activity ->
                    assertThat(ThemeSettings.isDarkModeActive(activity)).isFalse());
        }
    }

    @Test
    @Config(qualifiers = "night")
    public void toggleStartsCheckedWhenTheSystemIsDark() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            idle();
            assertThat(darkModeItemChecked(scenario)).isTrue();
        }
    }

    private static boolean darkModeItemChecked(ActivityScenario<MainActivity> scenario) {
        AtomicBoolean checked = new AtomicBoolean();
        scenario.onActivity(activity -> checked.set(darkModeItem(activity).isChecked()));
        return checked.get();
    }

    private static void clickDarkModeItem(ActivityScenario<MainActivity> scenario) {
        scenario.onActivity(activity -> {
            MaterialToolbar toolbar = activity.findViewById(R.id.toolbar);
            toolbar.getMenu().performIdentifierAction(R.id.action_dark_mode, 0);
        });
    }

    private static MenuItem darkModeItem(MainActivity activity) {
        MaterialToolbar toolbar = activity.findViewById(R.id.toolbar);
        return toolbar.getMenu().findItem(R.id.action_dark_mode);
    }

    private static void idle() {
        shadowOf(Looper.getMainLooper()).idle();
    }
}
