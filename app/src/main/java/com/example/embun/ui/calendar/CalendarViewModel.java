package com.example.embun.ui.calendar;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;

import com.example.embun.EmbunApplication;
import com.example.embun.data.entity.Entry;
import com.example.embun.data.repository.EntryRepository;
import com.example.embun.util.DateUtils;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CalendarViewModel extends AndroidViewModel {

    private final EntryRepository repository;

    private final MutableLiveData<YearMonth> selectedMonth = new MutableLiveData<>(YearMonth.now());
    private final MediatorLiveData<Map<LocalDate, String>> moodByDate = new MediatorLiveData<>();

    @androidx.annotation.Nullable
    private LiveData<List<Entry>> currentMonthSource;

    private final Observer<YearMonth> monthObserver = this::rebindMonthSource;

    public CalendarViewModel(@NonNull Application application) {
        super(application);
        repository = ((EmbunApplication) application).getRepository();
        moodByDate.setValue(Collections.emptyMap());
        selectedMonth.observeForever(monthObserver);
    }

    public LiveData<YearMonth> getSelectedMonth() {
        return selectedMonth;
    }

    public LiveData<Map<LocalDate, String>> getMoodByDate() {
        return moodByDate;
    }

    public void prevMonth() {
        YearMonth current = selectedMonth.getValue();
        selectedMonth.setValue((current == null ? YearMonth.now() : current).minusMonths(1));
    }

    public void nextMonth() {
        YearMonth current = selectedMonth.getValue();
        selectedMonth.setValue((current == null ? YearMonth.now() : current).plusMonths(1));
    }

    private void rebindMonthSource(YearMonth ym) {
        if (currentMonthSource != null) {
            moodByDate.removeSource(currentMonthSource);
        }
        String key = ym.format(DateUtils.ISO_YEAR_MONTH);
        currentMonthSource = repository.observeEntriesByMonth(key);
        moodByDate.addSource(currentMonthSource, new Observer<List<Entry>>() {
            @Override
            public void onChanged(List<Entry> entries) {
                Map<LocalDate, String> result = new HashMap<>();
                if (entries != null) {
                    for (Entry e : entries) {
                        result.put(LocalDate.parse(e.entryDate, DateUtils.ISO_DATE), e.mood);
                    }
                }
                moodByDate.setValue(result);
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        selectedMonth.removeObserver(monthObserver);
    }
}
