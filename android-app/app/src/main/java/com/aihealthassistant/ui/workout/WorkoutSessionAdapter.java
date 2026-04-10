package com.aihealthassistant.ui.workout;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aihealthassistant.data.model.WorkoutSession;
import com.aihealthassistant.databinding.ItemWorkoutSessionBinding;

import java.util.ArrayList;
import java.util.List;

public class WorkoutSessionAdapter extends RecyclerView.Adapter<WorkoutSessionAdapter.ViewHolder> {
    public interface WorkoutActionListener {
        void onDelete(WorkoutSession item);
    }

    private final List<WorkoutSession> items = new ArrayList<>();
    private final WorkoutActionListener listener;

    public WorkoutSessionAdapter(WorkoutActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<WorkoutSession> sessions) {
        items.clear();
        if (sessions != null) {
            items.addAll(sessions);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemWorkoutSessionBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemWorkoutSessionBinding binding;

        ViewHolder(ItemWorkoutSessionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(WorkoutSession item, WorkoutActionListener listener) {
            binding.nameText.setText(item.workout_type + " • " + item.muscle_group);
            int exerciseCount = item.exercises == null ? 0 : item.exercises.size();
            binding.detailsText.setText(item.duration_minutes + " min • Energy " + item.energy_rating + "/5 • " + exerciseCount + " exercises");
            binding.notesText.setText(item.notes == null || item.notes.isEmpty() ? "No notes" : item.notes);
            binding.deleteButton.setOnClickListener(v -> listener.onDelete(item));
        }
    }
}

