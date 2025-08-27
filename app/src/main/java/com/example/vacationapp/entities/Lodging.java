package com.example.vacationapp.entities;

import androidx.annotation.NonNull;
import androidx.room.*;

@Entity(tableName = "lodgings",
        foreignKeys = @ForeignKey(
                entity = Vacation.class,
                parentColumns = "vacationID",
                childColumns = "vacationId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("vacationId")})
public class Lodging {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long vacationId;
    @NonNull
    public String hotelName;
    public int nights;
    public double nightlyRate;

    public Lodging(long id, long vacationId, @NonNull String hotelName, int nights, double nightlyRate) {
        this.id = id;
        this.vacationId = vacationId;
        this.hotelName = hotelName;
        this.nights = nights;
        this.nightlyRate = nightlyRate;
    }
}

