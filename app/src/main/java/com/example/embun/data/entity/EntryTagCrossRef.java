package com.example.embun.data.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;

@Entity(
        tableName = "entry_tag_cross_ref",
        primaryKeys = {"entry_id", "tag_id"},
        foreignKeys = {
                @ForeignKey(
                        entity = Entry.class,
                        parentColumns = "id",
                        childColumns = "entry_id",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Tag.class,
                        parentColumns = "id",
                        childColumns = "tag_id",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index("entry_id"),
                @Index("tag_id")
        }
)
public class EntryTagCrossRef {

    @ColumnInfo(name = "entry_id")
    public long entryId;

    @ColumnInfo(name = "tag_id")
    public long tagId;

    public EntryTagCrossRef() {}

    @Ignore
    public EntryTagCrossRef(long entryId, long tagId) {
        this.entryId = entryId;
        this.tagId = tagId;
    }
}
