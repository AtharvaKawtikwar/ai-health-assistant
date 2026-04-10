package com.aihealthassistant.ui.food;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aihealthassistant.data.model.FoodLog;
import com.aihealthassistant.databinding.ItemFoodLogBinding;

import java.util.ArrayList;
import java.util.List;

public class FoodLogAdapter extends RecyclerView.Adapter<FoodLogAdapter.ViewHolder> {
    public interface FoodActionListener {
        void onDelete(FoodLog item);
    }

    private final List<FoodLog> items = new ArrayList<>();
    private final FoodActionListener listener;

    public FoodLogAdapter(FoodActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<FoodLog> logs) {
        items.clear();
        if (logs != null) {
            items.addAll(logs);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemFoodLogBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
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
        private final ItemFoodLogBinding binding;

        ViewHolder(ItemFoodLogBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(FoodLog item, FoodActionListener listener) {
            binding.nameText.setText(item.food_name);
            binding.detailsText.setText(item.meal_type + " • " + item.quantity);
            binding.macroText.setText(item.calories + " kcal • P " + item.protein + " • C " + item.carbs + " • F " + item.fats);
            binding.deleteButton.setOnClickListener(v -> listener.onDelete(item));
        }
    }
}

