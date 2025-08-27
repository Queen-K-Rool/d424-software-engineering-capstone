package com.example.vacationapp.UI;

import android.content.Intent;
import android.os.Bundle;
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
    private final Handler debounceHandler = new Handler();
    private Runnable pendingSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_list);
      //  ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
        //    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
         //   v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
         //   return insets;
        //}); removed - interfering with layout formatting

        FloatingActionButton fab = findViewById(R.id.floatingActionButton4);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(VacationList.this, VacationDetails.class);
                startActivity(intent);
            }
        });
        RecyclerView recyclerView = findViewById(R.id.recyclerview);
        searchInput = findViewById(R.id.searchInput);
        vacationRepository = new VacationRepository(getApplication());
        List<Vacation> allVacations = vacationRepository.getmAllVacations();
        vacationAdapter = new VacationAdapter(this);
        recyclerView.setAdapter(vacationAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        vacationAdapter.setVacations(allVacations);


        vacationRepository.loadAllVacationsAsync(vacationAdapter::setVacations);

        //System.out.println(getIntent().getStringExtra("test")); kept just in case ?

        // filtered search set up

        EditText searchInput = findViewById(R.id.searchInput);
        if (searchInput != null) {
            searchInput.addTextChangedListener(new TextWatcher() {
                @Override
                public void afterTextChanged(Editable s) {
                    if (pendingSearch != null) debounceHandler.removeCallbacks(pendingSearch);
                    final String q = s == null ? "" : s.toString();
                    pendingSearch = () -> {
                        if (q.isEmpty()) {
                            vacationRepository.loadAllVacationsAsync(vacationAdapter::setVacations);
                        } else {
                            vacationRepository.searchVacationsAsync(q, vacationAdapter::setVacations);
                        }
                    };
                    debounceHandler.postDelayed(pendingSearch, 250); // 250ms debounce
                }

                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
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
        List<Vacation> allVacations = vacationRepository.getmAllVacations();
        RecyclerView recyclerView = findViewById(R.id.recyclerview);
        if (recyclerView.getAdapter() == null) {
            vacationAdapter = new VacationAdapter(this);
            recyclerView.setAdapter(vacationAdapter);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
        }
        EditText searchInput = findViewById(R.id.searchInput);
        String q = (searchInput != null && searchInput.getText() != null) ? searchInput.getText().toString() : "";
        List<Vacation> list = q.isEmpty()
                ? vacationRepository.getmAllVacations()
                : vacationRepository.searchVacations(q);
        vacationAdapter.setVacations(list);
        // removed vacationAdapter.setVacations(allVacations) because it was overriding the list
        // verify that there isn't unexpected interaction between variables ^ *****

        //Toast.makeText(VacationDetails.this,"refresh list",Toast.LENGTH_LONG).show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_report) {
            startActivity(new Intent(this, ReportActivity.class));
            return true;
        } else if (id == R.id.sample) {
            vacationRepository = new VacationRepository(getApplication());
            Vacation v = new Vacation(0, "New Zealand", "DoubleTree", "8/12/25", "8/28/25", "Coastal");
            vacationRepository.insert(v);
            v = new Vacation(0, "Brazil", "Rio De Janeiro Hotel", "7/21/25", "8/4/25", "Urban");
            vacationRepository.insert(v);
            Excursion e = new Excursion(0, "Kayaking", "8/12/2025", 1, "Bring swimsuit");
            vacationRepository.insert(e);
            e = new Excursion(0, "Hiking", "10/25/2025", 1, "Wear comfy shoes");
            vacationRepository.insert(e);
            Toast.makeText(this, "Sample data inserted", Toast.LENGTH_SHORT).show();

            // refresh - possibly causing the crash
            List<Vacation> list = (searchInput != null && searchInput.getText() != null
                    && !searchInput.getText().toString().isEmpty()) ? vacationRepository.searchVacations(searchInput.getText().toString())
                    : vacationRepository.getmAllVacations();
            vacationAdapter.setVacations(list);
            return true;
        } else if (id == android.R.id.home) {
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}


