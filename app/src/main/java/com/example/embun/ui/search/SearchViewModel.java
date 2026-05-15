package com.example.embun.ui.search;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;

import com.example.embun.EmbunApplication;
import com.example.embun.data.entity.Tag;
import com.example.embun.data.pojo.EntryWithTags;
import com.example.embun.data.repository.EntryRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Search filters by keyword (text in reflection), optional mood, and optional tag names.
 *
 * Strategy: pull all entries once via LiveData, then filter in-memory whenever any of the
 * filter fields change. Embun's data volume is small (≤1 entry/day) so this is plenty fast
 * and avoids combinatorial SQL.
 */
public class SearchViewModel extends AndroidViewModel {

    private final EntryRepository repository;

    private final MutableLiveData<String> keyword = new MutableLiveData<>("");
    private final MutableLiveData<String> selectedMood = new MutableLiveData<>(null);
    private final MutableLiveData<List<String>> selectedTags = new MutableLiveData<>(new ArrayList<>());

    private final LiveData<List<EntryWithTags>> allEntries;
    private final LiveData<List<Tag>> allTags;

    private final MediatorLiveData<List<EntryWithTags>> results = new MediatorLiveData<>();

    public SearchViewModel(@NonNull Application application) {
        super(application);
        repository = ((EmbunApplication) application).getRepository();
        allEntries = repository.observeAllEntries();
        allTags = repository.observeAllTagsByUsage();

        Observer<Object> recompute = ignored -> recomputeResults();
        results.addSource(allEntries, recompute);
        results.addSource(keyword, recompute);
        results.addSource(selectedMood, recompute);
        results.addSource(selectedTags, recompute);
    }

    public LiveData<List<EntryWithTags>> getResults() {
        return results;
    }

    public LiveData<List<Tag>> getAllTags() {
        return allTags;
    }

    public LiveData<String> getKeyword() {
        return keyword;
    }

    public LiveData<String> getSelectedMood() {
        return selectedMood;
    }

    public LiveData<List<String>> getSelectedTags() {
        return selectedTags;
    }

    public void setKeyword(String value) {
        keyword.setValue(value == null ? "" : value);
    }

    public void toggleMood(@Nullable String mood) {
        String current = selectedMood.getValue();
        if (mood != null && mood.equals(current)) {
            selectedMood.setValue(null);
        } else {
            selectedMood.setValue(mood);
        }
    }

    public void toggleTag(String tagName) {
        List<String> current = selectedTags.getValue();
        List<String> next = new ArrayList<>(current == null ? new ArrayList<>() : current);
        if (next.contains(tagName)) {
            next.remove(tagName);
        } else {
            next.add(tagName);
        }
        selectedTags.setValue(next);
    }

    public boolean isMoodSelected(String mood) {
        return mood != null && mood.equals(selectedMood.getValue());
    }

    public boolean isTagSelected(String tagName) {
        List<String> current = selectedTags.getValue();
        return current != null && current.contains(tagName);
    }

    private void recomputeResults() {
        List<EntryWithTags> all = allEntries.getValue();
        if (all == null) {
            results.setValue(new ArrayList<>());
            return;
        }
        String k = keyword.getValue();
        String mood = selectedMood.getValue();
        List<String> tags = selectedTags.getValue();
        String needle = k == null ? "" : k.trim().toLowerCase(Locale.ROOT);

        List<EntryWithTags> out = new ArrayList<>();
        for (EntryWithTags item : all) {
            if (mood != null && !mood.equals(item.entry.mood)) continue;
            if (!needle.isEmpty()) {
                String reflection = item.entry.reflection == null ? "" : item.entry.reflection.toLowerCase(Locale.ROOT);
                if (!reflection.contains(needle)) continue;
            }
            if (tags != null && !tags.isEmpty()) {
                boolean hasAll = true;
                for (String required : tags) {
                    boolean matched = false;
                    if (item.tags != null) {
                        for (Tag t : item.tags) {
                            if (t.name.equals(required)) {
                                matched = true;
                                break;
                            }
                        }
                    }
                    if (!matched) {
                        hasAll = false;
                        break;
                    }
                }
                if (!hasAll) continue;
            }
            out.add(item);
        }
        results.setValue(out);
    }
}
