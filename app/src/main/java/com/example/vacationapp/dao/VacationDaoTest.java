package com.example.vacationapp.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.vacationapp.database.VacationDatabase;
import com.example.vacationapp.entities.Vacation;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public class VacationDaoTest {
    private VacationDao dao;
    private VacationDatabase db;

    @Before
    public void createDb() {
        Context ctx = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(ctx, VacationDatabase.class)
                .allowMainThreadQueries()
                .build();
        dao = db.vacationDao();
    }

    @After
    public void closeDb() throws IOException {
        db.close();
    }

    @Test
    public void insertAndSearch() {
        dao.insert(new Vacation(0, "Beach Break", "DoubleTree", "9/01/25", "9/05/25", "Coastal"));
        dao.insert(new Vacation(0, "Mountain Retreat", "Alpine Inn", "10/01/25", "10/07/25", "Mountain"));
        List<Vacation> all = dao.getAllVacations();
        assertFalse(all.isEmpty());

        List<Vacation> res = dao.search("%Beach%");
        assertEquals(1, res.size());
        assertEquals("Beach Break", res.get(0).getVacationName());
    }
}
