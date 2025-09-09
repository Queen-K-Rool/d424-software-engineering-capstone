package com.example.vacationapp.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class Validators {
    private static final SimpleDateFormat DF = new SimpleDateFormat("M/d/yy", Locale.US);

    private Validators() {
    }

    public static boolean inRange(String start, String end, String date) {
        try {
            Date s = DF.parse(start), e = DF.parse(end), d = DF.parse(date);
            return d.equals(s) || d.equals(e) || (d.after(s) && d.before(e));
        } catch (ParseException ex) {
            return false;
        }
    }

    public static boolean rangeWithin(String start, String end, String subStart, String subEnd) {
        try {
            Date s = DF.parse(start), e = DF.parse(end), ss = DF.parse(subStart), ee = DF.parse(subEnd);
            return !ee.before(ss) && !ss.before(s) && !ee.after(e);
        } catch (ParseException ex) {
            return false;
        }
    }

    public static boolean nonEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }

    public static boolean transportWithin(String vacStart, String vacEnd, String depart, String ret) {
        return rangeWithin(vacStart, vacEnd, depart, ret);
    }
}
