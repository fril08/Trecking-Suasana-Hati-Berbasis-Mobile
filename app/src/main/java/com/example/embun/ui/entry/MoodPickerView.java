package com.example.embun.ui.entry;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.example.embun.R;
import com.example.embun.util.MoodPalette;

/**
 * 4x2 grid of mood chips. Seventh slot is empty so the visual reads as a
 * deliberate clearing rather than a full grid. Selection state is exclusive.
 */
public class MoodPickerView extends GridLayout {

    public interface OnMoodSelectedListener {
        void onMoodSelected(String mood);
    }

    private OnMoodSelectedListener listener;
    private String selectedMood;

    public MoodPickerView(Context context) {
        this(context, null);
    }

    public MoodPickerView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public MoodPickerView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setColumnCount(4);
        setRowCount(2);
        setUseDefaultMargins(false);
        buildChildren();

        if (attrs != null) {
            TypedArray ta = context.obtainStyledAttributes(attrs, R.styleable.MoodPickerView, 0, 0);
            String initial = ta.getString(R.styleable.MoodPickerView_initialMood);
            ta.recycle();
            if (initial != null) {
                setSelectedMood(initial);
            }
        }
    }

    private void buildChildren() {
        for (String mood : MoodPalette.ALL) {
            View chip = createChip(mood);
            addView(chip);
        }
    }

    private View createChip(String mood) {
        Context ctx = getContext();
        LinearLayout container = new LinearLayout(ctx);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.CENTER);
        container.setClickable(true);
        container.setFocusable(true);
        container.setBackgroundResource(R.drawable.bg_mood_chip);
        int padV = dp(8);
        container.setPadding(0, padV, 0, padV);

        ImageView icon = new ImageView(ctx);
        int iconSize = (int) getResources().getDimension(R.dimen.mood_icon_size);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(iconSize, iconSize);
        icon.setLayoutParams(iconParams);
        icon.setImageResource(MoodPalette.iconOf(mood));
        ImageViewCompat.setImageTintList(icon,
                ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.embun_text_secondary)));

        TextView label = new TextView(ctx);
        label.setText(MoodPalette.labelOf(mood));
        label.setTextAppearance(R.style.TextAppearance_Embun_Caption);
        label.setTextColor(ContextCompat.getColor(ctx, R.color.embun_text_secondary));
        LinearLayout.LayoutParams labelParams =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
        labelParams.topMargin = dp(4);
        label.setLayoutParams(labelParams);

        container.addView(icon);
        container.addView(label);

        container.setTag(mood);
        container.setOnClickListener(v -> setSelectedMood(mood));

        GridLayout.LayoutParams gridParams = new GridLayout.LayoutParams();
        gridParams.width = 0;
        gridParams.height = (int) getResources().getDimension(R.dimen.mood_chip_size);
        gridParams.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f);
        gridParams.setMargins(dp(4), dp(4), dp(4), dp(4));
        container.setLayoutParams(gridParams);

        return container;
    }

    public void setOnMoodSelectedListener(OnMoodSelectedListener listener) {
        this.listener = listener;
    }

    @Nullable
    public String getSelectedMood() {
        return selectedMood;
    }

    public void setSelectedMood(@Nullable String mood) {
        if (mood != null && !MoodPalette.isValid(mood)) return;
        String previous = selectedMood;
        selectedMood = mood;

        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            String childMood = (String) child.getTag();
            if (childMood == null) continue;
            boolean selected = childMood.equals(mood);
            applyChipState(child, childMood, selected, !childMood.equals(previous));
        }

        if (listener != null && mood != null && !mood.equals(previous)) {
            listener.onMoodSelected(mood);
        }
    }

    private void applyChipState(View chip, String mood, boolean selected, boolean animate) {
        chip.setSelected(selected);

        ImageView icon = (ImageView) ((LinearLayout) chip).getChildAt(0);
        TextView label = (TextView) ((LinearLayout) chip).getChildAt(1);

        int tintRes = selected ? MoodPalette.colorOf(mood) : R.color.embun_text_secondary;
        int tint = ContextCompat.getColor(getContext(), tintRes);
        ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(tint));
        label.setTextColor(tint);

        float targetScale = selected ? 1.05f : 1.0f;
        if (animate) {
            ValueAnimator anim = ValueAnimator.ofFloat(chip.getScaleX(), targetScale);
            anim.setDuration(300);
            anim.addUpdateListener(a -> {
                float v = (float) a.getAnimatedValue();
                chip.setScaleX(v);
                chip.setScaleY(v);
            });
            anim.start();
        } else {
            chip.setScaleX(targetScale);
            chip.setScaleY(targetScale);
        }
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }
}
