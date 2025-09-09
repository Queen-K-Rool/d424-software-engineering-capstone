package com.example.vacationapp.dao;

import androidx.room.*;

import com.example.vacationapp.entities.*;

import java.util.List;

@Dao
public interface LodgingDao {
    @Query("SELECT * FROM lodgings WHERE vacationId=:vacationId ORDER BY id")
    List<Lodging> forVacation(long vacationId);

    @Insert long insert(Lodging l);
    @Update void update(Lodging l);
    @Delete void delete(Lodging l);

    @Query("SELECT * FROM lodgings WHERE id=:id LIMIT 1")
    Lodging getById(long id);
}

