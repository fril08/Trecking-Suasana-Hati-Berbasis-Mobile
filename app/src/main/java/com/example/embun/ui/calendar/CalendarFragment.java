package com.example.embun.ui.calendar;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.embun.R;
import com.example.embun.ui.detail.EntryDetailActivity;
import com.example.embun.ui.entry.EntryEditorActivity;
import com.example.embun.util.DateUtils;
import com.example.embun.util.MoodPalette;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Map;

public class CalendarFragment extends Fragment {

    private CalendarViewModel viewModel;

    private TextView tvMonth;
    private ImageButton btnPrev;
    private ImageButton btnNext;
    private CalendarHeatmapView calendarView;
    private ChipGroup legend;

    private Map<LocalDate, String> currentMoodMap = java.util.Collections.emptyMap();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_calendar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvMonth = view.findViewById(R.id.tv_month);
        btnPrev = view.findViewById(R.id.btn_prev_month);
        btnNext = view.findViewById(R.id.btn_next_month);
        calendarView = view.findViewById(R.id.calendar_view);
        legend = view.findViewById(R.id.legend);

        viewModel = new ViewModelProvider(this).get(CalendarViewModel.class);

        btnPrev.setOnClickListener(v -> viewModel.prevMonth());
        btnNext.setOnClickListener(v -> viewModel.nextMonth());

        calendarView.setOnDateClickListener(this::onDateTapped);

        viewModel.getSelectedMonth().observe(getViewLifecycleOwner(), this::renderMonth);
        viewModel.getMoodByDate().observe(getViewLifecycleOwner(), data -> {
            currentMoodMap = data == null ? java.util.Collections.emptyMap() : data;
            calendarView.setMoodData(currentMoodMap);
        });

        buildLegend();
    }

    private void renderMonth(YearMonth ym) {
        if (ym == null) return;
        tvMonth.setText(DateUtils.formatMonthYearIndonesian(ym));
        calendarView.setYearMonth(ym);
    }

    private void onDateTapped(LocalDate date) {
        if (date.isAfter(LocalDate.now())) {
            // EC-05: future dates not allowed.
            return;
        }
        String mood = currentMoodMap.get(date);
        if (mood != null) {
            // Need entry id to open detail. Look up async.
            viewModel.getMoodByDate(); // (no-op, mood lookup is local; we resolve id below)
            String iso = DateUtils.format(date);
            ((com.example.embun.EmbunApplication) requireActivity().getApplication())
                    .getRepository()
                    .getEntryByDateAsync(iso, entry -> requireActivity().runOnUiThread(() -> {
                        if (entry == null) {
                            // Defensive: race-condition fallback.
                            startActivity(EntryEditorActivity.createIntent(requireContext(), iso));
                        } else {
                            startActivity(EntryDetailActivity.intent(requireContext(), entry.id));
                        }
                    }));
        } else {
            startActivity(EntryEditorActivity.createIntent(requireContext(), DateUtils.format(date)));
        }
    }

    private void buildLegend() {
        legend.removeAllViews();
        for (String mood : MoodPalette.ALL) {
            Chip chip = new Chip(requireContext());
            chip.setText(getString(MoodPalette.labelOf(mood)));
            chip.setClickable(false);
            chip.setCheckable(false);
            chip.setEnsureMinTouchTargetSize(false);
            int color = ContextCompat.getColor(requireContext(), MoodPalette.colorOf(mood));
            chip.setChipBackgroundColor(ColorStateList.valueOf(color));
            chip.setTextAppearance(R.style.TextAppearance_Embun_Caption);
            // setTextAppearance applies text_secondary which has near-identical
            // luminance to mood swatches in dark mode → label invisible.
            // Override with TEXT_ON_MOOD (warm dark brown) for WCAG AA contrast.
            chip.setTextColor(MoodPalette.TEXT_ON_MOOD);
            legend.addView(chip);
        }
    }
}
