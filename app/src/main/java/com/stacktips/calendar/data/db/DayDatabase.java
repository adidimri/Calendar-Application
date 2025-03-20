package com.stacktips.calendar.data.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.stacktips.calendar.data.dao.DayDao;
import com.stacktips.calendar.data.model.Day;

@Database(entities = {Day.class}, version = 1, exportSchema = false)
public abstract class DayDatabase extends RoomDatabase {
    private static volatile DayDatabase INSTANCE;

    public abstract DayDao dayDao();

    public static DayDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (DayDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    DayDatabase.class, "day_database")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
