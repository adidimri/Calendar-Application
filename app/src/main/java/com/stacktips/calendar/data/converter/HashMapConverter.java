package com.stacktips.calendar.data.converter;

import androidx.room.TypeConverter;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.HashMap;

public class HashMapConverter {
    private static final Gson gson = new Gson();

    @TypeConverter
    public static String fromHashMap(HashMap<String, Integer> map) {
        return gson.toJson(map);
    }

    @TypeConverter
    public static HashMap<String, Integer> toHashMap(String json) {
        Type type = new TypeToken<HashMap<String, Integer>>() {}.getType();
        return gson.fromJson(json, type);
    }
}
