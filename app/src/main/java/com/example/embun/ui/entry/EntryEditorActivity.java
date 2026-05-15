package com.example.embun.ui.entry;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.embun.R;
import com.example.embun.util.DateUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.time.LocalDate;

public class EntryEditorActivity extends AppCompatActivity {

    public static final String EXTRA_MODE = "extra_mode";
    public static final String EXTRA_DATE = "extra_date";
    public static final String EXTRA_ENTRY_ID = "extra_entry_id";
    public static final String MODE_CREATE = "create";
    public static final String MODE_EDIT = "edit";

    public static final String RESULT_SAVED_ENTRY_ID = "saved_entry_id";

    private EntryEditorViewModel viewModel;

    private MaterialToolbar toolbar;
    private android.widget.TextView tvDateHeader;
    private MoodPickerView moodPicker;
    private EditText etReflection;
    private ChipGroup chipGroupTags;
    private AutoCompleteTextView actvTagInput;
    private MaterialButton btnSave;

    private ArrayAdapter<String> tagAdapter;
    private boolean updatingReflection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_entry_editor);

        toolbar = findViewById(R.id.toolbar);
        tvDateHeader = findViewById(R.id.tv_date_header);
        moodPicker = findViewById(R.id.mood_picker);
        etReflection = findViewById(R.id.et_reflection);
        chipGroupTags = findViewById(R.id.chip_group_tags);
        actvTagInput = findViewById(R.id.actv_tag_input);
        btnSave = findViewById(R.id.btn_save);

        viewModel = new ViewModelProvider(this).get(EntryEditorViewModel.class);

        setupToolbar();
        setupMoodPicker();
        setupReflection();
        setupTagInput();
        setupSaveButton();
        observeViewModel();
        handleIntent();
        setupBackHandler();
    }

    private void setupToolbar() {
        toolbar.setNavigationOnClickListener(v -> handleBack());
    }

    private void setupMoodPicker() {
        moodPicker.setOnMoodSelectedListener(viewModel::setMood);
    }

    private void setupReflection() {
        etReflection.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                if (updatingReflection) return;
                viewModel.setReflection(s.toString());
            }
        });
    }

    private void setupTagInput() {
        tagAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1);
        actvTagInput.setAdapter(tagAdapter);
        actvTagInput.setThreshold(1);
        actvTagInput.setOnItemClickListener((parent, view, position, id) -> {
            String suggestion = tagAdapter.getItem(position);
            viewModel.addTag(suggestion);
            actvTagInput.setText("");
        });
        actvTagInput.setOnEditorActionListener((v, actionId, event) -> {
            boolean isDone = actionId == EditorInfo.IME_ACTION_DONE
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER);
            if (isDone) {
                commitPendingTag();
                return true;
            }
            return false;
        });
    }

    private void commitPendingTag() {
        String pending = actvTagInput.getText().toString();
        if (!pending.trim().isEmpty()) {
            viewModel.addTag(pending);
            actvTagInput.setText("");
        }
    }

    private void setupSaveButton() {
        btnSave.setOnClickListener(v -> {
            commitPendingTag();
            viewModel.save();
        });
    }

    private void observeViewModel() {
        viewModel.getEntryDate().observe(this, this::renderDateHeader);
        viewModel.getSelectedMood().observe(this, mood -> {
            if (mood != null && !mood.equals(moodPicker.getSelectedMood())) {
                moodPicker.setSelectedMood(mood);
            }
            btnSave.setEnabled(viewModel.canSave());
        });
        viewModel.getReflectionText().observe(this, text -> {
            String current = etReflection.getText().toString();
            String safe = text == null ? "" : text;
            if (!current.equals(safe)) {
                updatingReflection = true;
                etReflection.setText(safe);
                etReflection.setSelection(safe.length());
                updatingReflection = false;
            }
        });
        viewModel.getTags().observe(this, this::renderTagChips);
        viewModel.getTagSuggestions().observe(this, suggestions -> {
            tagAdapter.clear();
            if (suggestions != null) tagAdapter.addAll(suggestions);
            tagAdapter.notifyDataSetChanged();
        });
        viewModel.getSaving().observe(this, isSaving -> {
            boolean saving = Boolean.TRUE.equals(isSaving);
            btnSave.setEnabled(!saving && viewModel.canSave());
            btnSave.setText(saving ? R.string.editor_saving : R.string.editor_save);
            btnSave.animate()
                    .alpha(saving ? 0.7f : 1.0f)
                    .setDuration(200)
                    .start();
        });
        viewModel.getSavedEvent().observe(this, savedId -> {
            if (savedId == null) return;
            Intent data = new Intent();
            data.putExtra(RESULT_SAVED_ENTRY_ID, savedId);
            setResult(RESULT_OK, data);
            finish();
        });
        viewModel.getErrorEvent().observe(this, message -> {
            if (message == null) return;
            Toast.makeText(this, "Gagal menyimpan: " + message, Toast.LENGTH_LONG).show();
        });
    }

    private void renderDateHeader(String iso) {
        if (iso == null) return;
        LocalDate date = DateUtils.parse(iso);
        boolean isToday = iso.equals(DateUtils.today());
        if (isToday) {
            tvDateHeader.setText(getString(R.string.editor_hari_ini,
                    DateUtils.formatShortIndonesian(date)));
        } else {
            tvDateHeader.setText(DateUtils.formatLongIndonesian(date));
        }
    }

    private void renderTagChips(java.util.List<String> tags) {
        chipGroupTags.removeAllViews();
        if (tags == null) return;
        for (String name : tags) {
            Chip chip = new Chip(this);
            chip.setText("#" + name);
            chip.setCloseIconVisible(true);
            chip.setOnCloseIconClickListener(v -> viewModel.removeTag(name));
            chip.setChipBackgroundColorResource(R.color.embun_accent_muted);
            chip.setTextAppearance(R.style.TextAppearance_Embun_Caption);
            chipGroupTags.addView(chip);
        }
    }

    private void handleIntent() {
        Intent intent = getIntent();
        String mode = intent.getStringExtra(EXTRA_MODE);
        if (MODE_EDIT.equals(mode)) {
            long entryId = intent.getLongExtra(EXTRA_ENTRY_ID, 0L);
            viewModel.initEdit(entryId);
        } else {
            String date = intent.getStringExtra(EXTRA_DATE);
            viewModel.initCreate(date);
        }
    }

    private void setupBackHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleBack();
            }
        });
    }

    private void handleBack() {
        if (viewModel.isDirty()) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.editor_discard_title)
                    .setMessage(R.string.editor_discard_message)
                    .setPositiveButton(R.string.editor_discard_confirm, (d, w) -> finish())
                    .setNegativeButton(R.string.editor_discard_cancel, null)
                    .show();
        } else {
            finish();
        }
    }

    public static Intent createIntent(android.content.Context ctx, String date) {
        Intent i = new Intent(ctx, EntryEditorActivity.class);
        i.putExtra(EXTRA_MODE, MODE_CREATE);
        if (date != null) i.putExtra(EXTRA_DATE, date);
        return i;
    }

    public static Intent editIntent(android.content.Context ctx, long entryId) {
        Intent i = new Intent(ctx, EntryEditorActivity.class);
        i.putExtra(EXTRA_MODE, MODE_EDIT);
        i.putExtra(EXTRA_ENTRY_ID, entryId);
        return i;
    }

    private static abstract class SimpleTextWatcher implements TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {}
    }
}
