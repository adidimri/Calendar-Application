package com.adidimri.momentum.ui.main;

import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.text.BidiFormatter;
import androidx.core.text.TextDirectionHeuristicsCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.viewmodel.ViewModelInitializer;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.adidimri.momentum.R;
import com.adidimri.momentum.data.local.Task;
import com.adidimri.momentum.domain.TaskRules;
import com.adidimri.momentum.ui.theme.ThemeSettings;
import com.adidimri.momentum.util.DateConversions;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.stacktips.view.CalendarListener;
import com.stacktips.view.CustomCalendarView;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * The only screen: a month calendar tinted by momentum, and the selected day's tasks below it.
 *
 * <p>This class only wires views to {@link MainViewModel}: it renders state and forwards user
 * events. All logic lives in the ViewModel and the domain layer.
 */
public class MainActivity extends AppCompatActivity implements TaskAdapter.Listener {

    private static final long THEME_FADE_MILLIS = 300;

    private MainViewModel viewModel;

    private CustomCalendarView calendarView;
    private RecyclerView taskList;
    private TextView emptyState;
    private TextView selectedDateLabel;
    private TextView dayStatsLabel;
    private FloatingActionButton addButton;

    private final MomentumDayDecorator momentumDecorator = new MomentumDayDecorator();
    private TaskAdapter adapter;

