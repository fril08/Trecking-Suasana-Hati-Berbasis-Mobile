package com.example.embun.data.pojo;

import androidx.room.Embedded;
import androidx.room.Junction;
import androidx.room.Relation;

import com.example.embun.data.entity.Entry;
import com.example.embun.data.entity.EntryTagCrossRef;
import com.example.embun.data.entity.Tag;

import java.util.List;

public class EntryWithTags {

    @Embedded
    public Entry entry;

    @Relation(
            parentColumn = "id",
            entityColumn = "id",
            associateBy = @Junction(
                    value = EntryTagCrossRef.class,
                    parentColumn = "entry_id",
                    entityColumn = "tag_id"
            )
    )
    public List<Tag> tags;
}
