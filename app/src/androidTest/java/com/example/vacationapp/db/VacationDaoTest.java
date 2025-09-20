package com.example.vacationapp.db;

import static org.junit.Assert.*;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.vacationapp.dao.VacationDao;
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

    private VacationDatabase db;
    private VacationDao vacationDao;

    @Before
    public void createDb() {
        Context ctx = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(ctx, VacationDatabase.class)
                .allowMainThreadQueries()
                .build();
        vacationDao = db.vacationDao();
    }

    @After
    public void closeDb() throws IOException {
        db.close();
    }

    @Test
    public void insertReadSearchUpdateDelete() {
        // Insert (id=0 => auto-generate) unsure if necessary for testing
        Vacation v = new Vacation(
                0,
                "Hawaii",
                "Hilton",
                "08/01/2025",
                "08/07/2025",
                "Coastal"
        );
        long id = vacationDao.insert(v);
        assertTrue(id > 0);

        // reads
        List<Vacation> all = vacationDao.getAllVacations();
        assertEquals(1, all.size());
        Vacation saved = all.get(0);
        assertEquals("Hawaii", saved.getVacationName());
        assertEquals("Hilton", saved.getHotel());

        // search
        List<Vacation> found = vacationDao.search("%Haw%");
        assertEquals(1, found.size());
        assertEquals("Hawaii", found.get(0).getVacationName());

        // update
        saved.setHotel("Hilton Lagoon");
        vacationDao.update(saved);
        Vacation reloaded = vacationDao.getById(saved.getVacationID());
        assertEquals("Hilton Lagoon", reloaded.getHotel());

        // delete
        vacationDao.delete(reloaded);
        assertEquals(0, vacationDao.getAllVacations().size());
    }
}

