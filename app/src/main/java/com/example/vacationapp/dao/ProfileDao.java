package com.example.vacationapp.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.vacationapp.entities.UserProfile;

import java.util.List;

@Dao
public interface ProfileDao {
    @Query("SELECT * FROM profiles LIMIT 1")
    UserProfile getPrimary(); // you already had this

    // ✅ Add these two:
    @Query("SELECT * FROM profiles WHERE email = :email LIMIT 1")
    UserProfile findByEmail(String email);

    @Query("SELECT * FROM profiles WHERE id = :id LIMIT 1")
    UserProfile findById(long id);

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(UserProfile profile);

    @Update
    int update(UserProfile profile);
}


