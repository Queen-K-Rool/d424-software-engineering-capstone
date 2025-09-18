package com.example.vacationapp.UI;

import android.os.Bundle;
import android.os.*;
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
import com.example.vacationapp.report.ReportRow;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.*;

public class ReportActivity extends BaseActivity {
    private RecyclerView rv;
    private ReportAdapter adapter;

    private final ExecutorService exec = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        // updated unnecessary shadow calls
        rv = findViewById(R.id.reportRecycler);
        adapter = new ReportAdapter();

        TextView title = findViewById(R.id.reportTitle);
        TextView stamp = findViewById(R.id.reportTimestamp);

        title.setText("Itinerary Report");
        stamp.setText(new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date()));

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        // correcting dao building structure
        VacationDatabase db = VacationDatabase.getDatabase(getApplicationContext());
        VacationDao vDao = db.vacationDao();
        ExcursionDao eDao = db.excursionDao();
        ReportDataSource ds = new LocalReportDataSource(vDao, eDao);

        exec.execute(() -> {
            List<ReportRow> rows = ds.buildRows();
            main.post(() -> {

                adapter.submit(rows);

            });
        });
    }
}
