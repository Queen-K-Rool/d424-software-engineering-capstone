package com.example.vacationapp.UI;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacationapp.R;
import com.example.vacationapp.database.VacationRepository;
import com.example.vacationapp.entities.*;

import java.util.ArrayList;
import java.util.List;

public class TransportListActivity extends AppCompatActivity {
    private VacationRepository repo;
    private RecyclerView rv;
    private TransportAdapter adapter;

    private long vacationId = -1L;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transport_list);
        // setTitle("Transport Options"); created label in manifest - no longer need
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        vacationId = getIntent().getLongExtra("vacationId", -1L);
        if (vacationId <= 0) {
            // adding missing id fallback
            Toast.makeText(this, "Missing vacation ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        repo = new VacationRepository(getApplication());

        RecyclerView rv = findViewById(R.id.rvTransport);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransportAdapter(this, transport -> {
            Intent i = new Intent(this, TransportEditActivity.class);
            i.putExtra("vacationId", vacationId);
            i.putExtra("transportId", transport.id);
            startActivity(i);
        });
        rv.setAdapter(adapter);

        findViewById(R.id.fabAddTransport).setOnClickListener(v -> {
            Intent i = new Intent(this, TransportEditActivity.class);
            i.putExtra("vacationId", vacationId);
            startActivity(i);
        });
    }
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // fixing field clearing issue
            getOnBackPressedDispatcher().onBackPressed();
            // might just use finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        repo.transportForAsync(vacationId, list -> adapter.submit(list == null ? new ArrayList<>() : list));
    }
}
