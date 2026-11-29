package com.adidimri.momentum.ui.main;

import static com.google.common.truth.Truth.assertThat;
import static org.robolectric.Shadows.shadowOf;

import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.adidimri.momentum.AppContainer;
import com.adidimri.momentum.MomentumApp;
import com.adidimri.momentum.R;
import com.adidimri.momentum.data.local.AppDatabase;
import com.adidimri.momentum.data.repository.RoomTaskRepository;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Runs the main user flow on the oldest supported Android versions: 8.0 (API 26, minSdk)
 * and 9 (API 28). Guards against APIs that only exist on newer releases.
 */
@RunWith(AndroidJUnit4.class)
@Config(sdk = {26, 28}, qualifiers = "w411dp-h891dp")
public class OlderAndroidVersionsTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 10, 22);

    private AppDatabase database;

    @Before
    public void setUp() {
        MomentumApp app = ApplicationProvider.getApplicationContext();
        database = Room.inMemoryDatabaseBuilder(app, AppDatabase.class)
                .allowMainThreadQueries()
                .build();
        Clock clock = Clock.fixed(TODAY.atTime(9, 0).atZone(ZoneId.systemDefault()).toInstant(),
                ZoneId.systemDefault());
        app.setContainer(new AppContainer(new RoomTaskRepository(database.taskDao(), Runnable::run), clock));
    }

    @After
    public void tearDown() {
        database.close();
    }

    @Test
    public void addRenameAndScoreTask() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            idle();
            scenario.onActivity(activity -> {
                activity.findViewById(R.id.fab_add_task).performClick();
                idle();
                RecyclerView list = activity.findViewById(R.id.task_list);
                assertThat(list.getAdapter().getItemCount()).isEqualTo(1);

                list.findViewById(R.id.task_name).performClick();
                idle();
                submitDialog("Morning run");

                list.findViewById(R.id.task_score).performClick();
                idle();
                submitDialog("6");

                TextView name = list.findViewById(R.id.task_name);
                TextView score = list.findViewById(R.id.task_score);
                assertThat(name.getText().toString()).isEqualTo("Morning run");
                assertThat(score.getText().toString()).isEqualTo("+6");

                TextView stats = activity.findViewById(R.id.day_stats);
                assertThat(stats.getText().toString()).contains("6");
            });
        }
    }

    @Test
    public void futureDay_hidesAddButton() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            idle();
            scenario.onActivity(activity -> {
                View calendar = activity.findViewById(R.id.calendar_view);
                for (int i = 1; i <= 42; i++) {
                    View cell = calendar.findViewWithTag("dayOfMonthText" + i);
                    if (cell instanceof TextView && cell.getVisibility() == View.VISIBLE
                            && "26".contentEquals(((TextView) cell).getText())) {
                        ((View) cell.getParent()).performClick();
                        break;
                    }
                }
                idle();
                assertThat(activity.findViewById(R.id.empty_state).getVisibility()).isEqualTo(View.VISIBLE);
                assertThat(((TextView) activity.findViewById(R.id.empty_state)).getText().toString())
                        .isEqualTo(activity.getString(R.string.empty_future));
            });
        }
    }

    private static void submitDialog(String text) {
        AlertDialog dialog = (AlertDialog) ShadowDialog.getLatestDialog();
        android.widget.EditText input = findEditText(dialog.getWindow().getDecorView());
        input.setText(text);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        idle();
    }

    private static android.widget.EditText findEditText(View view) {
        if (view instanceof android.widget.EditText) {
            return (android.widget.EditText) view;
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                android.widget.EditText found = findEditText(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static void idle() {
        for (int i = 0; i < 10; i++) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20));
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
