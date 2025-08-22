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

public class VacationList extends AppCompatActivity {
    private VacationRepository vacationRepository;
    private VacationAdapter vacationAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        FloatingActionButton fab = findViewById(R.id.floatingActionButton4);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(VacationList.this, VacationDetails.class);
                startActivity(intent);
            }
        });
        RecyclerView recyclerView=findViewById(R.id.recyclerview);
        vacationRepository=new VacationRepository(getApplication());
        List<Vacation> allVacations=vacationRepository.getmAllVacations();
        final VacationAdapter vacationAdapter=new VacationAdapter(this);
        recyclerView.setAdapter(vacationAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        vacationAdapter.setVacations(allVacations);
        //System.out.println(getIntent().getStringExtra("test")); kept just in case ?

        // filtered search set up

        EditText searchInput = findViewById(R.id.searchInput);
        searchInput.addTextChangedListener(new TextWatcher() {

            @Override
            public void afterTextChanged(Editable s) {
                List<Vacation> filtered = vacationRepository.searchVacations(s.toString());
                vacationAdapter.setVacations(filtered);
            }
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
        });

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vacation_list, menu);
        return true;

    }
    @Override
    protected void onResume() {

        super.onResume();
        List<Vacation> allVacations=vacationRepository.getmAllVacations();
        RecyclerView recyclerView=findViewById(R.id.recyclerview);
        if (recyclerView.getAdapter() == null) {
            final VacationAdapter vacationAdapter = new VacationAdapter(this);
            recyclerView.setAdapter(vacationAdapter);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
        }
        EditText searchInput = findViewById(R.id.searchInput);
        String q = searchInput.getText() == null ? "" : searchInput.getText().toString();
        List<Vacation> list = q.isEmpty() ? vacationRepository.getmAllVacations() : vacationRepository.searchVacations(q);
        vacationAdapter.setVacations(list);
        vacationAdapter.setVacations(allVacations);
        // verify that there isn't unexpected interaction between variables ^ *****

        //Toast.makeText(VacationDetails.this,"refresh list",Toast.LENGTH_LONG).show();
    }


    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.sample) {
            vacationRepository=new VacationRepository(getApplication());
            //Toast.makeText(ProductList.this,"put in sample data",Toast.LENGTH_LONG).show();
            Vacation vacation = new Vacation(0, "New Zealand", "DoubleTree", "8/12/25", "8/28/25");
            vacationRepository.insert(vacation);
            vacation = new Vacation(0, "Brazil", "Rio De Janeiro Hotel", "7/21/25", "8/4/25");
            vacationRepository.insert(vacation);
            Excursion excursion=new Excursion(0,"Kayaking","8/12/2025",1, "Bring swimsuit");
            vacationRepository.insert(excursion);
            excursion=new Excursion(0,"Hiking","10/25/2025",1, "Wear comfy shoes");
            vacationRepository.insert(excursion);
            return true;
        }
        if (item.getItemId() == android.R.id.home) {
            this.finish();
            //Intent intent=new Intent(VacationList.this,VacationDetails.class);
            //startActivity(intent);
            return true;
        }
        return true;
    }

}