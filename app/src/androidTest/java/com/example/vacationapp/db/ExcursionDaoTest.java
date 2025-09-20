package com.example.vacationapp.db;

import static org.junit.Assert.*;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.vacationapp.dao.ExcursionDao;
import com.example.vacationapp.dao.VacationDao;
import com.example.vacationapp.database.VacationDatabase;
import com.example.vacationapp.entities.Excursion;
import com.example.vacationapp.entities.Vacation;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public class ExcursionDaoTest {

    private VacationDatabase db;
    private VacationDao vacationDao;
    private ExcursionDao excursionDao;

    @Before
    public void createDb() {
        Context ctx = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(ctx, VacationDatabase.class)
                .allowMainThreadQueries()
                .build();
        vacationDao = db.vacationDao();
        excursionDao = db.excursionDao();
    }

    @After
    public void closeDb() throws IOException {
        db.close();
    }

    @Test
    public void insertExcursions_andQueryByVacation() {
        long vacId = vacationDao.insert(
                new Vacation(0, "New Zealand", "DoubleTree", "08/12/2025", "08/28/2025", "Coastal")
        );
        assertTrue(vacId > 0);

        excursionDao.insert(new Excursion(0, "Kayaking", "08/12/2025", (int) vacId, "Bring swimsuit"));
        excursionDao.insert(new Excursion(0, "Hiking", "08/15/2025", (int) vacId, "Wear comfy shoes"));

        List<Excursion> list = excursionDao.forVacation((int) vacId);
        assertEquals(2, list.size());
        assertEquals("Kayaking", list.get(0).getExcursionName());
    }
}
