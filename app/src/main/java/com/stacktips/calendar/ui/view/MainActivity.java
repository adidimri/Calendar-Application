package com.stacktips.calendar.ui.view;

import static android.view.View.VISIBLE;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.stacktips.calendar.R;
import com.stacktips.calendar.data.model.Note;
import com.stacktips.calendar.ui.adapter.NoteAdapter;
import com.stacktips.calendar.ui.viewmodel.DayViewModel;
import com.stacktips.calendar.utils.SetDayColorDecorator;
import com.stacktips.view.CalendarListener;
import com.stacktips.view.CustomCalendarView;
import com.stacktips.view.DayDecorator;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class MainActivity extends AppCompatActivity  implements NoteAdapter.OnNoteEditedListener {
    CustomCalendarView calendarView;
    private DayViewModel dayViewModel;
    private NoteAdapter noteAdapter;
    private RecyclerView recyclerView;
    private Calendar currentCalendar;
    private FloatingActionButton fab;
    private SetDayColorDecorator setDayColorDecorator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViewModel();
        initRecyclerView();
        initCalendar();
    }

    private void initRecyclerView() {
        // Initialize RecyclerView
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        noteAdapter = new NoteAdapter(this, new ArrayList<>(), this);
        recyclerView.setAdapter(noteAdapter);


        // Set up Floating Action Button (FAB)
        fab = findViewById(R.id.fab_add_note);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dayViewModel.addEmptyNoteToCurrentDay();
            }
        });

        // Add swipe-to-delete feature with visual feedback
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT) {  // Only RIGHT swipe
            @Override
            public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                noteAdapter.removeItem(position); // Remove the note from adapter
                saveNewNotesAsDayValues();
                // Show Snackbar with Undo option
                Snackbar.make(recyclerView, "מטלה נמחקה", Snackbar.LENGTH_LONG)
                        .show();
                noteAdapter.notifyDataSetChanged(); // Ensure RecyclerView refreshes the UI
            }

            @Override
            public void onChildDraw(android.graphics.Canvas c, RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);

                View itemView = viewHolder.itemView;
                NoteAdapter.NoteViewHolder holder = (NoteAdapter.NoteViewHolder) viewHolder;

                // Reset the item background and delete label visibility if not swiped
                if (Math.abs(dX) < itemView.getWidth() * 0.25f) {
                    itemView.setBackgroundColor(Color.TRANSPARENT);  // Reset background
                    holder.deleteLabel.setVisibility(View.GONE);  // Hide delete label
                }

                // Get swipe progress
                float swipeProgress = Math.abs(dX) / itemView.getWidth();

                // Make the item change color and show delete label when swiped right
                if (swipeProgress > 0.25f) {
                    itemView.setBackgroundColor(Color.RED);  // Red background when more than 25% swiped
                    holder.deleteLabel.setVisibility(VISIBLE);  // Show "Delete" label
                }
            }
        }).attachToRecyclerView(recyclerView);
    }

    private void initCalendar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(false);
        getSupportActionBar().setDisplayShowHomeEnabled(false);

        // Initialize CustomCalendarView from layout
        calendarView = findViewById(R.id.calendar_view);

        // Initialize calendar with date
        currentCalendar = Calendar.getInstance(Locale.getDefault());

        // Show Sunday as the first day of the week
        calendarView.setFirstDayOfWeek(Calendar.SUNDAY);

        // Show/hide overflow days of a month
        calendarView.setShowOverflowDate(false);

        // Call refreshCalendar to update the calendar view
        calendarView.refreshCalendar(currentCalendar);

        // Handling custom calendar events
        calendarView.setCalendarListener(new CalendarListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onDateSelected(Date date) {
                SimpleDateFormat dateAsSimpleDateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
                String selectedDate = String.format(dateAsSimpleDateFormat.format(date));
                String todayDate = String.format(dateAsSimpleDateFormat.format(currentCalendar.getTime()));
                if (date.after(currentCalendar.getTime()) && !(selectedDate.equals(todayDate))) {
                    fab.setVisibility(View.INVISIBLE);
                } else {
                    fab.setVisibility(VISIBLE);
                }
                showCurrentDay(date);
                calendarView.markDayAsSelectedDay(date);
            }

            @Override
            public void onMonthChanged(Date date) {
                SimpleDateFormat df = new SimpleDateFormat("MM-yyyy", Locale.getDefault());
                Toast.makeText(MainActivity.this, df.format(date), Toast.LENGTH_SHORT).show();
                SimpleDateFormat dateAsSimpleDateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
                String selectedDate = String.format(dateAsSimpleDateFormat.format(date));
                String todayDate = String.format(dateAsSimpleDateFormat.format(currentCalendar.getTime()));
                if (date.after(currentCalendar.getTime()) && !(selectedDate.equals(todayDate))) {
                    fab.setVisibility(View.INVISIBLE);
                } else {
                    fab.setVisibility(VISIBLE);
                }
                showCurrentDay(date);
                calendarView.markDayAsSelectedDay(date);
            }
        });

        List<DayDecorator> decorators = new ArrayList<>();
        setDayColorDecorator = new SetDayColorDecorator(new HashMap<>());
        decorators.add(setDayColorDecorator);
        calendarView.setDecorators(decorators);
        calendarView.refreshCalendar(currentCalendar);
        showCurrentDay(currentCalendar.getTime());
        dayViewModel.addNextTenDaysToDB(currentCalendar.getTime());
        updateMonthColor();
    }

    private void initViewModel() {
        dayViewModel = new ViewModelProvider(this).get(DayViewModel.class);

        // Observe LiveData from ViewModel
        dayViewModel.getNotes().observe(this, new Observer<List<Note>>() {
            @Override
            public void onChanged(List<Note> notes) {
                noteAdapter.updateNotes(notes);
            }
        });

        dayViewModel.getDayLiveData().observe(this, retrievedDay -> {
            Log.d("RoomDB", "Notes: " + retrievedDay.getNotes());
        });

        dayViewModel.getDateColorsLiveData().observe(this, dateColors -> {
            setDayColorDecorator.setDateColors(dateColors);
            calendarView.refreshCalendar(currentCalendar);
        });
    }

    @Override
    public void onNoteEdited() {
        saveNewNotesAsDayValues();
    }

    public void saveNewNotesAsDayValues() {
        List<Note> notesList = noteAdapter.getNotesList();
        dayViewModel.updateDayNotes(notesList);
        updateMonthColor();
    }

    public void showCurrentDay(Date date) {
        SimpleDateFormat dateAsSimpleDateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        String selectedDate = String.format(dateAsSimpleDateFormat.format(date));
        dayViewModel.updateCurrentDate(selectedDate);
        dayViewModel.getDay(selectedDate);
    }

    public void updateMonthColor() {
        dayViewModel.getAllDays();
        new android.os.Handler().postDelayed(() -> dayViewModel.getAllDays(), 100);
    }

}
