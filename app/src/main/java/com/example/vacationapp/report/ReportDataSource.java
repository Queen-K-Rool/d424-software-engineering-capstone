package com.example.vacationapp.report;

import java.util.List;
// for polymorphism task
public interface ReportDataSource {
    List<ReportRow> buildRows();
}
