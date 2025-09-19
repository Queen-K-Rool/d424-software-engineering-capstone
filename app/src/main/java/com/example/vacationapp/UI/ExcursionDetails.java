package com.example.vacationapp.UI;

import static com.example.vacationapp.UI.ExcursionDetails.Keys.END_DATE;
import static com.example.vacationapp.UI.ExcursionDetails.Keys.START_DATE;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacationapp.R;
import com.example.vacationapp.database.VacationRepository;
import com.example.vacationapp.entities.Excursion;
import com.example.vacationapp.entities.Vacation;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExcursionDetails extends BaseActivity {
// using final Keys to avoid keyword deviation
    public final class Keys {
        private Keys() {}
        public static final String VACATION_ID   = "vacationID";
        public static final String EXCURSION_ID  = "excursionID";
        public static final String VACATION_NAME = "vacationName";
        public static final String HOTEL         = "hotel";
        public static final String START_DATE    = "startDate";
        public static final String END_DATE      = "endDate";
    }

    private int excursionID = -1;
    private int vacationID = -1;

    private EditText editName;
    private EditText editDate;
    private EditText editNote;
    private final SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);


    private VacationRepository vacationRepository;

    private boolean validateExcursion(String name, String date) {
        if (name == null || name.trim().isEmpty()) {
            Toast.makeText(this, "Excursion name is required", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (date == null || date.trim().isEmpty()) {
            Toast.makeText(this, "Excursion date is required", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_excursion_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets s = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(s.left, s.top, s.right, s.bottom);
            return insets;
        });
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        editName = findViewById(R.id.excursionName);
        editDate = findViewById(R.id.excursionDate);
        editNote = findViewById(R.id.note);

        vacationRepository = new VacationRepository(getApplication());


        Intent intent = getIntent();
        excursionID = intent.getIntExtra("excursionID", -1);
        vacationID  = intent.getIntExtra("vacationID", -1);


        if (excursionID != -1) {
            List<Excursion> all = vacationRepository.getmAllExcursions();
            for (Excursion e : all) {
                if (e.getExcursionID() == excursionID) {
                    editName.setText(e.getExcursionName());
                     editDate.setText(e.getExcursionDate());
                     editNote.setText(e.getNote());
                     // note feature
                    break;
                }
            }
        }

        editDate.setFocusable(false);
        editDate.setClickable(true);
        editDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(
                    ExcursionDetails.this,
                    (view, y, m, d) -> {
                        String picked = String.format(Locale.US, "%02d/%02d/%04d", m + 1, d, y);
                        editDate.setText(picked);
                    },
                    c.get(Calendar.YEAR),
                    c.get(Calendar.MONTH),
                    c.get(Calendar.DAY_OF_MONTH)
            ).show();
        });
    }

    // save/delete functionality
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_excursiondetails, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        if (id == R.id.excursionsave) {
            return handleSave();
        } else if (id == R.id.excursiondelete) {
            return handleDelete();
        } else if (id == R.id.excursionnotify) {
            return handleNotify();
        }
        return super.onOptionsItemSelected(item);
    }

    private boolean handleSave() {
        String name = editName.getText().toString().trim();
        String date = editDate.getText().toString().trim();
        String note = editNote.getText().toString().trim();

        if (name.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Name and date are required", Toast.LENGTH_LONG).show();
            return true;
        }

        // date validation
        sdf.setLenient(false);
        Date excursionDate;
        try {
            excursionDate = sdf.parse(date);
        } catch (ParseException e) {
            Toast.makeText(this, "Date must be MM/DD/YYYY", Toast.LENGTH_LONG).show();
            return true;
        }


        String vStart = getIntent().getStringExtra(START_DATE);
        String vEnd   = getIntent().getStringExtra(END_DATE);
        if (vStart == null || vEnd == null) {
            for (Vacation v : vacationRepository.getmAllVacations()) {
                if (v.getVacationID() == vacationID) {
                    vStart = v.getStartDate();
                    vEnd   = v.getEndDate();
                    break;
                }
            }
        }
        if (vStart == null || vEnd == null) {
            Toast.makeText(this, "Vacation dates not found", Toast.LENGTH_LONG).show();
            return true;
        }
        try {
            Date vs = sdf.parse(vStart);
            Date ve = sdf.parse(vEnd);
            if (excursionDate.before(vs) || excursionDate.after(ve)) {
                Toast.makeText(this, "Excursion date must be within the vacation dates", Toast.LENGTH_LONG).show();
                return true;
            }
        } catch (ParseException e) {
            Toast.makeText(this, "Vacation dates invalid", Toast.LENGTH_LONG).show();
            return true;
        }


        if (excursionID == -1) {
            List<Excursion> all = vacationRepository.getmAllExcursions();
            int newID = (all == null || all.isEmpty()) ? 1 : all.get(all.size() - 1).getExcursionID() + 1;
            Excursion e = new Excursion(newID, name, date, vacationID, note);
            vacationRepository.insert(e);
        } else {
            Excursion e = new Excursion(excursionID, name, date, vacationID, note);
            vacationRepository.update(e);
        }
        finish();
        return true;
    }

    private boolean handleDelete() {
        if (excursionID == -1) {
            Toast.makeText(this, "Nothing to delete", Toast.LENGTH_LONG).show();
            return true;
        }
        for (Excursion e : vacationRepository.getmAllExcursions()) {
            if (e.getExcursionID() == excursionID) {
                vacationRepository.delete(e);
                Toast.makeText(this, "Excursion deleted", Toast.LENGTH_SHORT).show();
                finish();
                return true;
            }
        }
        Toast.makeText(this, "Not found", Toast.LENGTH_LONG).show();
        return true;
    }

    private boolean handleNotify() {
        String name = editName.getText().toString().trim();
        String date = editDate.getText().toString().trim();
        if (name.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Enter name and date first", Toast.LENGTH_LONG).show();
            return true;
        }
        try {
            Date d = sdf.parse(date);
            scheduleNotification(d.getTime(), "Excursion: " + name + " is today!");
            Toast.makeText(this, "Notification set", Toast.LENGTH_LONG).show();
        } catch (ParseException e) {
            Toast.makeText(this, "Date must be MM/DD/YYYY", Toast.LENGTH_LONG).show();
        }
        return true;
    }


    private void scheduleNotification(long triggerAtMillis, String message) {
        Intent intent = new Intent(this, MyReceiver.class);
        intent.putExtra("key", message);
        PendingIntent sender = PendingIntent.getBroadcast(
                this, new java.util.Random().nextInt(), intent, PendingIntent.FLAG_IMMUTABLE
        );
        AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        am.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, sender);

    }}
