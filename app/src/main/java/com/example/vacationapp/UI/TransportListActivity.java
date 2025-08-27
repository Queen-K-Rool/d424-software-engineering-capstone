package com.example.vacationapp.UI;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacationapp.R;
import com.example.vacationapp.database.VacationRepository;
import com.example.vacationapp.entities.*;

import java.util.List;

public class TransportListActivity extends AppCompatActivity {
    private VacationRepository repo;
    private RecyclerView rv;
    private long vacationId;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transport_list);

        vacationId = getIntent().getLongExtra("vacationId", -1L);
        repo = new VacationRepository(getApplication());

        rv = findViewById(R.id.rvTransport);
        rv.setLayoutManager(new LinearLayoutManager(this));

        List<Transport> data = repo.transportFor(vacationId);
        // adapter.submit(data); need to set adapter and display travel
    }
}
