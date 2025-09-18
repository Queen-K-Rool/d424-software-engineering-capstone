package com.example.vacationapp.UI;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.vacationapp.R;
import com.example.vacationapp.database.VacationRepository;
import com.example.vacationapp.entities.Transport;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class TransportEditActivity extends AppCompatActivity {

    private VacationRepository repo;
    private long vacationId = -1L;
    private long transportId = -1L;

    private EditText etMode, etCarrier, etDepart, etReturn;

    private final SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transport_edit);
        setTitle("Edit Transport");

        repo = new VacationRepository(getApplication());
        vacationId = getIntent().getLongExtra("vacationId", -1L);
        transportId = getIntent().getLongExtra("transportId", -1L);

        etMode   = findViewById(R.id.etMode);
        etCarrier= findViewById(R.id.etCarrier);
        etDepart = findViewById(R.id.etDepart);
        etReturn = findViewById(R.id.etReturn);

        // date pickers
        etDepart.setOnClickListener(v -> showPicker(etDepart));
        etReturn.setOnClickListener(v -> showPicker(etReturn));

        if (transportId > 0) {
            repo.transportByIdAsync(transportId, t -> {
                if (t != null) {
                    etMode.setText(t.mode);
                    etCarrier.setText(t.carrier);
                    etDepart.setText(t.departDate);
                    etReturn.setText(t.returnDate);
                }
            });
        }

        Button btnSave = findViewById(R.id.btnSave);
        Button btnDelete = findViewById(R.id.btnDelete);

        btnSave.setOnClickListener(v -> {
            String mode = etMode.getText().toString().trim();
            String carrier = etCarrier.getText().toString().trim();
            String depart = etDepart.getText().toString().trim();
            String ret = etReturn.getText().toString().trim();

            if (mode.isEmpty() || carrier.isEmpty() || depart.isEmpty() || ret.isEmpty()) {
                toast("All fields are required");
                return;
            }
            if (!isValidDate(depart) || !isValidDate(ret)) {
                toast("Dates must be in MM/DD/YYYY format");
                return;
            }
            if (!isChronological(depart, ret)) {
                toast("Return date must be after depart date");
                return;
            }

            Transport t = new Transport(transportId, vacationId, mode, carrier, depart, ret);
            if (transportId > 0) {
                repo.updateTransportAsync(t, () -> { toast("Updated"); finish(); });
            } else {
                repo.insertTransportAsync(t, id -> { toast("Saved"); finish(); });
            }
        });

        btnDelete.setOnClickListener(v -> {
            if (transportId <= 0) { finish(); return; }
            Transport t = new Transport(
                    transportId, vacationId,
                    etMode.getText().toString().trim(),
                    etCarrier.getText().toString().trim(),
                    etDepart.getText().toString().trim(),
                    etReturn.getText().toString().trim()
            );
            repo.deleteTransportAsync(t, () -> { toast("Deleted"); finish(); });
        });
    }

    private void showPicker(EditText target) {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) ->
                target.setText(String.format(Locale.US, "%02d/%02d/%04d", m + 1, d, y)),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private boolean isValidDate(String s) {
        try { sdf.setLenient(false); sdf.parse(s); return true; }
        catch (ParseException e) { return false; }
    }

    private boolean isChronological(String start, String end) {
        try { return sdf.parse(end).after(sdf.parse(start)); }
        catch (ParseException e) { return false; }
    }

    private void toast(String m){ Toast.makeText(this, m, Toast.LENGTH_SHORT).show(); }
}
