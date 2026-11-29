package com.adidimri.momentum.ui.main;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.adidimri.momentum.R;
import com.adidimri.momentum.data.local.Task;

import java.util.Locale;

/** Renders the selected day's tasks. Uses {@link DiffUtil} so edits animate in place. */
final class TaskAdapter extends ListAdapter<Task, TaskAdapter.TaskViewHolder> {

    interface Listener {
        void onNameClicked(@NonNull Task task);

        void onScoreClicked(@NonNull Task task);
    }

    private static final DiffUtil.ItemCallback<Task> DIFF = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull Task oldItem, @NonNull Task newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Task oldItem, @NonNull Task newItem) {
            return oldItem.equals(newItem);
        }
    };

    private final Listener listener;

    TaskAdapter(@NonNull Listener listener) {
        super(DIFF);
        this.listener = listener;
        setHasStableIds(true);
    }

    @Override
    public long getItemId(int position) {
        return getItem(position).getId();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = getItem(position);
        holder.name.setText(task.getName());
        holder.score.setText(formatSigned(task.getScore()));
        holder.score.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(holder.itemView.getContext(), scoreColor(task.getScore()))));
        holder.name.setOnClickListener(v -> listener.onNameClicked(task));
        holder.score.setOnClickListener(v -> listener.onScoreClicked(task));
    }

    Task getTaskAt(int position) {
        return getItem(position);
    }

    static String formatSigned(int value) {
        return value > 0 ? String.format(Locale.ROOT, "+%d", value) : String.valueOf(value);
    }

    private static int scoreColor(int score) {
        if (score > 0) return R.color.score_positive;
        if (score < 0) return R.color.score_negative;
        return R.color.score_neutral;
    }

    static final class TaskViewHolder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView score;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.task_name);
            score = itemView.findViewById(R.id.task_score);
        }
    }
}
