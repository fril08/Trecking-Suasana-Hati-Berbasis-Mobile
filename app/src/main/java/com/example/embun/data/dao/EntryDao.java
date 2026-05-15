package com.example.embun.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.embun.data.entity.Entry;
import com.example.embun.data.pojo.EntryWithTags;
import com.example.embun.data.pojo.MoodCount;

import java.util.List;

@Dao
public interface EntryDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(Entry entry);

    @Update
    int update(Entry entry);

    @Delete
    int delete(Entry entry);

    @Query("DELETE FROM entries")
    int deleteAll();

    @Query("SELECT * FROM entries WHERE id = :id LIMIT 1")
    LiveData<Entry> getById(long id);

    @Query("SELECT * FROM entries WHERE id = :id LIMIT 1")
    Entry getByIdOnce(long id);

    @Query("SELECT * FROM entries WHERE entry_date = :date LIMIT 1")
    LiveData<Entry> getByDate(String date);

    @Query("SELECT * FROM entries WHERE entry_date = :date LIMIT 1")
    Entry getByDateOnce(String date);

    @Transaction
    @Query("SELECT * FROM entries WHERE id = :id LIMIT 1")
    LiveData<EntryWithTags> getWithTagsById(long id);

    @Transaction
    @Query("SELECT * FROM entries WHERE id = :id LIMIT 1")
    EntryWithTags getWithTagsByIdOnce(long id);

    @Transaction
    @Query("SELECT * FROM entries ORDER BY entry_date DESC")
    LiveData<List<EntryWithTags>> getAll();

    @Query("SELECT * FROM entries WHERE entry_date LIKE :yearMonth || '-%' ORDER BY entry_date ASC")
    LiveData<List<Entry>> getByMonth(String yearMonth);

    @Transaction
    @Query("SELECT * FROM entries WHERE reflection LIKE '%' || :keyword || '%' ORDER BY entry_date DESC")
    LiveData<List<EntryWithTags>> searchByKeyword(String keyword);

    @Transaction
    @Query("SELECT * FROM entries WHERE mood = :mood ORDER BY entry_date DESC")
    LiveData<List<EntryWithTags>> filterByMood(String mood);

    @Query("SELECT COUNT(*) FROM entries WHERE entry_date LIKE :yearMonth || '-%'")
    LiveData<Integer> countByMonth(String yearMonth);

    @Query("SELECT mood, COUNT(*) AS count FROM entries " +
            "WHERE entry_date LIKE :yearMonth || '-%' " +
            "GROUP BY mood ORDER BY count DESC")
    LiveData<List<MoodCount>> getMoodDistribution(String yearMonth);
}
