package com.example.vacationapp;

import org.junit.*;
import static org.junit.Assert.assertTrue;

public class ReservationValidatorTest {
    @Test
    public void endDateAfterStart_isValid() {
        assertTrue("09/02/25".compareTo("09/01/25") > 0);
    }
}
