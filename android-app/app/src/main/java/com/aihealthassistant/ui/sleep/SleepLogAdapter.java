package com.aihealthassistant.ui.sleep;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aihealthassistant.data.model.SleepLog;
import com.aihealthassistant.databinding.ItemSleepLogBinding;

import java.util.ArrayList;
import java.util.List;

public class SleepLogAdapter extends RecyclerView.Adapter<SleepLogAdapter.ViewHolder> {
    public interface SleepActionListener {
        void onDelete(SleepLog item);
    }

    private final List<SleepLog> items = new ArrayList<>();
    private final SleepActionListener listener;

    public SleepLogAdapter(SleepActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<SleepLog> logs) {
        items.clear();
        if (logs != null) {
            items.addAll(logs);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemSleepLogBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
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
        private final ItemSleepLogBinding binding;

        ViewHolder(ItemSleepLogBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(SleepLog item, SleepActionListener listener) {
            binding.durationText.setText(item.duration_hours + " h");
            binding.rangeText.setText(item.sleep_start + " → " + item.sleep_end);
            binding.qualityText.setText("Quality " + item.quality_rating + "/5");
            binding.deleteButton.setOnClickListener(v -> listener.onDelete(item));
        }
    }
}

