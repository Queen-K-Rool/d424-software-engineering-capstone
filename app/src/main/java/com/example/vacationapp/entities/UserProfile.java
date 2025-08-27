package com.example.vacationapp.entities;

import androidx.annotation.NonNull;
import androidx.room.*;

@Entity(tableName = "profiles", indices = {@Index(value = {"email"}, unique = true)})
public class UserProfile {
    @PrimaryKey(autoGenerate = true)
    public long id;
    @NonNull
    public String name;
    @NonNull
    public String email;
    // including region and mode for QOL - pending functionality test
    public String preferredRegion;
    public String preferredMode;
    public boolean prefersAllInclusive;

    public UserProfile(long id, @NonNull String name, @NonNull String email,
                       String preferredRegion, String preferredMode, boolean prefersAllInclusive) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.preferredRegion = preferredRegion;
        this.preferredMode = preferredMode;
        this.prefersAllInclusive = prefersAllInclusive;
    }
}

