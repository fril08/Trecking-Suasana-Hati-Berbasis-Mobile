package com.example.embun.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.example.embun.R;

public class OnboardingPageFragment extends Fragment {

    private static final String ARG_TITLE = "arg_title";
    private static final String ARG_SUBTITLE = "arg_subtitle";

    public static OnboardingPageFragment newInstance(@StringRes int title, @StringRes int subtitle) {
        OnboardingPageFragment f = new OnboardingPageFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_TITLE, title);
        args.putInt(ARG_SUBTITLE, subtitle);
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_onboarding_page, container, false);
        Bundle args = requireArguments();
        ((TextView) v.findViewById(R.id.tv_title)).setText(args.getInt(ARG_TITLE));
        ((TextView) v.findViewById(R.id.tv_subtitle)).setText(args.getInt(ARG_SUBTITLE));
        return v;
    }
}
