package com.example.embun.ui.search;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.embun.R;
import com.example.embun.data.entity.Tag;
import com.example.embun.ui.detail.EntryDetailActivity;
import com.example.embun.ui.timeline.TimelineAdapter;
import com.example.embun.util.MoodPalette;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private SearchViewModel viewModel;
    private TimelineAdapter adapter;

    private MaterialToolbar toolbar;
    private EditText etKeyword;
    private ImageButton btnClear;
    private ChipGroup chipGroupFilters;
    private RecyclerView rvResults;
    private View emptyState;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        toolbar = findViewById(R.id.toolbar);
        etKeyword = findViewById(R.id.et_keyword);
        btnClear = findViewById(R.id.btn_clear);
        chipGroupFilters = findViewById(R.id.chip_group_filters);
        rvResults = findViewById(R.id.rv_results);
        emptyState = findViewById(R.id.empty_state);

        toolbar.setNavigationOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(SearchViewModel.class);

        adapter = new TimelineAdapter(item ->
                startActivity(EntryDetailActivity.intent(this, item.entry.id)));
        rvResults.setLayoutManager(new LinearLayoutManager(this));
        rvResults.setAdapter(adapter);

        setupKeywordInput();
        buildMoodFilterChips();
        observeViewModel();
    }

    private void setupKeywordInput() {
        etKeyword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String text = s.toString();
                viewModel.setKeyword(text);
                btnClear.setVisibility(text.isEmpty() ? View.GONE : View.VISIBLE);
            }
        });
        btnClear.setOnClickListener(v -> {
            etKeyword.setText("");
            etKeyword.requestFocus();
        });
    }

    private void buildMoodFilterChips() {
        for (String mood : MoodPalette.ALL) {
            Chip chip = new Chip(this);
            chip.setText(getString(MoodPalette.labelOf(mood)));
            chip.setCheckable(true);
            chip.setChipBackgroundColor(buildChipBackgroundColor(mood));
            chip.setTextAppearance(R.style.TextAppearance_Embun_Caption);
            // Override text color: when checked (bg becomes saturated mood color),
            // use TEXT_ON_MOOD (warm dark brown) for WCAG AA contrast.
            // When unchecked (bg = accent_muted dark warm), keep text_secondary
            // which already passes contrast comfortably.
            chip.setTextColor(buildChipTextColor());
            chip.setEnsureMinTouchTargetSize(false);
            chip.setOnClickListener(v -> viewModel.toggleMood(mood));
            chip.setTag(MoodKey.of(mood));
            chipGroupFilters.addView(chip);
        }
    }

    private ColorStateList buildChipTextColor() {
        int checked = MoodPalette.TEXT_ON_MOOD;
        int unchecked = ContextCompat.getColor(this, R.color.embun_text_secondary);
        return new ColorStateList(
                new int[][]{
                        new int[]{android.R.attr.state_checked},
                        new int[]{}
                },
                new int[]{checked, unchecked});
    }

    private ColorStateList buildChipBackgroundColor(String mood) {
        int selected = ContextCompat.getColor(this, MoodPalette.colorOf(mood));
        int unselected = ContextCompat.getColor(this, R.color.embun_accent_muted);
        return new ColorStateList(
                new int[][]{
                        new int[]{android.R.attr.state_checked},
                        new int[]{}
                },
                new int[]{selected, unselected});
    }

    private void observeViewModel() {
        viewModel.getResults().observe(this, list -> {
            boolean empty = list == null || list.isEmpty();
            emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
            rvResults.setVisibility(empty ? View.GONE : View.VISIBLE);
            adapter.submitList(list);
        });
        viewModel.getSelectedMood().observe(this, mood -> {
            for (int i = 0; i < chipGroupFilters.getChildCount(); i++) {
                View child = chipGroupFilters.getChildAt(i);
                if (!(child instanceof Chip)) continue;
                Object tag = child.getTag();
                if (!(tag instanceof MoodKey)) continue;
                Chip chip = (Chip) child;
                chip.setChecked(((MoodKey) tag).mood.equals(mood));
            }
        });
        viewModel.getAllTags().observe(this, this::renderTagChips);
        viewModel.getSelectedTags().observe(this, selected -> {
            for (int i = 0; i < chipGroupFilters.getChildCount(); i++) {
                View child = chipGroupFilters.getChildAt(i);
                Object tag = child.getTag();
                if (!(tag instanceof TagKey)) continue;
                Chip chip = (Chip) child;
                chip.setChecked(selected != null && selected.contains(((TagKey) tag).name));
            }
        });
    }

    private void renderTagChips(List<Tag> tags) {
        // Remove previous tag chips (keep mood chips).
        for (int i = chipGroupFilters.getChildCount() - 1; i >= 0; i--) {
            if (chipGroupFilters.getChildAt(i).getTag() instanceof TagKey) {
                chipGroupFilters.removeViewAt(i);
            }
        }
        if (tags == null) return;
        for (Tag t : tags) {
            if (t.usageCount <= 0) continue;
            Chip chip = new Chip(this);
            chip.setText("#" + t.name);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.embun_accent_muted);
            chip.setTextAppearance(R.style.TextAppearance_Embun_Caption);
            chip.setEnsureMinTouchTargetSize(false);
            chip.setTag(new TagKey(t.name));
            chip.setOnClickListener(v -> viewModel.toggleTag(t.name));
            chipGroupFilters.addView(chip);
        }
    }

    private static final class MoodKey {
        final String mood;
        MoodKey(String mood) { this.mood = mood; }
        static MoodKey of(String mood) { return new MoodKey(mood); }
    }

    private static final class TagKey {
        final String name;
        TagKey(String name) { this.name = name; }
    }
}
