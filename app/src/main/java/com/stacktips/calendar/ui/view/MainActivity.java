package com.stacktips.calendar.ui.view;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.stacktips.calendar.ui.viewmodel.NoteViewModel;
import com.stacktips.calendar.utils.DisabledColorDecorator;
import com.stacktips.calendar.R;
import com.stacktips.calendar.data.model.Note;
import com.stacktips.calendar.ui.adapter.NoteAdapter;
import com.stacktips.view.CalendarListener;
import com.stacktips.view.CustomCalendarView;
import com.stacktips.view.DayDecorator;
import com.stacktips.view.utils.CalendarUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class MainActivity extends AppCompatActivity {
    CustomCalendarView calendarView;
    private NoteViewModel noteViewModel;
    private NoteAdapter noteAdapter;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(false);
        getSupportActionBar().setDisplayShowHomeEnabled(false);

        // Initialize CustomCalendarView from layout
        calendarView = findViewById(R.id.calendar_view);

        // Initialize calendar with date
        Calendar currentCalendar = Calendar.getInstance(Locale.getDefault());

        // Show Monday as the first day of the week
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
                if (!CalendarUtils.isPastDay(date)) {
                    // Do something when a date is selected
                }
            }

            @Override
            public void onMonthChanged(Date date) {
                SimpleDateFormat df = new SimpleDateFormat("MM-yyyy", Locale.getDefault());
                Toast.makeText(MainActivity.this, df.format(date), Toast.LENGTH_SHORT).show();
            }
        });

        // Adding calendar day decorators
        List<DayDecorator> decorators = new ArrayList<>();
        decorators.add(new DisabledColorDecorator());
        calendarView.setDecorators(decorators);
        calendarView.refreshCalendar(currentCalendar);

        // Initialize RecyclerView
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        noteAdapter = new NoteAdapter(this, new ArrayList<>());
        recyclerView.setAdapter(noteAdapter);

        noteViewModel = new ViewModelProvider(this).get(NoteViewModel.class);

        // Observe LiveData from ViewModel
        noteViewModel.getNotes().observe(this, new Observer<List<Note>>() {
            @Override
            public void onChanged(List<Note> notes) {
                noteAdapter.updateNotes(notes);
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
                noteAdapter.removeItem(position);
            }

            @Override
            public void onChildDraw(android.graphics.Canvas c, RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);

                View itemView = viewHolder.itemView;
                NoteAdapter.NoteViewHolder holder = (NoteAdapter.NoteViewHolder) viewHolder;

                // Get swipe progress
                float swipeProgress = Math.abs(dX) / itemView.getWidth();

                // Make the item change color and show delete label when swiped right
                if (swipeProgress > 0.25f) {
                    itemView.setBackgroundColor(Color.RED);  // Red background when more than 50% swiped
                    holder.deleteLabel.setVisibility(View.VISIBLE);  // Show "Delete" label
                } else {
                    itemView.setBackgroundColor(Color.TRANSPARENT);  // Default background
                    holder.deleteLabel.setVisibility(View.GONE);  // Hide "Delete" label
                }
            }
        }).attachToRecyclerView(recyclerView);
    }
}