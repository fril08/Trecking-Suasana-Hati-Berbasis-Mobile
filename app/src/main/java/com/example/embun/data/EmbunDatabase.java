package com.example.embun.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.embun.data.dao.EntryDao;
import com.example.embun.data.dao.EntryTagDao;
import com.example.embun.data.dao.TagDao;
import com.example.embun.data.entity.Entry;
import com.example.embun.data.entity.EntryTagCrossRef;
import com.example.embun.data.entity.Tag;

@Database(
        entities = {Entry.class, Tag.class, EntryTagCrossRef.class},
        version = 1,
        exportSchema = true
)
public abstract class EmbunDatabase extends RoomDatabase {

    public abstract EntryDao entryDao();

    public abstract TagDao tagDao();

    public abstract EntryTagDao entryTagDao();

    private static volatile EmbunDatabase INSTANCE;

    public static EmbunDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (EmbunDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    EmbunDatabase.class,
                                    "embun.db"
                            )
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
