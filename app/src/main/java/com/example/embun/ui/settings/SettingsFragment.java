package com.example.embun.ui.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.example.embun.BuildConfig;
import com.example.embun.EmbunApplication;
import com.example.embun.R;
import com.example.embun.util.PrefsHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class SettingsFragment extends Fragment {

    private TextView tvThemeValue;
    private TextView tvVersion;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvThemeValue = view.findViewById(R.id.tv_theme_value);
        tvVersion = view.findViewById(R.id.tv_version);

        view.findViewById(R.id.row_theme).setOnClickListener(v -> showThemePicker());
        view.findViewById(R.id.row_delete_all).setOnClickListener(v -> confirmDeleteAll());

        renderThemeValue();
        tvVersion.setText(BuildConfig.VERSION_NAME);
    }

    private void renderThemeValue() {
        int mode = PrefsHelper.getThemeMode(requireContext());
        int label;
        switch (mode) {
            case AppCompatDelegate.MODE_NIGHT_NO:
                label = R.string.settings_theme_light;
                break;
            case AppCompatDelegate.MODE_NIGHT_YES:
                label = R.string.settings_theme_dark;
                break;
            default:
                label = R.string.settings_theme_system;
        }
        tvThemeValue.setText(label);
    }

    private void showThemePicker() {
        int currentMode = PrefsHelper.getThemeMode(requireContext());
        int[] values = {
                AppCompatDelegate.MODE_NIGHT_NO,
                AppCompatDelegate.MODE_NIGHT_YES,
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        };
        CharSequence[] labels = {
                getString(R.string.settings_theme_light),
                getString(R.string.settings_theme_dark),
                getString(R.string.settings_theme_system)
        };
        int selectedIndex = 2;
        for (int i = 0; i < values.length; i++) {
            if (values[i] == currentMode) {
                selectedIndex = i;
                break;
            }
        }

        final int[] picked = {selectedIndex};
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.settings_theme)
                .setSingleChoiceItems(labels, selectedIndex, (d, which) -> picked[0] = which)
                .setPositiveButton(android.R.string.ok, (d, which) -> {
                    PrefsHelper.setThemeMode(requireContext(), values[picked[0]]);
                    renderThemeValue();
                })
                .setNegativeButton(R.string.settings_cancel, null)
                .show();
    }

    private void confirmDeleteAll() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.settings_delete_all_confirm_1_title)
                .setMessage(R.string.settings_delete_all_confirm_1_message)
                .setPositiveButton(R.string.settings_delete_all_confirm_1_yes,
                        (d, w) -> confirmDeleteAllSecond())
                .setNegativeButton(R.string.settings_cancel, null)
                .show();
    }

    private void confirmDeleteAllSecond() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.settings_delete_all_confirm_2_title)
                .setMessage(R.string.settings_delete_all_confirm_2_message)
                .setPositiveButton(R.string.settings_delete_all_confirm_2_yes,
                        (d, w) -> performDelete())
                .setNegativeButton(R.string.settings_cancel, null)
                .show();
    }

    private void performDelete() {
        EmbunApplication app = (EmbunApplication) requireActivity().getApplication();
        app.getRepository().deleteAllData(() -> requireActivity().runOnUiThread(() -> {
            Toast.makeText(requireContext(), R.string.settings_delete_all, Toast.LENGTH_SHORT).show();
        }));
    }
}
