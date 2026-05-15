package com.example.embun.ui.stats;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;

import com.example.embun.EmbunApplication;
import com.example.embun.data.pojo.MoodCount;
import com.example.embun.data.repository.EntryRepository;
import com.example.embun.util.DateUtils;

import java.time.YearMonth;
import java.util.Collections;
import java.util.List;

public class StatsViewModel extends AndroidViewModel {

    private final EntryRepository repository;

    private final MutableLiveData<YearMonth> selectedMonth = new MutableLiveData<>(YearMonth.now());
    private final MediatorLiveData<List<MoodCount>> distribution = new MediatorLiveData<>();
    private final MediatorLiveData<Integer> totalCount = new MediatorLiveData<>();

    @androidx.annotation.Nullable
    private LiveData<List<MoodCount>> currentDistSource;
    @androidx.annotation.Nullable
    private LiveData<Integer> currentCountSource;

    private final Observer<YearMonth> monthObserver = this::rebind;

    public StatsViewModel(@NonNull Application application) {
        super(application);
        repository = ((EmbunApplication) application).getRepository();
        distribution.setValue(Collections.emptyList());
        totalCount.setValue(0);
        selectedMonth.observeForever(monthObserver);
    }

    public LiveData<YearMonth> getSelectedMonth() {
        return selectedMonth;
    }

    public LiveData<List<MoodCount>> getDistribution() {
        return distribution;
    }

    public LiveData<Integer> getTotalCount() {
        return totalCount;
    }

    public void prevMonth() {
        YearMonth current = selectedMonth.getValue();
        selectedMonth.setValue((current == null ? YearMonth.now() : current).minusMonths(1));
    }

    public void nextMonth() {
        YearMonth current = selectedMonth.getValue();
        selectedMonth.setValue((current == null ? YearMonth.now() : current).plusMonths(1));
    }

    private void rebind(YearMonth ym) {
        String key = ym.format(DateUtils.ISO_YEAR_MONTH);

        if (currentDistSource != null) distribution.removeSource(currentDistSource);
        currentDistSource = repository.moodDistributionByMonth(key);
        distribution.addSource(currentDistSource, distribution::setValue);

        if (currentCountSource != null) totalCount.removeSource(currentCountSource);
        currentCountSource = repository.countByMonth(key);
        totalCount.addSource(currentCountSource, totalCount::setValue);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        selectedMonth.removeObserver(monthObserver);
    }
}
