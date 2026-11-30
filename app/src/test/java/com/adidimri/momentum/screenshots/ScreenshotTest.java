package com.adidimri.momentum.screenshots;

import static org.robolectric.Shadows.shadowOf;

import android.graphics.Bitmap;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

import androidx.room.Room;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.adidimri.momentum.AppContainer;
import com.adidimri.momentum.MomentumApp;
import com.adidimri.momentum.R;
import com.adidimri.momentum.data.local.AppDatabase;
import com.adidimri.momentum.data.local.Task;
import com.adidimri.momentum.data.local.TaskDao;
import com.adidimri.momentum.data.repository.RoomTaskRepository;
import com.adidimri.momentum.ui.main.MainActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowDialog;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Renders the real app with seeded data and saves the images used in the README.
 *
 * <p>Run {@code ./gradlew :app:testDebugUnitTest -PrecordScreenshots} to regenerate
 * {@code docs/screenshots}.
 * A plain {@code testDebugUnitTest} run still executes these tests (catching crashes and
 * layout errors) without writing files.
 */
@RunWith(AndroidJUnit4.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 35, qualifiers = "w411dp-h891dp-xhdpi")
public class ScreenshotTest {

    /** A fixed "today" so the screenshots are reproducible. */
    private static final LocalDate TODAY = LocalDate.of(2026, 10, 22);
    private static final String OUTPUT_DIR = "../docs/screenshots/";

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
    @Config(qualifiers = "+en-rUS")
    public void mainScreen_english() {
        seed(false);
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            idle();
            scenario.onActivity(activity -> ViewCapture.save(ViewCapture.render(activity.findViewById(R.id.root)), OUTPUT_DIR + "main_en.png"));
        }
    }

    @Test
    @Config(qualifiers = "+iw-rIL-ldrtl")
    public void mainScreen_hebrew() {
        seed(true);
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            idle();
            scenario.onActivity(activity -> ViewCapture.save(ViewCapture.render(activity.findViewById(R.id.root)), OUTPUT_DIR + "main_he.png"));
        }
    }

    @Test
    @Config(qualifiers = "+en-rUS-night")
    public void mainScreen_english_dark() {
        seed(false);
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            idle();
            scenario.onActivity(activity -> ViewCapture.save(ViewCapture.render(activity.findViewById(R.id.root)), OUTPUT_DIR + "main_en_dark.png"));
        }
    }

    @Test
    @Config(qualifiers = "+iw-rIL-ldrtl-night")
    public void mainScreen_hebrew_dark() {
        seed(true);
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            idle();
            scenario.onActivity(activity -> ViewCapture.save(ViewCapture.render(activity.findViewById(R.id.root)), OUTPUT_DIR + "main_he_dark.png"));
        }
    }

    @Test
    @Config(qualifiers = "+en-rUS-night")
    public void editScoreDialog_english_dark() {
        seed(false);
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            idle();
            scenario.onActivity(activity -> activity.findViewById(R.id.task_list)
                    .findViewById(R.id.task_score).performClick());
            idle();
            scenario.onActivity(activity -> ViewCapture.save(
                    ViewCapture.renderWithDialog(activity.findViewById(R.id.root), ShadowDialog.getLatestDialog()),
                    OUTPUT_DIR + "edit_score_en_dark.png"));
        }
    }

    /** Switches to dark from the ⋮ menu: the screen is rebuilt in place, with data and insets intact. */
    @Test
    @Config(qualifiers = "+en-rUS")
    public void switchToDarkInPlace_english() {
        seed(false);
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            idle();
            scenario.onActivity(activity -> ((Toolbar) activity.findViewById(R.id.toolbar))
                    .getMenu().performIdentifierAction(R.id.action_dark_mode, 0));
            idle();
            scenario.onActivity(activity -> ViewCapture.save(ViewCapture.render(activity.findViewById(R.id.root)),
                    "build/theme-switch/after_toggle.png"));
        } finally {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
    }

    @Test
    @Config(qualifiers = "+en-rUS")
    public void editScoreDialog_english() {
        seed(false);
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            idle();
            scenario.onActivity(activity -> {
                View firstScore = activity.findViewById(R.id.task_list)
                        .findViewById(R.id.task_score);
                firstScore.performClick();
            });
            idle();
            scenario.onActivity(activity -> ViewCapture.save(
                    ViewCapture.renderWithDialog(activity.findViewById(R.id.root), ShadowDialog.getLatestDialog()),
                    OUTPUT_DIR + "edit_score_en.png"));
        }
    }

    @Test
    @Config(qualifiers = "+en-rUS")
    public void emptyFutureDay_english() {
        seed(false);
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            idle();
            scenario.onActivity(activity -> {
                // Tap the cell for the 26th, a future day, through the calendar widget itself.
                View calendar = activity.findViewById(R.id.calendar_view);
                clickDayOfMonth(calendar, 26);
            });
            idle();
            scenario.onActivity(activity -> ViewCapture.save(ViewCapture.render(activity.findViewById(R.id.root)), OUTPUT_DIR + "future_day_en.png"));
        }
    }

    /**
     * Drives the real UI through a short story and saves one frame per step to
     * {@code build/demo-frames}; {@code scripts/make_demo_gif.py} turns them into
     * {@code docs/demo.gif}.
     */
    @Test
    @Config(qualifiers = "+en-rUS")
    public void demoFlow_english() {
        seed(false, false);
        List<Bitmap> frames = new ArrayList<>();
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            idle();
            scenario.onActivity(activity -> {
                View root = activity.findViewById(R.id.root);
                View calendar = activity.findViewById(R.id.calendar_view);

                frames.add(ViewCapture.render(root));                // 1. today, nothing logged

                clickDayOfMonth(calendar, 13);                     // 2. look back at a bad day
                idle();
                frames.add(ViewCapture.render(root));

                clickDayOfMonth(calendar, 5);                      // 3. and a good one
                idle();
                frames.add(ViewCapture.render(root));

                clickDayOfMonth(calendar, 22);                     // 4. back to today
                idle();
                frames.add(ViewCapture.render(root));

                activity.findViewById(R.id.fab_add_task).performClick();   // 5. add a task
                idle();
                frames.add(ViewCapture.render(root));

                activity.findViewById(R.id.task_list).findViewById(R.id.task_name).performClick();
                idle();
                typeIntoDialogAndCapture(root, "Morning run", frames); // 6-7. rename it

                activity.findViewById(R.id.task_list).findViewById(R.id.task_score).performClick();
                idle();
                typeIntoDialogAndCapture(root, "6", frames);       // 8-9. score it: calendar turns green
            });
        }
        for (int i = 0; i < frames.size(); i++) {
            ViewCapture.save(frames.get(i), String.format(Locale.ROOT, "build/demo-frames/frame_%02d.png", i + 1));
        }
    }

    private void typeIntoDialogAndCapture(View root, String text, List<Bitmap> frames) {
        AlertDialog dialog = (AlertDialog) ShadowDialog.getLatestDialog();
        EditText input = findEditText(dialog.getWindow().getDecorView());
        input.setText(text);
        input.setSelection(text.length());
        idle();
        frames.add(ViewCapture.renderWithDialog(root, dialog));
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        idle();
        frames.add(ViewCapture.render(root));
    }

    private static EditText findEditText(View view) {
        if (view instanceof EditText) {
            return (EditText) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                EditText found = findEditText(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static void clickDayOfMonth(View calendar, int dayOfMonth) {
        for (int i = 1; i <= 42; i++) {
            View text = calendar.findViewWithTag("dayOfMonthText" + i);
            if (text instanceof android.widget.TextView
                    && text.getVisibility() == View.VISIBLE
                    && String.valueOf(dayOfMonth).equals(((android.widget.TextView) text).getText().toString())) {
                ((View) text.getParent()).performClick();
                return;
            }
        }
        throw new AssertionError("Day " + dayOfMonth + " not found in calendar");
    }

    /**
     * Lets pending work settle: ListAdapter diffs on a background thread and posts the result,
     * and layout happens on the next frame, so advance the main looper a few frames.
     */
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

    /**
     * A month of history that tells a story: a strong start, a rough patch in the middle
     * (red), and a recovery back into green by "today".
     */
    private void seed(boolean hebrew) {
        seed(hebrew, true);
    }

    private void seed(boolean hebrew, boolean fullHistory) {
        TaskDao dao = database.taskDao();
        String run = hebrew ? "ריצת בוקר" : "Morning run";
        String read = hebrew ? "קריאה 30 דקות" : "Read for 30 minutes";
        String scroll = hebrew ? "גלילה עד מאוחר בלילה" : "Late-night scrolling";
        String junk = hebrew ? "ג׳אנק פוד" : "Junk food";
        String skipped = hebrew ? "דילגתי על אימון" : "Skipped workout";
        String meditate = hebrew ? "מדיטציה" : "Meditation";

        int[][] plan = {
                // {day of October, score, which task}
                {1, 3, 0}, {2, 3, 1}, {3, 2, 5}, {4, 3, 0}, {5, 2, 1},
                {7, 3, 0}, {8, 2, 5},
                {10, -4, 2}, {11, -3, 4}, {12, -4, 3}, {13, -3, 2}, {14, -2, 4},
                {16, 2, 0}, {17, 3, 1}, {18, 3, 5}, {19, 2, 0}, {20, 3, 1}, {21, 3, 5},
        };
        String[] names = {run, read, scroll, junk, skipped, meditate};
        for (int[] entry : plan) {
            if (!fullHistory && entry[0] > 17) {
                break;
            }
            dao.insert(Task.create(TODAY.withDayOfMonth(entry[0]), names[entry[2]], entry[1]));
        }
        if (!fullHistory) {
            return;
        }
        // Today's list, shown under the calendar.
        dao.insert(Task.create(TODAY, run, 4));
        dao.insert(Task.create(TODAY, read, 2));
        dao.insert(Task.create(TODAY, meditate, 1));
        dao.insert(Task.create(TODAY, scroll, -2));
    }
}
