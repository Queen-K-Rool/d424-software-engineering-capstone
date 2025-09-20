package com.example.vacationapp.database;
import androidx.room.*;
import android.content.*;
import android.graphics.Region;

import java.util.concurrent.*;
import com.example.vacationapp.dao.*;
import com.example.vacationapp.entities.*;

@Database(entities = {Vacation.class, Excursion.class, Lodging.class, Transport.class, UserProfile.class}, version = 16, exportSchema = false)
public abstract class VacationDatabase extends RoomDatabase {

    public abstract VacationDao vacationDao();
    public abstract ExcursionDao excursionDao();
    public abstract LodgingDao lodgingDao();
    public abstract TransportDao transportDao();
    public abstract ProfileDao profileDao();
    private static final int NUMBER_OF_THREADS = 4;
    static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    private static volatile VacationDatabase INSTANCE;

    public static VacationDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (VacationDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    VacationDatabase.class, "vacation_database")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}

