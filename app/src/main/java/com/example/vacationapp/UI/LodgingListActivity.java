package com.example.vacationapp.UI;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacationapp.R;
import com.example.vacationapp.database.VacationRepository;
import com.example.vacationapp.entities.Lodging;

import java.util.List;

public class LodgingListActivity extends AppCompatActivity {
    private VacationRepository repo;
    private RecyclerView rv;
    private long vacationId;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lodging_list);

        vacationId = getIntent().getLongExtra("vacationId", -1L);
        repo = new VacationRepository(getApplication());

        rv = findViewById(R.id.rvLodgings);
        rv.setLayoutManager(new LinearLayoutManager(this));
        // TODO: set adapter and display lodgings
        List<Lodging> data = repo.lodgingsFor(vacationId);
        // adapter.submit(data); need to set adapter and display travel
    }
}
