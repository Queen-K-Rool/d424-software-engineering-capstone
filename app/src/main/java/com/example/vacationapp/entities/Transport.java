package com.example.vacationapp.entities;

import androidx.annotation.NonNull;
import androidx.room.*;

@Entity(tableName = "transport",
        foreignKeys = @ForeignKey(
                entity = Vacation.class,
                parentColumns = "vacationID",
                childColumns = "vacationId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("vacationId")})
public class Transport {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long vacationId;
    @NonNull
    public String mode;
    @NonNull
    public String carrier;
    @NonNull
    public String departDate;
    @NonNull
    public String returnDate;

    public Transport(long id, long vacationId, @NonNull String mode, @NonNull String carrier,
                     @NonNull String departDate, @NonNull String returnDate) {
        this.id = id;
        this.vacationId = vacationId;
        this.mode = mode;
        this.carrier = carrier;
        this.departDate = departDate;
        this.returnDate = returnDate;
    }
}

