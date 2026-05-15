package com.example.embun.data.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "tags",
        indices = {@Index(value = "name", unique = true)}
)
public class Tag {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "usage_count")
    public int usageCount;

    public Tag() {
        this.name = "";
    }

    @Ignore
    public Tag(@NonNull String name) {
        this.name = name;
        this.usageCount = 0;
    }
}
