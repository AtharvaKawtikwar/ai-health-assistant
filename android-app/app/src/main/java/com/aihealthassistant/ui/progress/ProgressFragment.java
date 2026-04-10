package com.aihealthassistant.ui.progress;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.aihealthassistant.data.model.WeeklyDashboardResponse;
import com.aihealthassistant.data.repository.HealthRepository;
import com.aihealthassistant.data.repository.RepositoryCallback;
import com.aihealthassistant.databinding.FragmentProgressBinding;
import com.aihealthassistant.util.DateUtils;
import com.aihealthassistant.util.UiUtils;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;

import java.util.ArrayList;
import java.util.List;

public class ProgressFragment extends Fragment {
    private FragmentProgressBinding binding;
    private final HealthRepository repository = new HealthRepository();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProgressBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        repository.getWeeklyDashboard(DateUtils.daysAgo(6), new RepositoryCallback<WeeklyDashboardResponse>() {
            @Override
            public void onSuccess(WeeklyDashboardResponse data) {
                binding.averageSleepValue.setText(data.average_sleep + " h");
                binding.totalWorkoutsValue.setText(String.valueOf(data.total_workouts));
                binding.consistencyValue.setText(data.consistency_score + "%");
                renderChart(data);
            }

            @Override
            public void onError(String message) {
                UiUtils.toast(requireContext(), message);
            }
        });
    }

    private void renderChart(WeeklyDashboardResponse data) {
        List<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0, data.protein_target_hit_rate));
        entries.add(new BarEntry(1, data.calorie_target_hit_rate));
        entries.add(new BarEntry(2, data.consistency_score));

        BarDataSet dataSet = new BarDataSet(entries, "Weekly metrics");
        dataSet.setColors(new int[]{Color.parseColor("#2D6CDF"), Color.parseColor("#11B57C"), Color.parseColor("#F19A38")});
        BarData chartData = new BarData(dataSet);
        binding.progressChart.setData(chartData);
        binding.progressChart.getDescription().setEnabled(false);
        binding.progressChart.getLegend().setEnabled(false);
        binding.progressChart.getAxisRight().setEnabled(false);
        binding.progressChart.getAxisLeft().setAxisMaximum(100f);
        binding.progressChart.getAxisLeft().setAxisMinimum(0f);
        XAxis xAxis = binding.progressChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        binding.progressChart.invalidate();
    }
}
