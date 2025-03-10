package com.stacktips.calendar.ui.adapter;

import android.content.Context;
import android.graphics.Color;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.TextView;
import android.app.AlertDialog;

import com.stacktips.calendar.R;
import com.stacktips.calendar.data.model.Note;

import java.util.ArrayList;
import java.util.List;

public class NoteAdapter extends ArrayAdapter<Note> {
    private List<Note> notes;

    public NoteAdapter(Context context, List<Note> notes) {
        super(context, 0, notes);
        this.notes = notes;
    }

    public void updateNotes(List<Note> newNotes) {
        this.notes.clear();  // Clear existing data
        this.notes.addAll(newNotes);  // Add new data
        notifyDataSetChanged();  // Refresh ListView
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.note_list, parent, false);
        }

        Note note = getItem(position);
        TextView nameTextView = convertView.findViewById(R.id.note_name);
        TextView scoreTextView = convertView.findViewById(R.id.note_score);

        nameTextView.setText(note.getName());
        scoreTextView.setText(note.getScore());

        // Handle click on name (edit note name)
        nameTextView.setOnClickListener(v -> showEditDialog("Edit Note Name", note.getName(), newName -> {
            note.setName(newName);
            notifyDataSetChanged(); // Refresh ListView
        }));

        // Handle click on score (edit score)
        scoreTextView.setOnClickListener(v -> showEditDialog("Edit Score", note.getScore(), newScore -> {
            note.setScore(newScore);
            notifyDataSetChanged(); // Refresh ListView
        }));

        return convertView;
    }

    // Show AlertDialog to edit text
    private void showEditDialog(String title, String oldValue, OnTextUpdatedListener listener) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(title);

        final EditText input = new EditText(getContext());
        input.setText(oldValue);
        input.setGravity(android.view.Gravity.CENTER);
        input.setTextColor(Color.BLACK);
        if (title.equals("Edit Score")) {
            input.setInputType(InputType.TYPE_CLASS_NUMBER); // Numeric input for score
        }
        builder.setView(input);

        builder.setPositiveButton("OK", (dialog, which) -> {
            String newValue = input.getText().toString().trim();
            if (!newValue.isEmpty()) {
                listener.onTextUpdated(newValue);
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    // Functional interface for updating text
    private interface OnTextUpdatedListener {
        void onTextUpdated(String newText);
    }
}
