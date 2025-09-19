package com.example.vacationapp.UI;

import android.content.Intent;
import android.os.Bundle;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import android.os.Handler;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacationapp.R;
import com.example.vacationapp.database.VacationRepository;
import com.example.vacationapp.entities.Excursion;
import com.example.vacationapp.entities.Vacation;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class VacationList extends BaseActivity {
    private VacationRepository vacationRepository;
    private VacationAdapter vacationAdapter;
    private RecyclerView recyclerView;
    private EditText searchInput;
    private final Handler debounceHandler = new Handler(Looper.getMainLooper());
    private Runnable pendingSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_list);

        FloatingActionButton fab = findViewById(R.id.floatingActionButton4);
        fab.setOnClickListener(view -> {
            Intent intent = new Intent(VacationList.this, VacationDetails.class);
            startActivity(intent);
        });

        recyclerView = findViewById(R.id.recyclerview);
        searchInput = findViewById(R.id.searchInput);

        vacationRepository = new VacationRepository(getApplication());
        vacationAdapter = new VacationAdapter(this);
        recyclerView.setAdapter(vacationAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        vacationRepository.loadAllVacationsAsync(list ->
                recyclerView.post(() -> vacationAdapter.setVacations(list)));

        // filtered search
        searchInput = findViewById(R.id.searchInput);

        if (searchInput != null) {
            searchInput.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    if (pendingSearch != null) debounceHandler.removeCallbacks(pendingSearch);
                    final String q = (s == null) ? "" : s.toString();
                    pendingSearch = () -> {
                        if (q.isEmpty()) {
                            vacationRepository.loadAllVacationsAsync(list ->
                                    recyclerView.post(() -> vacationAdapter.setVacations(list)));
                        } else {
                            vacationRepository.searchVacationsAsync(q, list ->
                                    recyclerView.post(() -> vacationAdapter.setVacations(list)));
                        }
                    };
                    debounceHandler.postDelayed(pendingSearch, 250);
                }
            });
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vacation_list, menu);
        return true;

    }

    @Override
    protected void onResume() {
        super.onResume();
        String q = (searchInput != null && searchInput.getText() != null) ? searchInput.getText().toString() : "";
        if (q.isEmpty()) {
            vacationRepository.loadAllVacationsAsync(list ->
                    recyclerView.post(() -> vacationAdapter.setVacations(list)));
        } else {
            vacationRepository.searchVacationsAsync(q, list ->
                    recyclerView.post(() -> vacationAdapter.setVacations(list)));
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_report) {
            startActivity(new Intent(this, ReportActivity.class));
            return true;

        } else if (id == R.id.sample) {
            Vacation v = new Vacation(0, "New Zealand", "DoubleTree", "8/12/25", "8/28/25", "Coastal");
            vacationRepository.insertVacationReturningIdAsync(v, insertedId1 -> {
                Vacation v2 = new Vacation(0, "Brazil", "Rio De Janeiro Hotel", "7/21/25", "8/4/25", "Urban");
                vacationRepository.insertVacationReturningIdAsync(v2, insertedId2 -> {
                    Excursion e1 = new Excursion(0, "Kayaking", "8/12/2025", 1, "Bring swimsuit");
                    vacationRepository.insertExcursionAsync(e1, () -> {
                        Excursion e2 = new Excursion(0, "Hiking", "10/25/2025", 1, "Wear comfy shoes");
                        vacationRepository.insertExcursionAsync(e2, () -> {
                            Toast.makeText(this, "Sample data inserted", Toast.LENGTH_SHORT).show();
                            String q = (searchInput != null && searchInput.getText() != null)
                                    ? searchInput.getText().toString()
                                    : "";
                            if (q.isEmpty()) {
                                vacationRepository.loadAllVacationsAsync(vacationAdapter::setVacations);
                            } else {
                                vacationRepository.searchVacationsAsync(q, vacationAdapter::setVacations);
                            }
                        });
                    });
                });
            });
            return true;

        } else if (id == android.R.id.home) {
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}


