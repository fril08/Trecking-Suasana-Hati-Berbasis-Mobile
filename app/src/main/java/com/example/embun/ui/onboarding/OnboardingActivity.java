package com.example.embun.ui.onboarding;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.example.embun.MainActivity;
import com.example.embun.R;
import com.example.embun.util.PrefsHelper;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 pager;
    private MaterialButton btnNext;
    private MaterialButton btnSkip;
    private LinearLayout indicatorContainer;

    private final List<int[]> pages = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        pages.add(new int[]{R.string.onboarding_1_title, R.string.onboarding_1_subtitle});
        pages.add(new int[]{R.string.onboarding_2_title, R.string.onboarding_2_subtitle});
        pages.add(new int[]{R.string.onboarding_3_title, R.string.onboarding_3_subtitle});

        pager = findViewById(R.id.pager);
        btnNext = findViewById(R.id.btn_next);
        btnSkip = findViewById(R.id.btn_skip);
        indicatorContainer = findViewById(R.id.indicator_container);

        pager.setAdapter(new PageAdapter(this));
        buildIndicators();
        updatePageState(0);

        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updatePageState(position);
            }
        });

        btnNext.setOnClickListener(v -> {
            int current = pager.getCurrentItem();
            if (current < pages.size() - 1) {
                pager.setCurrentItem(current + 1, true);
            } else {
                completeOnboarding(true);
            }
        });

        btnSkip.setOnClickListener(v -> completeOnboarding(false));
    }

    private void completeOnboarding(boolean startEditor) {
        PrefsHelper.setOnboardingCompleted(this, true);
        Intent main = new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        if (startEditor) {
            main.putExtra(MainActivity.EXTRA_OPEN_EDITOR_ON_LAUNCH, true);
        }
        startActivity(main);
        finish();
    }

    private void buildIndicators() {
        indicatorContainer.removeAllViews();
        int dotSize = dpToPx(10);
        int margin = dpToPx(4);
        for (int i = 0; i < pages.size(); i++) {
            View dot = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dotSize, dotSize);
            lp.setMargins(margin, 0, margin, 0);
            dot.setLayoutParams(lp);
            dot.setBackgroundResource(R.drawable.bg_onboarding_dot);
            indicatorContainer.addView(dot);
        }
    }

    private void updatePageState(int position) {
        for (int i = 0; i < indicatorContainer.getChildCount(); i++) {
            indicatorContainer.getChildAt(i).setSelected(i == position);
        }
        boolean isLast = position == pages.size() - 1;
        btnNext.setText(isLast ? R.string.onboarding_start : R.string.onboarding_next);
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    private class PageAdapter extends FragmentStateAdapter {
        PageAdapter(@NonNull androidx.fragment.app.FragmentActivity host) {
            super(host);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            int[] p = pages.get(position);
            return OnboardingPageFragment.newInstance(p[0], p[1]);
        }

        @Override
        public int getItemCount() {
            return pages.size();
        }
    }
}
