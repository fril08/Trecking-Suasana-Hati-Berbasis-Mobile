package com.example.embun.ui.detail;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.embun.R;
import com.example.embun.data.entity.Tag;
import com.example.embun.data.pojo.EntryWithTags;
import com.example.embun.ui.entry.EntryEditorActivity;
import com.example.embun.util.DateUtils;
import com.example.embun.util.MoodPalette;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.time.LocalDate;

public class EntryDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ENTRY_ID = "extra_entry_id";

    private EntryDetailViewModel viewModel;

    private MaterialToolbar toolbar;
    private TextView tvDate;
    private ImageView ivMoodIcon;
    private TextView tvMoodLabel;
    private TextView tvReflection;
    private ChipGroup chipGroupTags;

    private long entryId;
    private EntryWithTags currentEntry;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_entry_detail);

        toolbar = findViewById(R.id.toolbar);
        tvDate = findViewById(R.id.tv_date);
        ivMoodIcon = findViewById(R.id.iv_mood_icon);
        tvMoodLabel = findViewById(R.id.tv_mood_label);
        tvReflection = findViewById(R.id.tv_reflection);
        chipGroupTags = findViewById(R.id.chip_group_tags);

        entryId = getIntent().getLongExtra(EXTRA_ENTRY_ID, 0L);
        if (entryId <= 0L) {
            finish();
            return;
        }

        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setOnMenuItemClickListener(this::onMenuItemClick);

        viewModel = new ViewModelProvider(this).get(EntryDetailViewModel.class);
        viewModel.load(entryId);

        viewModel.getEntry().observe(this, this::renderEntry);
        viewModel.getDeletedEvent().observe(this, deleted -> {
            if (Boolean.TRUE.equals(deleted)) {
                finish();
            }
        });
    }

    private boolean onMenuItemClick(android.view.MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_edit) {
            if (currentEntry != null) {
                startActivity(EntryEditorActivity.editIntent(this, currentEntry.entry.id));
            }
            return true;
        } else if (id == R.id.action_delete) {
            confirmDelete();
            return true;
        }
        return false;
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.detail_delete_title)
                .setMessage(R.string.detail_delete_message)
                .setPositiveButton(R.string.detail_delete_confirm, (d, w) -> viewModel.delete())
                .setNegativeButton(R.string.detail_delete_cancel, null)
                .show();
    }

    private void renderEntry(EntryWithTags entry) {
        if (entry == null || entry.entry == null) return;
        currentEntry = entry;

        LocalDate date = DateUtils.parse(entry.entry.entryDate);
        tvDate.setText(DateUtils.formatLongIndonesian(date));

        int moodColor = ContextCompat.getColor(this, MoodPalette.colorOf(entry.entry.mood));
        int iconRes = MoodPalette.iconOf(entry.entry.mood);
        if (iconRes != 0) {
            ivMoodIcon.setImageResource(iconRes);
            ImageViewCompat.setImageTintList(ivMoodIcon, ColorStateList.valueOf(moodColor));
        }
        tvMoodLabel.setText(getString(MoodPalette.labelOf(entry.entry.mood)));
        tvMoodLabel.setTextColor(moodColor);

        String reflection = entry.entry.reflection;
        if (reflection == null || reflection.trim().isEmpty()) {
            tvReflection.setText(R.string.detail_no_reflection);
            tvReflection.setTextColor(ContextCompat.getColor(this, R.color.embun_text_tertiary));
        } else {
            tvReflection.setText(reflection);
            tvReflection.setTextColor(ContextCompat.getColor(this, R.color.embun_text_primary));
        }

        chipGroupTags.removeAllViews();
        if (entry.tags != null && !entry.tags.isEmpty()) {
            chipGroupTags.setVisibility(View.VISIBLE);
            for (Tag t : entry.tags) {
                Chip chip = new Chip(this);
                chip.setText("#" + t.name);
                chip.setClickable(false);
                chip.setCheckable(false);
                chip.setChipBackgroundColorResource(R.color.embun_accent_muted);
                chip.setTextAppearance(R.style.TextAppearance_Embun_Caption);
                chipGroupTags.addView(chip);
            }
        } else {
            chipGroupTags.setVisibility(View.GONE);
        }
    }

    public static Intent intent(Context ctx, long entryId) {
        Intent i = new Intent(ctx, EntryDetailActivity.class);
        i.putExtra(EXTRA_ENTRY_ID, entryId);
        return i;
    }
}
