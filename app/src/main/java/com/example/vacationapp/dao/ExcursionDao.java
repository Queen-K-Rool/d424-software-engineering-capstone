package com.example.vacationapp.dao;
import androidx.room.*;
import com.example.vacationapp.entities.*;
import java.util.*;

@Dao
public interface ExcursionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(Excursion excursion);

    @Update
    void update(Excursion excursion);

    @Delete
    void delete(Excursion excursion);

    @Query("SELECT * FROM EXCURSIONS ORDER BY excursionID ASC")
    List<Excursion> getAllExcursions();

    @Query("SELECT * FROM EXCURSIONS WHERE vacationID = :vac ORDER BY excursionID ASC")
    List<Excursion> getAssociatedExcursions(int vac);
    @Query("SELECT * FROM excursions WHERE vacationID = :vacationId ORDER BY excursionDate")
    List<Excursion> forVacation(int vacationId);
}

