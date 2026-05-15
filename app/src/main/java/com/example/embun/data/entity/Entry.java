package com.example.embun.data.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "entries",
        indices = {
                @Index(value = "entry_date", unique = true),
                @Index(value = "mood")
        }
)
public class Entry {

    @PrimaryKey(autoGenerate = true)
    public long id;

    /** ISO date string YYYY-MM-DD. Unique per day. */
    @NonNull
    @ColumnInfo(name = "entry_date")
    public String entryDate;

    /** One of the seven mood enum string values. */
    @NonNull
    @ColumnInfo(name = "mood")
    public String mood;

    @Nullable
    @ColumnInfo(name = "reflection")
    public String reflection;

    @ColumnInfo(name = "created_at")
    public long createdAt;

    @ColumnInfo(name = "updated_at")
    public long updatedAt;

    public Entry() {
        this.entryDate = "";
        this.mood = "";
    }
}
