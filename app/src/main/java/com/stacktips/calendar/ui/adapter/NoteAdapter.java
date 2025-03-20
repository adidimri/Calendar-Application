package com.stacktips.calendar.ui.adapter;

import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;
import android.app.AlertDialog;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.stacktips.calendar.R;
import com.stacktips.calendar.data.model.Note;

import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {
    private List<Note> notes;
    private Context context;
    private OnNoteEditedListener onNoteEditedListener;

    public NoteAdapter(Context context, List<Note> notes, OnNoteEditedListener listener) {
        this.context = context;
        this.notes = notes;
        this.onNoteEditedListener = listener;
    }

    public void updateNotes(List<Note> newNotes) {
        this.notes.clear();
        this.notes.addAll(newNotes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.note_list, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        holder.deleteLabel.setVisibility(View.GONE);  // Hide delete label
        holder.itemView.setBackgroundColor(Color.TRANSPARENT);
        Note note = notes.get(position);
        holder.nameTextView.setText(note.getName());
        holder.scoreTextView.setText(String.valueOf(note.getScore()));

        // Handle click on name (edit note name)
        holder.nameTextView.setOnClickListener(v -> showEditDialog("Edit Note Name", note.getName(), onNoteEditedListener, newName -> {
            note.setName(newName);
            notifyItemChanged(position);
        }));

        // Handle click on score (edit score)
        holder.scoreTextView.setOnClickListener(v -> showEditDialog("Edit Score", String.valueOf(note.getScore()), onNoteEditedListener,  newScore -> {
            if (isValidInteger(newScore)) {
                int score = Integer.parseInt(newScore);
                // Validate that the score is between -10 and 10
                if (score >= -10 && score <= 10) {
                    note.setScore(score);
                    notifyItemChanged(position);
                } else {
                    // Show an error message if the score is out of bounds
                    showError("הציון חייב להיות בין 10- ל10");
                }
            }
        }));
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    public boolean isValidInteger(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        return str.matches("-?\\d+");  // Allows optional negative sign and digits only
    }

    // Remove item at the given position
    public void removeItem(int position) {
        if (position >= 0 && position < notes.size()) {
            notes.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, notes.size());
        }
    }

    // Restore item to its original position
    public void restoreItem(Note item, int position) {
        notes.add(position, item);
        notifyItemInserted(position);
        notifyItemRangeChanged(position, notes.size());
    }

    public List<Note> getNotesList() {
        return notes;
    }

    // ViewHolder class
    public static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        TextView scoreTextView;
        View itemView;
        public TextView deleteLabel;

        public NoteViewHolder(View itemView) {
            super(itemView);
            this.itemView = itemView;
            nameTextView = itemView.findViewById(R.id.note_name);
            scoreTextView = itemView.findViewById(R.id.note_score);
            deleteLabel = itemView.findViewById(R.id.delete_label);
        }
    }

    // Show AlertDialog to edit text
    private void showEditDialog(String title, String oldValue, OnNoteEditedListener onNoteEditedListener, OnTextUpdatedListener onTextUpdatedListener) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(title);

        final EditText input = new EditText(context);
        input.setText(oldValue);
        input.setGravity(android.view.Gravity.CENTER);
        input.setTextColor(Color.BLACK);
        if (title.equals("Edit Score")) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                input.setTextDirection(View.TEXT_DIRECTION_LTR);
            }
            input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
        }
        builder.setView(input);


        builder.setPositiveButton("OK", (dialog, which) -> {
            String newNoteName = input.getText().toString().trim();
            if (!newNoteName.isEmpty()) {
                if (isNewNoteNameAlreadyExist(newNoteName)) {
                    newNoteName = createNewNoteName(newNoteName, 1);
                }
                onTextUpdatedListener.onTextUpdated(newNoteName);
                onNoteEditedListener.onNoteEdited();
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private String createNewNoteName(String newNoteName, int counter) {
        String newName = newNoteName + " " + counter;
        if (isNewNoteNameAlreadyExist(newName)) {
            newName = createNewNoteName(newNoteName, counter + 1);
        } else {
            return newName;
        }
        return newName;
    }

    private boolean isNewNoteNameAlreadyExist(String newNoteName) {
        for (Note note : notes) {
            if (newNoteName.equals(note.getName())) {
                return true;
            }
        }
        return false;
    }

    // Functional interface for updating text
    private interface OnTextUpdatedListener {
        void onTextUpdated(String newText);
    }

    public interface OnNoteEditedListener {
        void onNoteEdited();
    }

    private void showError(String message) {
        // You can use a Toast or an AlertDialog to show the error message
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }
}