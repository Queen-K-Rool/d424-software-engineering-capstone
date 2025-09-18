package com.example.vacationapp.UI;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacationapp.R;
import com.example.vacationapp.database.VacationRepository;
import com.example.vacationapp.entities.Lodging;

import java.util.ArrayList;
import java.util.List;

public class LodgingListActivity extends AppCompatActivity {
    private VacationRepository repo;
    private LodgingAdapter adapter;
    private long vacationId;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_lodging_list);
        //setTitle("Lodging Options"); created label in manifest
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        vacationId = getIntent().getLongExtra("vacationId", -1L);
        if (vacationId <= 0) {
            finish();
            return;
        }

        repo = new VacationRepository(getApplication());
        RecyclerView rv = findViewById(R.id.rvLodgings);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LodgingAdapter(this, l -> {

            Intent i = new Intent(this, LodgingEditActivity.class);
            i.putExtra("vacationId", vacationId);
            i.putExtra("lodgingId", l.id);
            startActivity(i);
        });
        rv.setAdapter(adapter);

        findViewById(R.id.fabAddLodging).setOnClickListener(v -> {
            Intent i = new Intent(this, LodgingEditActivity.class);
            i.putExtra("vacationId", vacationId);
            startActivity(i);
        });
    }
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // fixing field clearing issue
            getOnBackPressedDispatcher().onBackPressed();
            // may just use finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        repo.lodgingsForAsync(vacationId, adapter::submit);
    }
}
