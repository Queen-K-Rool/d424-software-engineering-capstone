package com.example.vacationapp.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.vacationapp.entities.UserProfile;

@Dao
public interface ProfileDao {
    @Query("Select * FROM profiles LIMIT 1")
    UserProfile getPrimary();

    @Insert
    long insert(UserProfile p);

    @Update
    void update(UserProfile p);
}
