package com.example.ilactakip.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter fun fromStringList(list: List<String>): String = list.joinToString("|")
    @TypeConverter fun toStringList(value: String): List<String> =
        if (value.isBlank()) emptyList() else value.split("|")

    @TypeConverter fun fromIntList(list: List<Int>): String = list.joinToString(",")
    @TypeConverter fun toIntList(value: String): List<Int> =
        if (value.isBlank()) emptyList() else value.split(",").map { it.toInt() }
}
