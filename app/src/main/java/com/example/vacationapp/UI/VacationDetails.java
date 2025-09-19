package com.example.vacationapp.UI;

import android.app.*;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacationapp.R;
import com.example.vacationapp.database.VacationRepository;
import com.example.vacationapp.entities.Excursion;
import com.example.vacationapp.entities.Transport;
import com.example.vacationapp.entities.Vacation;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.*;
import java.util.ArrayList;
import java.util.*;
import java.util.List;

public class VacationDetails extends BaseActivity {
    public final class Keys {
        private Keys() {
        }

        public static final String VACATION_ID = "vacationID";
        public static final String EXCURSION_ID = "excursionID";
        public static final String VACATION_NAME = "vacationName";
        public static final String HOTEL = "hotel";
        public static final String START_DATE = "startDate";
        public static final String END_DATE = "endDate";
    }

    String name;
    String hotel;
    String startDate;
    String endDate;
    String region;
    int vacationID;
    EditText editName;
    EditText editHotel;
    EditText editStartDate;
    EditText editEndDate;
    VacationRepository vacationRepository;
    Vacation currentVacation;
    int numExcursions;
    private long currentVacationId = -1L;
    private RecyclerView excursionRv;
    private ExcursionAdapter excursionAdapter;

    private boolean validateVacation(String name, String hotel, String start, String end) {
        if (name == null || name.trim().isEmpty()) {
            Toast.makeText(this, "Vacation name is required", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (start == null || start.trim().isEmpty() || end == null || end.trim().isEmpty()) {
            Toast.makeText(this, "Start and end dates are required", Toast.LENGTH_SHORT).show();
            return false;
        }

        try {
            DateFormat df = new SimpleDateFormat("M/d/yy", Locale.US);
            if (df.parse(end).before(df.parse(start))) {
                Toast.makeText(this, "End date must be after start date", Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (ParseException ignored) {
        }
        return true;
    }

    private void refreshExcursions() {
        if (vacationID <= 0) {
            excursionAdapter.setmExcursions(new ArrayList<>());
            return;
        }

        vacationRepository.excursionsForVacationAsync(vacationID, list -> {
            if (list == null) list = new ArrayList<>();
            excursionAdapter.setmExcursions(list);
        });
    }


    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong("vacationId", currentVacationId);
        outState.putString("saved_name",  textOrNull(editName));
        outState.putString("saved_hotel", textOrNull(editHotel));
        outState.putString("saved_start", textOrNull(editStartDate));
        outState.putString("saved_end",   textOrNull(editEndDate));
    }

    private static String textOrNull(EditText et) {
        return et != null && et.getText() != null ? et.getText().toString() : null;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_details);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        vacationRepository = new VacationRepository(getApplication());

        currentVacationId = getIntent().getLongExtra("vacationId", -1L);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        if (savedInstanceState != null) {
            long restored = savedInstanceState.getLong("vacationId", -1L);
            if (restored > 0) {
                currentVacationId = restored;
                vacationID = (int) restored;
            }
        }
        editName = findViewById(R.id.titletext);
        editHotel = findViewById(R.id.hoteltext);
        editStartDate = findViewById(R.id.starttext);
        editEndDate = findViewById(R.id.endtext);



        FloatingActionButton fab = findViewById(R.id.floatingActionButton);

        if (savedInstanceState != null) {
            String sn = savedInstanceState.getString("saved_name");
            String sh = savedInstanceState.getString("saved_hotel");
            String ss = savedInstanceState.getString("saved_start");
            String se = savedInstanceState.getString("saved_end");
            if (sn != null) editName.setText(sn);
            if (sh != null) editHotel.setText(sh);
            if (ss != null) editStartDate.setText(ss);
            if (se != null) editEndDate.setText(se);
        }

        Intent intent = getIntent();
        currentVacationId = intent.getLongExtra("vacationId", -1L);

        // fallback logic
        if (currentVacationId <= 0) {
            long fallbackLong = intent.getLongExtra("vacationID", -1L);
            if (fallbackLong > 0) currentVacationId = fallbackLong;
        }
        if (currentVacationId <= 0) {
            int fallbackInt = intent.getIntExtra("vacationID", -1);
            if (fallbackInt > 0) currentVacationId = fallbackInt;
        }
        if (currentVacationId <= 0) {
            int legacyId = intent.getIntExtra("id", -1);
            if (legacyId > 0) currentVacationId = legacyId;
        }
        // also adding int mirror as additional fallback
        vacationID = (currentVacationId > 0) ? (int) currentVacationId : -1;

        name = intent.getStringExtra("vacationName");
        if (name == null) name = intent.getStringExtra("name");
        hotel = intent.getStringExtra("hotel");
        startDate = intent.getStringExtra("startDate");
        endDate = intent.getStringExtra("endDate");

        if (name != null) editName.setText(name);
        if (hotel != null) editHotel.setText(hotel);
        if (startDate != null) editStartDate.setText(startDate);
        if (endDate != null) editEndDate.setText(endDate);

        if (isEmpty(editName))      { String n = intent.getStringExtra("vacationName"); if (n == null) n = intent.getStringExtra("name"); if (n != null) editName.setText(n); }
        if (isEmpty(editHotel))     { String h = intent.getStringExtra("hotel"); if (h != null) editHotel.setText(h); }
        if (isEmpty(editStartDate)) { String s = intent.getStringExtra("startDate"); if (s != null) editStartDate.setText(s); }
        if (isEmpty(editEndDate))   { String e = intent.getStringExtra("endDate");  if (e != null) editEndDate.setText(e); }

        excursionRv = findViewById(R.id.excursionrecyclerview);
        excursionAdapter = new ExcursionAdapter(this);
        excursionRv.setAdapter(excursionAdapter);
        excursionRv.setLayoutManager(new LinearLayoutManager(this));

        editStartDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(
                    VacationDetails.this,
                    (view, y, m, d) -> editStartDate.setText(String.format(Locale.US, "%02d/%02d/%04d", m + 1, d, y)),
                    c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        editEndDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(
                    VacationDetails.this,
                    (view, y, m, d) -> editEndDate.setText(String.format(Locale.US, "%02d/%02d/%04d", m + 1, d, y)),
                    c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        vacationRepository.excursionsForVacationAsync(vacationID, excursionAdapter::setmExcursions);

        fab.setOnClickListener(v -> {
            if (vacationID > 0 || currentVacationId > 0) {
                launchExcursion();
                return;
            }
            String name  = editName.getText().toString().trim();
            String hotel = editHotel.getText().toString().trim();
            String start = editStartDate.getText().toString().trim();
            String end   = editEndDate.getText().toString().trim();

            if (name.isEmpty() || start.isEmpty() || end.isEmpty()) {
                Toast.makeText(this, "Enter name, start, and end date first", Toast.LENGTH_SHORT).show();
                return;
            }

            Vacation fresh = new Vacation(0, name, hotel, start, end, region);
            vacationRepository.insertVacationReturningIdAsync(fresh, newId -> {
                currentVacationId = newId;
                vacationID = newId.intValue();

                getIntent().putExtra("vacationId", newId);
                getIntent().putExtra("vacationID", vacationID);

                launchExcursion();
            });
        });
        Button btnLodging = findViewById(R.id.btnLodging);
        if (btnLodging != null) {
            btnLodging.setEnabled(true);
            btnLodging.setOnClickListener(v -> {
                long idForNav = (currentVacationId > 0) ? currentVacationId : vacationID;
                if (idForNav <= 0) {
                    Toast.makeText(this, "Please save the vacation first.", Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent i = new Intent(VacationDetails.this, LodgingListActivity.class);
                i.putExtra("vacationId", idForNav);
                startActivity(i);
            });
        } else {

            Toast.makeText(this, "Lodging button not found in layout.", Toast.LENGTH_SHORT).show();
        }
        Button btnTransport = findViewById(R.id.btnTransport);
        if (btnTransport != null) {
            btnTransport.setEnabled(true);
            btnTransport.setOnClickListener(v -> {
                long idForNav = (currentVacationId > 0) ? currentVacationId : vacationID;
                if (idForNav <= 0) {
                    Toast.makeText(this, "Please save the vacation first.", Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent i = new Intent(VacationDetails.this, TransportListActivity.class);
                i.putExtra("vacationId", idForNav);
                startActivity(i);
            });
        } else {
            Toast.makeText(this, "Transport button not found in layout.", Toast.LENGTH_SHORT).show();
        }
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vacationdetails, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        // sharing feature
        if (id == R.id.vacationsave) {

            String name = editName.getText().toString().trim();
            String hotel = editHotel.getText().toString().trim();
            String start = editStartDate.getText().toString().trim();
            String end = editEndDate.getText().toString().trim();

            if (name.isEmpty() || hotel.isEmpty() || start.isEmpty() || end.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_LONG).show();
                return true;
            }

            // date picker
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
            sdf.setLenient(false);
            try {
                Date startDate = sdf.parse(start);
                Date endDate = sdf.parse(end);
                if (startDate.after(endDate)) {
                    Toast.makeText(this, "End date must be after start date", Toast.LENGTH_LONG).show();
                    return true;
                }
            } catch (ParseException e) {
                Toast.makeText(this, "Dates must be in MM/DD/YYYY format", Toast.LENGTH_LONG).show();
                return true;
            }

            Vacation vacation = new Vacation(
                    vacationID,
                    name, hotel, start, end, region
            );

            if (vacationID <= 0) {
                Vacation fresh = new Vacation(
                        0,
                        name, hotel, start, end, region
                );
                vacationRepository.insertVacationReturningIdAsync(fresh, newId -> {
                    currentVacationId = newId;
                    vacationID = newId.intValue();
                    getIntent().putExtra("vacationId", newId);
                    getIntent().putExtra("vacationID", newId.intValue());
                    Toast.makeText(this, "Vacation saved", Toast.LENGTH_SHORT).show();
                    finish();
                });
            } else {
                vacationRepository.updateVacationAsync(vacation, () -> {
                    Toast.makeText(this, "Vacation updated", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
            return true;
        }

        //share function
        else if (id == R.id.vacationshare) {
            vacationRepository.excursionsForVacationAsync(vacationID, list -> {
                StringBuilder shareText = new StringBuilder();
                shareText.append("Vacation: ").append(editName.getText().toString()).append("\n");
                shareText.append("Hotel: ").append(editHotel.getText().toString()).append("\n");
                shareText.append("Start: ").append(editStartDate.getText().toString()).append("\n");
                shareText.append("End: ").append(editEndDate.getText().toString()).append("\n\n");
                shareText.append("Excursions:\n");
                if (list != null) {
                    for (Excursion e : list) {
                        if (e.getVacationID() == vacationID) {
                            shareText.append(" - ").append(e.getExcursionName())
                                    .append(" on ").append(e.getExcursionDate());
                            if (e.getNote() != null && !e.getNote().trim().isEmpty()) {
                                shareText.append(" — Note: ").append(e.getNote().trim());
                            }
                            shareText.append("\n");
                        }
                    }
                }
                Intent sendIntent = new Intent(Intent.ACTION_SEND);
                sendIntent.putExtra(Intent.EXTRA_TEXT, shareText.toString());
                sendIntent.setType("text/plain");
                startActivity(Intent.createChooser(sendIntent, null));
            });
            return true;
        }

        // notification
        else if (id == R.id.vacationnotify) {
            String name = editName.getText().toString().trim();
            String start = editStartDate.getText().toString().trim();
            String end = editEndDate.getText().toString().trim();

            if (name.isEmpty() || start.isEmpty() || end.isEmpty()) {
                Toast.makeText(this, "Enter name, start, and end date first", Toast.LENGTH_LONG).show();
                return true;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
            sdf.setLenient(false);
            try {
                Date startDate = sdf.parse(start);
                Date endDate = sdf.parse(end);

                scheduleNotification(startDate.getTime(), name + " starts today!");
                scheduleNotification(endDate.getTime(), name + " ends today!");

                Toast.makeText(this, "Notifications set!", Toast.LENGTH_LONG).show();
            } catch (ParseException e) {
                Toast.makeText(this, "Please enter valid start/end dates (MM/DD/YYYY)", Toast.LENGTH_LONG).show();
            }
            return true;
        }
        else if (id == R.id.vacationdelete) {
            vacationRepository.excursionsForVacationAsync(vacationID, list -> {
                int count = 0;
                if (list != null) {
                    for (Excursion ex : list) if (ex.getVacationID() == vacationID) count++;
                }
                if (count > 0) {
                    Toast.makeText(this, "Can't delete a vacation with excursions", Toast.LENGTH_LONG).show();
                    return;
                }
                vacationRepository.vacationByIdAsync(vacationID, v -> {
                    if (v == null) {
                        Toast.makeText(this, "Nothing to delete", Toast.LENGTH_LONG).show();
                        return;
                    }
                    vacationRepository.deleteVacationAsync(v, () -> {
                        Toast.makeText(this, v.getVacationName() + " was deleted", Toast.LENGTH_LONG).show();
                        finish();
                    });
                });
            });
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshExcursions();

        long idForLoad = (currentVacationId > 0) ? currentVacationId : vacationID;
        if (idForLoad > 0 &&
                (isEmpty(editName) || isEmpty(editHotel) || isEmpty(editStartDate) || isEmpty(editEndDate))) {

            vacationRepository.vacationByIdAsync((int) idForLoad, v -> {
                if (v != null) {
                    if (isEmpty(editName))      editName.setText(v.getVacationName());
                    if (isEmpty(editHotel))     editHotel.setText(v.getHotel());
                    if (isEmpty(editStartDate)) editStartDate.setText(v.getStartDate());
                    if (isEmpty(editEndDate))   editEndDate.setText(v.getEndDate());
                }
            });
        }
    }


    private static boolean isEmpty(EditText et) {
        return et.getText() == null || et.getText().toString().trim().isEmpty();
    }

    private void launchExcursion() {
        Intent add = new Intent(VacationDetails.this, ExcursionDetails.class);
        add.putExtra(ExcursionDetails.Keys.VACATION_ID, vacationID);
        add.putExtra("vacationId", currentVacationId);
        add.putExtra(ExcursionDetails.Keys.START_DATE, editStartDate.getText().toString());
        add.putExtra(ExcursionDetails.Keys.END_DATE,   editEndDate.getText().toString());
        startActivity(add);
    }

    private void scheduleNotification(long triggerTime, String message) {
        Intent intent = new Intent(this, MyReceiver.class);
        intent.putExtra("key", message);

        PendingIntent sender = PendingIntent.getBroadcast(
                this,
                new Random().nextInt(),
                intent,
                PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, sender);
    }


}