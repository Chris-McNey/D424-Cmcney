package com.example.d308project.UI;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.d308project.R;
import com.example.d308project.database.Repository;
import com.example.d308project.entities.Excursion;
import com.example.d308project.entities.Vacation;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class VacationDetails extends AppCompatActivity {

    private String title;
    private String hotel;
    private int vacationID;

    private EditText editTitle;
    private EditText editHotel;
    private TextView editStartDate;
    private TextView editEndDate;
    private Repository repository;
    private Vacation currentVacation;
    private int numExcursions;

    private final Calendar myCalendarStart = Calendar.getInstance();
    private final Calendar myCalendarEnd = Calendar.getInstance();

    private final List<Excursion> filteredExcursions = new ArrayList<>();

    DatePickerDialog.OnDateSetListener startDate;
    DatePickerDialog.OnDateSetListener endDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_details);

        repository = new Repository(getApplication());

        editTitle = findViewById(R.id.titletext);
        editHotel = findViewById(R.id.hoteltext);
        editStartDate = findViewById(R.id.startDate);
        editEndDate = findViewById(R.id.endDate);

        vacationID = getIntent().getIntExtra("id", -1);
        title = getIntent().getStringExtra("title");
        hotel = getIntent().getStringExtra("hotel");

        if (title != null) editTitle.setText(title);
        if (hotel != null) editHotel.setText(hotel);

        setupDatePicker();

        FloatingActionButton fab = findViewById(R.id.floatingActionButton2);
        fab.setOnClickListener(view -> {
            Intent intent = new Intent(VacationDetails.this, ExcursionDetails.class);
            intent.putExtra("vacationID", vacationID);
            startActivity(intent);
        });

        RecyclerView recyclerView = findViewById(R.id.excursionrecyclerview);
        final ExcursionAdapter excursionAdapter = new ExcursionAdapter(this);
        recyclerView.setAdapter(excursionAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        for (Excursion e : repository.getAllExcursions()) {
            if (e.getVacationID() == vacationID) filteredExcursions.add(e);
        }

        excursionAdapter.setExcursions(filteredExcursions);
    }

    private void setupDatePicker() {
        String myFormat = "MM/dd/yy";
        final SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);

        startDate = (view, year, month, dayOfMonth) -> {
            myCalendarStart.set(year, month, dayOfMonth);
            updateLabelStart();
        };

        endDate = (view, year, month, dayOfMonth) -> {
            myCalendarEnd.set(year, month, dayOfMonth);
            updateLabelEnd();
        };

        editStartDate.setOnClickListener(v -> new DatePickerDialog(VacationDetails.this, startDate,
                myCalendarStart.get(Calendar.YEAR), myCalendarStart.get(Calendar.MONTH),
                myCalendarStart.get(Calendar.DAY_OF_MONTH)).show());

        editEndDate.setOnClickListener(v -> new DatePickerDialog(VacationDetails.this, endDate,
                myCalendarEnd.get(Calendar.YEAR), myCalendarEnd.get(Calendar.MONTH),
                myCalendarEnd.get(Calendar.DAY_OF_MONTH)).show());
    }

    private void updateLabelStart() {
        String myFormat = "MM/dd/yy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        editStartDate.setText(sdf.format(myCalendarStart.getTime()));
    }

    private void updateLabelEnd() {
        String myFormat = "MM/dd/yy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        editEndDate.setText(sdf.format(myCalendarEnd.getTime()));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vacationdetails, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            finish();
            return true;
        }

        String myFormat = "MM/dd/yy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        String startDateString = editStartDate.getText().toString();
        String endDateString = editEndDate.getText().toString();

        if (id == R.id.vacationSave) {
            saveVacation(startDateString, endDateString);
            return true;
        }

        if (id == R.id.vacationDelete) {
            deleteVacation();
            return true;
        }

        if (id == R.id.alertStart) {
            String alert = "Vacation " + title + " is starting";
            alertPicker(startDateString, alert);
            return true;
        }

        if (id == R.id.alertEnd) {
            String alert = "Vacation " + title + " is ending";
            alertPicker(endDateString, alert);
            return true;
        }

        if (id == R.id.alertFull) {
            String alert = "Vacation " + title + " is starting";
            alertPicker(startDateString, alert);
            alert = "Vacation " + title + " is ending";
            alertPicker(endDateString, alert);
            return true;
        }

        if (id == R.id.share) {
            shareVacationDetails();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void saveVacation(String startDateString, String endDateString) {
        Vacation vacation;
        String title = editTitle.getText().toString();
        String hotel = editHotel.getText().toString();

        if (vacationID == -1) {
            List<Vacation> vacations = repository.getAllVacations();
            vacationID = vacations.isEmpty() ? 1 : vacations.get(vacations.size() - 1).getVacationId() + 1;
            vacation = new Vacation(vacationID, title, hotel, startDateString, endDateString);
            repository.insert(vacation);
        } else {
            vacation = new Vacation(vacationID, title, hotel, startDateString, endDateString);
            repository.update(vacation);
        }

        finish();
    }

    private void deleteVacation() {
        List<Vacation> vacations = repository.getAllVacations();
        currentVacation = null;

        for (Vacation vac : vacations) {
            if (vac.getVacationId() == vacationID) {
                currentVacation = vac;
                break;
            }
        }

        if (currentVacation == null) return;

        int numExcursions = 0;
        List<Excursion> excursions = repository.getAllExcursions();

        for (Excursion excursion : excursions) {
            if (excursion.getVacationID() == vacationID) {
                numExcursions++;
            }
        }

        if (numExcursions == 0) {
            repository.delete(currentVacation);
            Toast.makeText(this, currentVacation.getVacationTitle() + " was deleted", Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, "Can't delete a vacation with excursions", Toast.LENGTH_LONG).show();
        }
    }

    private void alertPicker(String dateFromScreen, String alert) {
        String myFormat = "MM/dd/yy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        Date myDate = null;

        try {
            myDate = sdf.parse(dateFromScreen);
        } catch (ParseException e) {
            e.printStackTrace();
        }

        assert myDate != null;
        long trigger = myDate.getTime();
        Intent intent = new Intent(VacationDetails.this, MyReceiver.class);
        intent.putExtra("key", alert);
        PendingIntent sender = PendingIntent.getBroadcast(
                VacationDetails.this,
                ++MainActivity.numAlert,
                intent,
                PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        alarmManager.set(AlarmManager.RTC_WAKEUP, trigger, sender);
    }

    private void shareVacationDetails() {
        Intent sentIntent = new Intent();
        sentIntent.setAction(Intent.ACTION_SEND);
        sentIntent.putExtra(Intent.EXTRA_TITLE, "Vacation Shared");

        String shareData = "Vacation title: " + editTitle.getText().toString() + "\n" +
                "Hotel name: " + editHotel.getText().toString() + "\n" +
                "Start date: " + editStartDate.getText().toString() + "\n" +
                "End date: " + editEndDate.getText().toString() + "\n";

        sentIntent.putExtra(Intent.EXTRA_TEXT, shareData);
        sentIntent.setType("text/plain");
        startActivity(Intent.createChooser(sentIntent, "Share via"));
    }
}
