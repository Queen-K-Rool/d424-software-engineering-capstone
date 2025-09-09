package com.example.vacationapp.UI;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.*;

import com.example.vacationapp.*;
import com.example.vacationapp.database.VacationRepository;
import com.example.vacationapp.entities.Lodging;

public class LodgingEditActivity extends AppCompatActivity {
    private VacationRepository repo; private long vacationId; private long lodgingId=-1;
    private EditText etHotel, etNights, etRate;

    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        setContentView(R.layout.activity_lodging_edit);
        repo = new VacationRepository(getApplication());
        vacationId = getIntent().getLongExtra("vacationId",-1L);
        lodgingId = getIntent().getLongExtra("lodgingId",-1L);

        etHotel=findViewById(R.id.etHotel); etNights=findViewById(R.id.etNights); etRate=findViewById(R.id.etRate);

        if(lodgingId>0){
            repo.lodgingByIdAsync(lodgingId, l -> {
                if(l!=null){ etHotel.setText(l.hotelName); etNights.setText(String.valueOf(l.nights)); etRate.setText(String.valueOf(l.nightlyRate)); }
            });
        }

        findViewById(R.id.btnSave).setOnClickListener(v->{
            String hotel = etHotel.getText().toString().trim();
            String nightsS = etNights.getText().toString().trim();
            String rateS = etRate.getText().toString().trim();
            if(hotel.isEmpty() || nightsS.isEmpty() || rateS.isEmpty()){ toast("All fields required"); return; }
            int nights = Integer.parseInt(nightsS);
            double rate = Double.parseDouble(rateS);
            if(nights<=0 || rate<0){ toast("Nights must be > 0; Rate >= 0"); return; }

            Lodging l = new Lodging(lodgingId, vacationId, hotel, nights, rate);
            if(lodgingId>0) repo.updateLodgingAsync(l, ()->{ toast("Updated"); finish(); });
            else repo.insertLodgingAsync(l, id->{ toast("Saved"); finish(); });
        });

        findViewById(R.id.btnDelete).setOnClickListener(v->{
            if(lodgingId<=0){ finish(); return; }
            Lodging l = new Lodging(lodgingId, vacationId, etHotel.getText().toString().trim(),
                    Integer.parseInt(etNights.getText().toString().trim()),
                    Double.parseDouble(etRate.getText().toString().trim()));
            repo.deleteLodgingAsync(l, ()->{ toast("Deleted"); finish(); });
        });
    }
    private void toast(String m){ Toast.makeText(this,m,Toast.LENGTH_SHORT).show(); }
}
