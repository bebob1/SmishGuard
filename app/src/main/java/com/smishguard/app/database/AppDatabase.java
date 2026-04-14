package com.smishguard.app.database;

import android.content.Context;
import androidx.room.*;

@Database(entities = {SmsMessage.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;
    public abstract SmsDao smsDao();

    public static synchronized AppDatabase getInstance(Context ctx) {
        if (instance == null)
            instance = Room.databaseBuilder(ctx.getApplicationContext(),
                    AppDatabase.class, "smishguard_db")
                    .fallbackToDestructiveMigration().build();
        return instance;
    }
}
