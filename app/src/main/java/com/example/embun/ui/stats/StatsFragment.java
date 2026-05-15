package com.example.embun.ui.stats;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.embun.R;
import com.example.embun.data.pojo.MoodCount;
import com.example.embun.util.DateUtils;
import com.example.embun.util.MoodPalette;
import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatsFragment extends Fragment {

    private StatsViewModel viewModel;

    private TextView tvMonth;
    private ImageButton btnPrev;
    private ImageButton btnNext;
    private View emptyState;
    private View statsContent;
    private ImageView ivDominantIcon;
    private TextView tvDominantLabel;
    private TextView tvTotalCount;
    private HorizontalBarChart chart;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stats, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvMonth = view.findViewById(R.id.tv_month);
        btnPrev = view.findViewById(R.id.btn_prev_month);
        btnNext = view.findViewById(R.id.btn_next_month);
        emptyState = view.findViewById(R.id.empty_state);
        statsContent = view.findViewById(R.id.stats_content);
        ivDominantIcon = view.findViewById(R.id.iv_dominant_icon);
        tvDominantLabel = view.findViewById(R.id.tv_dominant_label);
        tvTotalCount = view.findViewById(R.id.tv_total_count);
        chart = view.findViewById(R.id.chart_distribution);

        viewModel = new ViewModelProvider(this).get(StatsViewModel.class);

        btnPrev.setOnClickListener(v -> viewModel.prevMonth());
        btnNext.setOnClickListener(v -> viewModel.nextMonth());

        setupChart();

        viewModel.getSelectedMonth().observe(getViewLifecycleOwner(), this::renderMonthLabel);
        viewModel.getTotalCount().observe(getViewLifecycleOwner(), this::renderTotal);
        viewModel.getDistribution().observe(getViewLifecycleOwner(), this::renderDistribution);
    }

    private void renderMonthLabel(YearMonth ym) {
        if (ym == null) return;
        tvMonth.setText(DateUtils.formatMonthYearIndonesian(ym));
    }

    private void renderTotal(Integer total) {
        int t = total == null ? 0 : total;
        tvTotalCount.setText(String.valueOf(t));
        boolean empty = t == 0;
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        statsContent.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void renderDistribution(List<MoodCount> data) {
        if (data == null) data = Collections.emptyList();

        Map<String, Integer> byMood = new HashMap<>();
        String dominant = null;
        int dominantCount = -1;
        for (MoodCount mc : data) {
            byMood.put(mc.mood, mc.count);
            if (mc.count > dominantCount) {
                dominantCount = mc.count;
                dominant = mc.mood;
            }
        }

        if (dominant == null) {
            tvDominantLabel.setText("—");
            ivDominantIcon.setImageDrawable(null);
        } else {
            tvDominantLabel.setText(getString(MoodPalette.labelOf(dominant)));
            int dominantColor = ContextCompat.getColor(requireContext(), MoodPalette.colorOf(dominant));
            tvDominantLabel.setTextColor(dominantColor);
            int iconRes = MoodPalette.iconOf(dominant);
            if (iconRes != 0) {
                ivDominantIcon.setImageResource(iconRes);
                ImageViewCompat.setImageTintList(ivDominantIcon, ColorStateList.valueOf(dominantColor));
            }
        }

        // Build chart entries — one bar per mood (always 7 bars, mood without
        // entries shows zero).
        List<BarEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        // Reverse order so first mood appears at top of horizontal bar chart.
        List<String> ordered = new ArrayList<>(MoodPalette.ALL);
        Collections.reverse(ordered);
        for (int i = 0; i < ordered.size(); i++) {
            String mood = ordered.get(i);
            int count = byMood.getOrDefault(mood, 0);
            entries.add(new BarEntry(i, count));
            colors.add(ContextCompat.getColor(requireContext(), MoodPalette.colorOf(mood)));
            labels.add(getString(MoodPalette.labelOf(mood)));
        }

        BarDataSet ds = new BarDataSet(entries, "");
        ds.setColors(colors);
        ds.setValueTextColor(ContextCompat.getColor(requireContext(), R.color.embun_text_primary));
        ds.setValueTextSize(11f);
        ds.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int v = Math.round(value);
                return v == 0 ? "" : String.valueOf(v);
            }
        });

        BarData barData = new BarData(ds);
        barData.setBarWidth(0.6f);

        XAxis xAxis = chart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setLabelCount(labels.size());

        chart.setData(barData);
        chart.notifyDataSetChanged();
        chart.invalidate();
    }

    private void setupChart() {
        int textColor = ContextCompat.getColor(requireContext(), R.color.embun_text_secondary);

        chart.getDescription().setEnabled(false);
        chart.setDrawGridBackground(false);
        chart.setDrawBorders(false);
        chart.setTouchEnabled(false);
        chart.setPinchZoom(false);
        chart.setDoubleTapToZoomEnabled(false);
        chart.setExtraOffsets(8f, 4f, 16f, 4f);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawAxisLine(false);
        xAxis.setDrawGridLines(false);
        xAxis.setTextColor(textColor);
        xAxis.setTextSize(11f);
        xAxis.setGranularity(1f);

        YAxis leftAxis = chart.getAxisLeft();
        leftAxis.setDrawAxisLine(false);
        leftAxis.setDrawGridLines(false);
        leftAxis.setDrawLabels(false);
        leftAxis.setAxisMinimum(0f);

        YAxis rightAxis = chart.getAxisRight();
        rightAxis.setEnabled(false);

        chart.getLegend().setEnabled(false);
    }
}
