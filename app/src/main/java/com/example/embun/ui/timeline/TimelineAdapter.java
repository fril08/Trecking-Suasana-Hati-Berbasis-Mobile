package com.example.embun.ui.timeline;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.embun.R;
import com.example.embun.data.entity.Tag;
import com.example.embun.data.pojo.EntryWithTags;
import com.example.embun.util.DateUtils;
import com.example.embun.util.MoodPalette;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.time.LocalDate;

public class TimelineAdapter extends ListAdapter<EntryWithTags, TimelineAdapter.TimelineViewHolder> {

    public interface OnEntryClickListener {
        void onEntryClick(EntryWithTags entry);
    }

    private final OnEntryClickListener listener;

    public TimelineAdapter(OnEntryClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public TimelineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_timeline, parent, false);
        return new TimelineViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull TimelineViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class TimelineViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final View moodDot;
        final TextView dateText;
        final TextView moodLabel;
        final TextView preview;
        final ChipGroup chips;

        TimelineViewHolder(@NonNull View itemView) {
            super(itemView);
            card = (MaterialCardView) itemView;
            moodDot = itemView.findViewById(R.id.v_mood_dot);
            dateText = itemView.findViewById(R.id.tv_date);
            moodLabel = itemView.findViewById(R.id.tv_mood_label);
            preview = itemView.findViewById(R.id.tv_preview);
            chips = itemView.findViewById(R.id.chip_group_tags);
        }

        void bind(EntryWithTags item, OnEntryClickListener listener) {
            int moodColor = ContextCompat.getColor(itemView.getContext(),
                    MoodPalette.colorOf(item.entry.mood));

            // Tint mood dot
            moodDot.setBackgroundTintList(ColorStateList.valueOf(moodColor));

            // Card background: surface tinted by ~12% mood color over secondary bg.
            int surface = ContextCompat.getColor(itemView.getContext(), R.color.embun_bg_secondary);
            int tinted = ColorUtils.blendARGB(surface, moodColor, 0.12f);
            card.setCardBackgroundColor(tinted);

            // Date
            LocalDate date = DateUtils.parse(item.entry.entryDate);
            dateText.setText(DateUtils.formatLongIndonesian(date));

            // Mood label
            moodLabel.setText(itemView.getResources().getString(MoodPalette.labelOf(item.entry.mood)));
            moodLabel.setTextColor(moodColor);

            // Reflection preview (italic if empty placeholder)
            String reflection = item.entry.reflection;
            if (reflection == null || reflection.trim().isEmpty()) {
                preview.setText(R.string.detail_no_reflection);
            } else {
                preview.setText(reflection);
            }

            // Tags
            chips.removeAllViews();
            if (item.tags != null && !item.tags.isEmpty()) {
                chips.setVisibility(View.VISIBLE);
                for (Tag t : item.tags) {
                    Chip chip = new Chip(itemView.getContext());
                    chip.setText("#" + t.name);
                    chip.setClickable(false);
                    chip.setCheckable(false);
                    chip.setChipBackgroundColorResource(R.color.embun_accent_muted);
                    chip.setTextAppearance(R.style.TextAppearance_Embun_Caption);
                    chip.setEnsureMinTouchTargetSize(false);
                    chips.addView(chip);
                }
            } else {
                chips.setVisibility(View.GONE);
            }

            // Click
            card.setOnClickListener(v -> {
                if (listener != null) listener.onEntryClick(item);
            });
        }
    }

    static final DiffUtil.ItemCallback<EntryWithTags> DIFF = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull EntryWithTags a, @NonNull EntryWithTags b) {
            return a.entry.id == b.entry.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull EntryWithTags a, @NonNull EntryWithTags b) {
            return a.entry.updatedAt == b.entry.updatedAt
                    && sameTags(a, b);
        }

        private boolean sameTags(EntryWithTags a, EntryWithTags b) {
            int aSize = a.tags == null ? 0 : a.tags.size();
            int bSize = b.tags == null ? 0 : b.tags.size();
            if (aSize != bSize) return false;
            for (int i = 0; i < aSize; i++) {
                if (a.tags.get(i).id != b.tags.get(i).id) return false;
            }
            return true;
        }
    };
}
