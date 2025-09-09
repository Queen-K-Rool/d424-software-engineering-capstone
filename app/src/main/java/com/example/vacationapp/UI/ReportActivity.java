package com.example.vacationapp.UI;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.vacationapp.R;
import com.example.vacationapp.dao.ExcursionDao;
import com.example.vacationapp.dao.VacationDao;
import com.example.vacationapp.database.VacationDatabase;
import com.example.vacationapp.report.LocalReportDataSource;
import com.example.vacationapp.report.ReportDataSource;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ReportActivity extends BaseActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        TextView title = findViewById(R.id.reportTitle);
        TextView stamp = findViewById(R.id.reportTimestamp);
        RecyclerView rv = findViewById(R.id.reportRecycler);

        title.setText("Itinerary Report");
        stamp.setText(new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date()));

        VacationDatabase db = VacationDatabase.getDatabase(getApplication());
        VacationDao vDao = db.vacationDao();
        ExcursionDao eDao = db.excursionDao();


        ReportDataSource ds = new LocalReportDataSource(vDao, eDao);
        ReportAdapter adapter = new ReportAdapter();
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);
        adapter.submit(ds.buildRows());
    }
}