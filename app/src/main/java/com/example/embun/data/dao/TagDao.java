package com.example.embun.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.embun.data.entity.Tag;

import java.util.List;

@Dao
public interface TagDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(Tag tag);

    @Update
    int update(Tag tag);

    @Query("DELETE FROM tags")
    int deleteAll();

    @Query("SELECT * FROM tags WHERE name = :name LIMIT 1")
    Tag getByName(String name);

    @Query("SELECT * FROM tags ORDER BY name ASC")
    LiveData<List<Tag>> getAll();

    @Query("SELECT * FROM tags ORDER BY usage_count DESC, name ASC")
    LiveData<List<Tag>> getAllSortedByUsage();

    @Query("SELECT * FROM tags ORDER BY usage_count DESC, name ASC")
    List<Tag> getAllSortedByUsageOnce();

    @Query("UPDATE tags SET usage_count = usage_count + 1 WHERE id = :tagId")
    void incrementUsage(long tagId);

    @Query("UPDATE tags SET usage_count = MAX(0, usage_count - 1) WHERE id = :tagId")
    void decrementUsage(long tagId);
}
