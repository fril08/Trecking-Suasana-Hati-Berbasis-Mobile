package com.example.embun.data.pojo;

import androidx.room.ColumnInfo;

public class MoodCount {

    @ColumnInfo(name = "mood")
    public String mood;

    @ColumnInfo(name = "count")
    public int count;
}
