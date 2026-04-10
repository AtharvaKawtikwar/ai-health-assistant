package com.aihealthassistant.ui.dashboard;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aihealthassistant.data.model.DailyInsight;
import com.aihealthassistant.databinding.ItemRecommendationBinding;

import java.util.ArrayList;
import java.util.List;

public class RecommendationAdapter extends RecyclerView.Adapter<RecommendationAdapter.ViewHolder> {
    public interface RecommendationActionListener {
        void onFeedback(DailyInsight item, boolean helpful);
    }

    private final List<DailyInsight> items = new ArrayList<>();
    private final RecommendationActionListener listener;

    public RecommendationAdapter(RecommendationActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<DailyInsight> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemRecommendationBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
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
        private final ItemRecommendationBinding binding;

        ViewHolder(ItemRecommendationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(DailyInsight item, RecommendationActionListener listener) {
            binding.titleText.setText(item.title);
            binding.messageText.setText(item.message);
            binding.priorityChip.setText(item.priority);
            binding.sourceChip.setText("ai".equalsIgnoreCase(item.generated_by) ? "AI coach" : "Rules engine");
            binding.helpfulButton.setOnClickListener(v -> listener.onFeedback(item, true));
            binding.notHelpfulButton.setOnClickListener(v -> listener.onFeedback(item, false));
        }
    }
}
