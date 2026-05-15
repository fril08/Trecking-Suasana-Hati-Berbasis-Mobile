package com.example.embun.ui.entry;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.embun.EmbunApplication;
import com.example.embun.data.entity.Entry;
import com.example.embun.data.entity.Tag;
import com.example.embun.data.pojo.EntryWithTags;
import com.example.embun.data.repository.EntryRepository;
import com.example.embun.util.DateUtils;
import com.example.embun.util.ThreadUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class EntryEditorViewModel extends AndroidViewModel {

    public enum Mode { CREATE, EDIT }

    private final EntryRepository repository;

    private final MutableLiveData<String> entryDate = new MutableLiveData<>(DateUtils.today());
    private final MutableLiveData<String> selectedMood = new MutableLiveData<>(null);
    private final MutableLiveData<String> reflectionText = new MutableLiveData<>("");
    private final MutableLiveData<List<String>> tags = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<String>> tagSuggestions = new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<Mode> mode = new MutableLiveData<>(Mode.CREATE);
    private final MutableLiveData<Long> editingEntryId = new MutableLiveData<>(0L);

    private final MutableLiveData<Boolean> saving = new MutableLiveData<>(false);
    private final MutableLiveData<Long> savedEvent = new MutableLiveData<>(null);
    private final MutableLiveData<String> errorEvent = new MutableLiveData<>(null);

    private boolean hydrated = false;
    private boolean dirty = false;

    public EntryEditorViewModel(@NonNull Application application) {
        super(application);
        this.repository = ((EmbunApplication) application).getRepository();
        loadTagSuggestions();
    }

    public LiveData<String> getEntryDate() { return entryDate; }
    public LiveData<String> getSelectedMood() { return selectedMood; }
    public LiveData<String> getReflectionText() { return reflectionText; }
    public LiveData<List<String>> getTags() { return tags; }
    public LiveData<List<String>> getTagSuggestions() { return tagSuggestions; }
    public LiveData<Mode> getMode() { return mode; }
    public LiveData<Boolean> getSaving() { return saving; }
    public LiveData<Long> getSavedEvent() { return savedEvent; }
    public LiveData<String> getErrorEvent() { return errorEvent; }
    public LiveData<Long> getEditingEntryId() { return editingEntryId; }

    /**
     * Called once when the activity opens with a date (CREATE mode).
     *
     * Per EC-01: if an entry already exists for the target date, transparently
     * switch to EDIT mode and pre-fill the form from the existing row. This
     * stops the user from ever attempting to create a duplicate at the UI
     * level (in addition to the Repository-side guard).
     */
    public void initCreate(@Nullable String date) {
        if (hydrated) return;
        String target = date != null ? date : DateUtils.today();
        entryDate.setValue(target);
        hydrated = true;

        repository.getEntryByDateAsync(target, existing -> ThreadUtils.runOnMain(() -> {
            if (existing != null) {
                mode.setValue(Mode.EDIT);
                editingEntryId.setValue(existing.id);
                selectedMood.setValue(existing.mood);
                reflectionText.setValue(existing.reflection == null ? "" : existing.reflection);
                // Load tags for this entry.
                repository.getEntryWithTagsAsync(existing.id, withTags ->
                        ThreadUtils.runOnMain(() -> {
                            if (withTags == null) return;
                            List<String> tagNames = new ArrayList<>();
                            if (withTags.tags != null) {
                                for (Tag t : withTags.tags) tagNames.add(t.name);
                            }
                            tags.setValue(tagNames);
                            dirty = false;
                        }));
            } else {
                mode.setValue(Mode.CREATE);
            }
        }));
    }

    /** Called once when the activity opens to edit an existing entry. */
    public void initEdit(long entryId) {
        if (hydrated) return;
        mode.setValue(Mode.EDIT);
        editingEntryId.setValue(entryId);
        repository.getEntryWithTagsAsync(entryId, result -> {
            ThreadUtils.runOnMain(() -> {
                if (result == null) return;
                entryDate.setValue(result.entry.entryDate);
                selectedMood.setValue(result.entry.mood);
                reflectionText.setValue(result.entry.reflection == null ? "" : result.entry.reflection);
                List<String> tagNames = new ArrayList<>();
                if (result.tags != null) {
                    for (Tag t : result.tags) tagNames.add(t.name);
                }
                tags.setValue(tagNames);
                dirty = false;
            });
        });
        hydrated = true;
    }

    public void setMood(String mood) {
        selectedMood.setValue(mood);
        dirty = true;
    }

    public void setReflection(String text) {
        reflectionText.setValue(text);
        dirty = true;
    }

    public void addTag(String tagName) {
        if (tagName == null) return;
        String cleaned = tagName.trim().toLowerCase();
        if (cleaned.startsWith("#")) cleaned = cleaned.substring(1);
        cleaned = cleaned.replaceAll("\\s+", "_").replaceAll("[^a-z0-9_]", "");
        if (cleaned.isEmpty()) return;
        List<String> current = tags.getValue();
        Set<String> set = new LinkedHashSet<>(current == null ? Collections.emptyList() : current);
        if (set.contains(cleaned)) return;
        set.add(cleaned);
        tags.setValue(new ArrayList<>(set));
        dirty = true;
    }

    public void removeTag(String tagName) {
        List<String> current = tags.getValue();
        if (current == null) return;
        List<String> next = new ArrayList<>(current);
        if (next.remove(tagName)) {
            tags.setValue(next);
            dirty = true;
        }
    }

    public boolean isDirty() {
        return dirty;
    }

    public boolean canSave() {
        return selectedMood.getValue() != null;
    }

    public void save() {
        if (!canSave()) return;
        if (Boolean.TRUE.equals(saving.getValue())) return;

        Entry entry = new Entry();
        Long editingId = editingEntryId.getValue();
        if (mode.getValue() == Mode.EDIT && editingId != null && editingId > 0L) {
            entry.id = editingId;
        }
        entry.entryDate = entryDate.getValue();
        entry.mood = selectedMood.getValue();
        String r = reflectionText.getValue();
        entry.reflection = (r == null || r.trim().isEmpty()) ? null : r.trim();

        List<String> tagList = tags.getValue();
        saving.setValue(true);
        repository.saveEntry(entry, tagList, new EntryRepository.SaveCallback() {
            @Override
            public void onSaved(long savedId) {
                ThreadUtils.runOnMain(() -> {
                    saving.setValue(false);
                    savedEvent.setValue(savedId);
                    dirty = false;
                });
            }

            @Override
            public void onError(Throwable t) {
                ThreadUtils.runOnMain(() -> {
                    saving.setValue(false);
                    errorEvent.setValue(t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName());
                });
            }
        });
    }

    private void loadTagSuggestions() {
        repository.getExecutor().execute(() -> {
            List<String> names = new ArrayList<>();
            List<Tag> raw = repository.getTagsByUsageOnce();
            if (raw != null) {
                for (Tag t : raw) names.add(t.name);
            }
            ThreadUtils.runOnMain(() -> tagSuggestions.setValue(names));
        });
    }
}
