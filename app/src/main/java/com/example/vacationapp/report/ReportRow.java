package com.example.vacationapp.report;

// for multi-column rows + title + timestamp
public class ReportRow {
    private final String title;
    private final String dates;
    private final String lodging;
    private final String excursions;
    private final long lastUpdated;

    public ReportRow(String title, String dates, String lodging, String excursions, long lastUpdated) {
        this.title = title;
        this.dates = dates;
        this.lodging = lodging;
        this.excursions = excursions;
        this.lastUpdated = lastUpdated;
    }

    public String getTitle() {
        return title;
    }

    public String getDates() {
        return dates;
    }

    public String getLodging() {
        return lodging;
    }

    public String getExcursions() {
        return excursions;
    }

    public long getLastUpdated() {
        return lastUpdated;
    }
}
