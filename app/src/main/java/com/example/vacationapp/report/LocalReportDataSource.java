package com.example.vacationapp.report;

import com.example.vacationapp.dao.ExcursionDao;
import com.example.vacationapp.dao.VacationDao;
import com.example.vacationapp.entities.Excursion;
import com.example.vacationapp.entities.Vacation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class LocalReportDataSource implements ReportDataSource {
    private final VacationDao vacationDao;
    private final ExcursionDao excursionDao;

    public LocalReportDataSource(VacationDao vacationDao, ExcursionDao excursionDao) {
        this.vacationDao = vacationDao;
        this.excursionDao = excursionDao;
    }
// joins vacations and excursions, fix getAllVacations error | possibly change to getmAllVacations**
    @Override
    public List<ReportRow> buildRows() {
        List<ReportRow> rows = new ArrayList<>();
        for (Vacation v : vacationDao.getAllVacations()) {
            List<Excursion> ex = excursionDao.getAssociatedExcursions(v.getVacationID());
            String excursionNames = ex.stream().map(Excursion::getExcursionName).collect(Collectors.joining(", "));
            String dates = (v.getStartDate() == null ? "" : v.getStartDate()) + " – " + (v.getEndDate() == null ? "" : v.getEndDate());
            rows.add(new ReportRow(
                    v.getVacationName(),
                    dates,
                    v.getHotel() == null ? "TBD" : v.getHotel(),
                    excursionNames.isEmpty() ? "None" : excursionNames,
                    System.currentTimeMillis()
            ));
        }
        return rows;
    }
}
