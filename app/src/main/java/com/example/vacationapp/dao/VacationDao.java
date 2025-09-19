package com.example.vacationapp.dao;

import androidx.room.*;

import com.example.vacationapp.entities.*;

import java.util.*;

@Dao
public interface VacationDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(Vacation vacation);

    @Update
    void update(Vacation vacation);

    @Delete
    void delete(Vacation vacation);

    @Query("SELECT * FROM VACATIONS ORDER BY vacationID ASC")
    List<Vacation> getAllVacations();

    // adding search feature
    @Query("SELECT * FROM VACATIONS WHERE vacationName LIKE :q OR hotel LIKE :q ORDER BY vacationID ASC")
    List<Vacation> search(String q);
// creating a region section for recommended query
    @Query("SELECT * FROM VACATIONS WHERE (:preferredRegion IS NULL OR region = :preferredRegion) ORDER BY CASE WHEN region = :preferredRegion THEN 0 ELSE 1 END, vacationID ASC")
    List<Vacation> recommendByRegion(String preferredRegion);
    @Query("SELECT * FROM vacations WHERE vacationID = :id LIMIT 1")
    Vacation getById(int id);

}

