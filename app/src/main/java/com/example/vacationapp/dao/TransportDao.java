package com.example.vacationapp.dao;

import androidx.room.*;

import com.example.vacationapp.entities.Transport;

import java.util.List;

@Dao
public interface TransportDao {
    @Query("SELECT * FROM transport WHERE vacationId=:vacationId ORDER BY id")
    List<Transport> forVacation(long vacationId);

    @Insert long insert(Transport t);
    @Update void update(Transport t);
    @Delete void delete(Transport t);

    @Query("SELECT * FROM transport WHERE id=:id LIMIT 1")
    Transport getById(long id);
}
