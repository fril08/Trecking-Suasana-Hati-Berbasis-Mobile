package com.example.embun.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import com.example.embun.data.entity.EntryTagCrossRef;
import com.example.embun.data.pojo.EntryWithTags;

import java.util.List;

@Dao
public interface EntryTagDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(EntryTagCrossRef ref);

    @Delete
    int delete(EntryTagCrossRef ref);

    @Query("DELETE FROM entry_tag_cross_ref WHERE entry_id = :entryId")
    int deleteByEntry(long entryId);

    @Query("SELECT tag_id FROM entry_tag_cross_ref WHERE entry_id = :entryId")
    List<Long> getTagIdsForEntry(long entryId);

    @Transaction
    @Query("SELECT e.* FROM entries e " +
            "INNER JOIN entry_tag_cross_ref x ON e.id = x.entry_id " +
            "WHERE x.tag_id = :tagId " +
            "ORDER BY e.entry_date DESC")
    LiveData<List<EntryWithTags>> filterEntriesByTag(long tagId);
}
