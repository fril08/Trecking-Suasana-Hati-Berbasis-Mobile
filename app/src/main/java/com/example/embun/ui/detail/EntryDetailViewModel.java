package com.example.embun.ui.detail;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.embun.EmbunApplication;
import com.example.embun.data.pojo.EntryWithTags;
import com.example.embun.data.repository.EntryRepository;
import com.example.embun.util.ThreadUtils;

public class EntryDetailViewModel extends AndroidViewModel {

    private final EntryRepository repository;
    private final MutableLiveData<Long> entryId = new MutableLiveData<>();
    private final LiveData<EntryWithTags> entry;
    private final MutableLiveData<Boolean> deletedEvent = new MutableLiveData<>(false);

    public EntryDetailViewModel(@NonNull Application application) {
        super(application);
        repository = ((EmbunApplication) application).getRepository();
        entry = Transformations.switchMap(entryId, id -> {
            if (id == null || id <= 0L) return new MutableLiveData<>(null);
            return repository.observeEntryWithTagsById(id);
        });
    }

    public void load(long id) {
        entryId.setValue(id);
    }

    public LiveData<EntryWithTags> getEntry() {
        return entry;
    }

    public LiveData<Boolean> getDeletedEvent() {
        return deletedEvent;
    }

    public void delete() {
        EntryWithTags current = entry.getValue();
        if (current == null || current.entry == null) return;
        repository.deleteEntry(current.entry, () ->
                ThreadUtils.runOnMain(() -> deletedEvent.setValue(true)));
    }
}