    /** The night bit of the configuration the views were last built with. */
    private int builtNightMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                ViewModelProvider.Factory.from((ViewModelInitializer<?>) MainViewModel.INITIALIZER)
        ).get(MainViewModel.class);

        buildContent();
    }

    /** Inflates the screen with the current theme and connects it to the ViewModel. */
    private void buildContent() {
        builtNightMode = nightMode(getResources().getConfiguration());
        setContentView(R.layout.activity_main);
        bindViews();
        setUpToolbarMenu();
        applyWindowInsets();
        setUpCalendar();
        setUpTaskList();
        observeState();
    }

    /**
     * Light/dark switches arrive here instead of recreating the activity (the manifest declares
     * {@code configChanges="uiMode"}). Recreating would blank the screen for a moment; instead the
     * views are rebuilt in place under a snapshot of the old screen, which then fades out.
     */
    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (nightMode(newConfig) == builtNightMode) {
            return;
        }
        ViewGroup decor = (ViewGroup) getWindow().getDecorView();
        Bitmap snapshot = snapshot(decor);

        removeStateObservers();
        // The window background sits behind the layout (below the task list, under the system
        // bars). The window resolves it once at creation, so repaint it from the new theme.
        getWindow().setBackgroundDrawable(new ColorDrawable(themeColor(android.R.attr.colorBackground)));
        buildContent();
        // Light or dark status and navigation bar icons to match the new background.
        EdgeToEdge.enable(this);

        if (snapshot != null) {
            crossFadeFrom(decor, snapshot);
        }
    }

    private int themeColor(int attr) {
        TypedValue value = new TypedValue();
        getTheme().resolveAttribute(attr, value, true);
        return value.data;
    }

    private static int nightMode(Configuration config) {
        return config.uiMode & Configuration.UI_MODE_NIGHT_MASK;
    }

    @Nullable
    private static Bitmap snapshot(View view) {
        if (view.getWidth() == 0 || view.getHeight() == 0) {
            return null;
        }
        Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(bitmap));
        return bitmap;
    }

    /** Lays the old screen over the new one and fades it out. */
    private void crossFadeFrom(ViewGroup decor, Bitmap snapshot) {
        ImageView overlay = new ImageView(this);
        overlay.setImageBitmap(snapshot);
        overlay.setScaleType(ImageView.ScaleType.MATRIX);
        overlay.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        // Swallow touches while the fade runs.
        overlay.setClickable(true);
        decor.addView(overlay, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        overlay.animate()
                .alpha(0f)
                .setDuration(THEME_FADE_MILLIS)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(() -> {
                    decor.removeView(overlay);
                    snapshot.recycle();
                });
    }

    private void removeStateObservers() {
        viewModel.getTasks().removeObservers(this);
        viewModel.getMomentum().removeObservers(this);
        viewModel.getSelectedDate().removeObservers(this);
        viewModel.getCanAddTasks().removeObservers(this);
        viewModel.getSummary().removeObservers(this);
    }

    private void bindViews() {
        calendarView = findViewById(R.id.calendar_view);
        taskList = findViewById(R.id.task_list);
        emptyState = findViewById(R.id.empty_state);
        selectedDateLabel = findViewById(R.id.selected_date);
        dayStatsLabel = findViewById(R.id.day_stats);
        addButton = findViewById(R.id.fab_add_task);
        addButton.setOnClickListener(v -> viewModel.addTask(getString(R.string.default_task_name)));
    }

    /** The overflow (three dots) menu: its "Dark mode" item switches between light and dark. */
    private void setUpToolbarMenu() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        MenuItem darkMode = toolbar.getMenu().findItem(R.id.action_dark_mode);
        darkMode.setChecked(ThemeSettings.isDarkModeActive(this));
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_dark_mode) {
                boolean dark = !item.isChecked();
                item.setChecked(dark);
                // Applies app-wide; this screen then cross-fades in onConfigurationChanged.
                ThemeSettings.setDarkMode(this, dark);
                return true;
            }
            return false;
        });
    }

    private void applyWindowInsets() {
        View toolbar = findViewById(R.id.toolbar);
        int listBottomPadding = taskList.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root), (root, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            toolbar.setPadding(bars.left, bars.top, bars.right, 0);
            taskList.setPadding(taskList.getPaddingLeft(), taskList.getPaddingTop(),
                    taskList.getPaddingRight(), listBottomPadding + bars.bottom);
            addButton.setTranslationY(-bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        // When the content is rebuilt for a light/dark switch, the new views need the insets too.
        ViewCompat.requestApplyInsets(findViewById(R.id.root));
    }

    private void setUpCalendar() {
        calendarView.setFirstDayOfWeek(Calendar.SUNDAY);
        calendarView.setShowOverflowDate(false);
        calendarView.setDecorators(Collections.singletonList(momentumDecorator));
        Calendar initialMonth = Calendar.getInstance();
        LocalDate selected = viewModel.getSelectedDate().getValue();
        if (selected != null) {
            initialMonth.setTime(DateConversions.toDate(selected));
        }
        calendarView.refreshCalendar(initialMonth);

        calendarView.setCalendarListener(new CalendarListener() {
            @Override
            public void onDateSelected(Date date) {
                viewModel.selectDate(DateConversions.toLocalDate(date));
            }

            @Override
            public void onMonthChanged(Date date) {
                viewModel.selectDate(DateConversions.toLocalDate(date));
            }
        });
    }

    private void setUpTaskList() {
        adapter = new TaskAdapter(this);
        taskList.setLayoutManager(new LinearLayoutManager(this));
        taskList.setAdapter(adapter);
        new ItemTouchHelper(new SwipeToDeleteCallback()).attachToRecyclerView(taskList);
    }

    private void observeState() {
        viewModel.getTasks().observe(this, tasks -> {
            adapter.submitList(tasks);
            renderEmptyState(tasks);
        });

        viewModel.getMomentum().observe(this, momentum -> {
            momentumDecorator.setMomentum(momentum);
            redrawCalendar();
        });

        viewModel.getSelectedDate().observe(this, this::markSelected);

        viewModel.getCanAddTasks().observe(this, canAdd -> {
            if (Boolean.TRUE.equals(canAdd)) {
                addButton.show();
            } else {
                addButton.hide();
            }
            renderEmptyState(viewModel.getTasks().getValue());
        });

        DateTimeFormatter dateFormat = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL);
        viewModel.getSummary().observe(this, summary -> {
            selectedDateLabel.setText(summary.date.format(dateFormat));
            // Wrap signed numbers as LTR so "+5" doesn't render as "5+" in right-to-left locales.
            BidiFormatter bidi = BidiFormatter.getInstance();
            dayStatsLabel.setText(getString(R.string.day_stats,
                    bidi.unicodeWrap(TaskAdapter.formatSigned(summary.dayScore), TextDirectionHeuristicsCompat.LTR),
                    bidi.unicodeWrap(TaskAdapter.formatSigned(summary.momentum), TextDirectionHeuristicsCompat.LTR)));
        });
    }

    private void renderEmptyState(List<Task> tasks) {
        boolean empty = tasks == null || tasks.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        boolean canAdd = Boolean.TRUE.equals(viewModel.getCanAddTasks().getValue());
        emptyState.setText(canAdd ? R.string.empty_tasks : R.string.empty_future);
    }

    // region Calendar helpers

    /** Re-renders the visible month (keeps the user's month, unlike resetting to "today"). */
    private void redrawCalendar() {
        Calendar visibleMonth = calendarView.getCurrentCalendar();
        calendarView.refreshCalendar(visibleMonth != null ? visibleMonth : Calendar.getInstance());
        LocalDate selected = viewModel.getSelectedDate().getValue();
        if (selected != null) {
            markSelected(selected);
        }
    }

    private void markSelected(LocalDate date) {
        Calendar visible = calendarView.getCurrentCalendar();
        if (visible != null && YearMonth.from(DateConversions.toLocalDate(visible.getTime()))
                .equals(YearMonth.from(date))) {
            calendarView.markDayAsSelectedDay(DateConversions.toDate(date));
        }
    }

    // endregion

    // region Task editing

    @Override
    public void onNameClicked(@NonNull Task task) {
        showEditDialog(R.string.edit_name_title, task.getName(), InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
                R.string.error_invalid_name, input -> viewModel.renameTask(task, input));
    }

    @Override
    public void onScoreClicked(@NonNull Task task) {
        showEditDialog(R.string.edit_score_title, String.valueOf(task.getScore()),
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED,
                R.string.error_invalid_score, input -> viewModel.updateScore(task, input));
    }

    private interface InputHandler {
        /** @return {@code true} if the input was accepted and the dialog can close. */
        boolean onInput(String input);
    }

    private void showEditDialog(@StringRes int title, String initialValue, int inputType,
                                @StringRes int errorMessage, InputHandler handler) {
        TextInputLayout inputLayout = new TextInputLayout(this);
        int padding = getResources().getDimensionPixelSize(R.dimen.swipe_icon_margin);
        inputLayout.setPadding(padding, padding / 2, padding, 0);
        TextInputEditText input = new TextInputEditText(inputLayout.getContext());
        input.setInputType(inputType);
        input.setText(initialValue);
        input.setSelectAllOnFocus(true);
        if ((inputType & InputType.TYPE_CLASS_NUMBER) != 0) {
            input.setTextDirection(View.TEXT_DIRECTION_LTR);
        }
        inputLayout.addView(input);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(title)
                .setView(inputLayout)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.setOnShowListener(d -> {
            input.requestFocus();
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String value = input.getText() == null ? "" : input.getText().toString();
                if (handler.onInput(value)) {
                    dialog.dismiss();
                } else {
                    inputLayout.setError(getString(errorMessage));
                }
            });
        });
        Objects.requireNonNull(dialog.getWindow()).setSoftInputMode(
                android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        dialog.show();
    }

    private void onTaskSwiped(Task task) {
        viewModel.deleteTask(task);
        Snackbar.make(findViewById(R.id.root), R.string.task_deleted, Snackbar.LENGTH_LONG)
                .setAnchorView(addButton.getVisibility() == View.VISIBLE ? addButton : null)
                .setAction(R.string.undo, v -> viewModel.restoreTask(task))
                .show();
    }

    // endregion

    /** Swipe a task either way to delete it, with a red background and trash icon. */
    private final class SwipeToDeleteCallback extends ItemTouchHelper.SimpleCallback {

        private final ColorDrawable background = new ColorDrawable(
                ContextCompat.getColor(MainActivity.this, R.color.swipe_delete));
        private final Drawable icon = Objects.requireNonNull(
                ContextCompat.getDrawable(MainActivity.this, R.drawable.ic_delete));
        private final int iconMargin = getResources().getDimensionPixelSize(R.dimen.swipe_icon_margin);

        SwipeToDeleteCallback() {
            super(0, ItemTouchHelper.START | ItemTouchHelper.END);
        }

        @Override
        public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder,
                              @NonNull RecyclerView.ViewHolder target) {
            return false;
        }

        @Override
        public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
            int position = viewHolder.getBindingAdapterPosition();
            if (position != RecyclerView.NO_POSITION) {
                onTaskSwiped(adapter.getTaskAt(position));
            }
        }

        @Override
        public void onChildDraw(@NonNull Canvas canvas, @NonNull RecyclerView recyclerView,
                                @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY,
                                int actionState, boolean isCurrentlyActive) {
            View item = viewHolder.itemView;
            if (dX != 0) {
                int top = item.getTop();
                int bottom = item.getBottom();
                int iconTop = top + (item.getHeight() - icon.getIntrinsicHeight()) / 2;
                if (dX > 0) {
                    background.setBounds(item.getLeft(), top, item.getLeft() + (int) dX, bottom);
                    int iconLeft = item.getLeft() + iconMargin;
                    icon.setBounds(iconLeft, iconTop, iconLeft + icon.getIntrinsicWidth(),
                            iconTop + icon.getIntrinsicHeight());
                } else {
                    background.setBounds(item.getRight() + (int) dX, top, item.getRight(), bottom);
                    int iconRight = item.getRight() - iconMargin;
                    icon.setBounds(iconRight - icon.getIntrinsicWidth(), iconTop, iconRight,
                            iconTop + icon.getIntrinsicHeight());
                }
                background.draw(canvas);
                if (Math.abs(dX) > iconMargin * 2) {
                    icon.draw(canvas);
                }
            }
            super.onChildDraw(canvas, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
        }
    }
}
