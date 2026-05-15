package com.example.embun.ui.timeline;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.embun.EmbunApplication;
import com.example.embun.data.pojo.EntryWithTags;
import com.example.embun.data.repository.EntryRepository;

import java.util.List;

public class TimelineViewModel extends AndroidViewModel {

    private final EntryRepository repository;
    private final LiveData<List<EntryWithTags>> entries;

    public TimelineViewModel(@NonNull Application application) {
        super(application);
        repository = ((EmbunApplication) application).getRepository();
        entries = repository.observeAllEntries();
    }

    public LiveData<List<EntryWithTags>> getEntries() {
        return entries;
    }
}
