package com.example.embun;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.embun.data.EmbunDatabase;
import com.example.embun.data.repository.EntryRepository;
import com.example.embun.util.PrefsHelper;

public class EmbunApplication extends Application {

    private EntryRepository repository;

    @Override
    public void onCreate() {
        super.onCreate();
        EmbunDatabase db = EmbunDatabase.getInstance(this);
        repository = new EntryRepository(
                db.entryDao(),
                db.tagDao(),
                db.entryTagDao(),
                db
        );
        AppCompatDelegate.setDefaultNightMode(PrefsHelper.getThemeMode(this));
    }

    public EntryRepository getRepository() {
        return repository;
    }
}
