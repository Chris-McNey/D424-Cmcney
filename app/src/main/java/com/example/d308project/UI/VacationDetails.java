package com.example.d308project.UI;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.SearchView;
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

//Separate UI activities allow independent testing to facilitate scalability
public class VacationDetails extends AppCompatActivity {

    private EditText editTitle, editHotel;
    private TextView editStartDate, editEndDate;
    private Repository repository;
    private int vacationID;
    private final Calendar myCalendarStart = Calendar.getInstance();
    private final Calendar myCalendarEnd = Calendar.getInstance();
    private final List<Excursion> filteredExcursions = new ArrayList<>();
    private DatePickerDialog.OnDateSetListener startDateListener, endDateListener;
    private ExcursionAdapter excursionAdapter;
    private RecyclerView recyclerView;
    private SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_details);

        repository = new Repository(getApplication());
        editTitle = findViewById(R.id.titletext);
        editHotel = findViewById(R.id.hoteltext);
        editStartDate = findViewById(R.id.startDate);
        editEndDate = findViewById(R.id.endDate);
        searchView = findViewById(R.id.searchExcursion);

        vacationID = getIntent().getIntExtra("id", -1);
        String title = getIntent().getStringExtra("title");
        String hotel = getIntent().getStringExtra("hotel");
        String start = getIntent().getStringExtra("startdate");
        String end = getIntent().getStringExtra("enddate");

        if (title != null) editTitle.setText(title);
        if (hotel != null) editHotel.setText(hotel);
        if (start != null) editStartDate.setText(start);
        if (end != null) editEndDate.setText(end);

        setupDatePicker();

        FloatingActionButton fab = findViewById(R.id.floatingActionButton2);
        fab.setOnClickListener(view -> {
            Intent intent = new Intent(VacationDetails.this, ExcursionDetails.class);
            intent.putExtra("vacationID", vacationID);
            startActivity(intent);
        });

        recyclerView = findViewById(R.id.excursionrecyclerview);
        excursionAdapter = new ExcursionAdapter(this);
        recyclerView.setAdapter(excursionAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadExcursions();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterExcursions(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterExcursions(newText);
                return true;
            }
        });
    }

    private void setupDatePicker() {
        String myFormat = "MM/dd/yy";
        startDateListener = (view, year, month, dayOfMonth) -> {
            myCalendarStart.set(year, month, dayOfMonth);
            editStartDate.setText(new SimpleDateFormat(myFormat, Locale.US).format(myCalendarStart.getTime()));
        };
        endDateListener = (view, year, month, dayOfMonth) -> {
            myCalendarEnd.set(year, month, dayOfMonth);
            editEndDate.setText(new SimpleDateFormat(myFormat, Locale.US).format(myCalendarEnd.getTime()));
        };
        editStartDate.setOnClickListener(v -> new DatePickerDialog(this, startDateListener,
                myCalendarStart.get(Calendar.YEAR),
                myCalendarStart.get(Calendar.MONTH),
                myCalendarStart.get(Calendar.DAY_OF_MONTH)).show());
        editEndDate.setOnClickListener(v -> new DatePickerDialog(this, endDateListener,
                myCalendarEnd.get(Calendar.YEAR),
                myCalendarEnd.get(Calendar.MONTH),
                myCalendarEnd.get(Calendar.DAY_OF_MONTH)).show());
    }

    private void loadExcursions() {
        filteredExcursions.clear();
        for (Excursion e : repository.getAllExcursions()) {
            if (e.getVacationID() == vacationID) filteredExcursions.add(e);
        }
        excursionAdapter.setExcursions(filteredExcursions);
    }

    private void filterExcursions(String query) {
        List<Excursion> filteredList = new ArrayList<>();
        for (Excursion e : repository.getAllExcursions()) {
            if (e.getVacationID() == vacationID &&
                    (e.getExcursionTitle().toLowerCase().contains(query.toLowerCase()) ||
                            e.getExcursionDate().toLowerCase().contains(query.toLowerCase()))) {
                filteredList.add(e);
            }
        }
        excursionAdapter.setExcursions(filteredList);
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vacation_details, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        int id = item.getItemId();
        String startDateString = editStartDate.getText().toString();
        String endDateString = editEndDate.getText().toString();

        if (id == R.id.vacationSave) {
            saveVacation(startDateString, endDateString);
            return true;
        } else if (id == R.id.vacationDelete) {
            deleteVacation();
            return true;
        } else if (id == R.id.alertStart) {
            setAlert(startDateString, "Vacation " + editTitle.getText() + " is starting");
            return true;
        } else if (id == R.id.alertEnd) {
            setAlert(endDateString, "Vacation " + editTitle.getText() + " is ending");
            return true;
        } else if (id == R.id.alertFull) {
            setAlert(startDateString, "Vacation " + editTitle.getText() + " is starting");
            setAlert(endDateString, "Vacation " + editTitle.getText() + " is ending");
            return true;
        } else if (id == R.id.share) {
            shareVacationDetails();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void saveVacation(String startDateString, String endDateString) {
        String title = editTitle.getText().toString().trim();
        String hotel = editHotel.getText().toString().trim();

        if (title.isEmpty() || hotel.isEmpty() || startDateString.isEmpty() || endDateString.isEmpty()) {
            //Field Validation
            //Field Validations make it so users cannot make incorrect inputs for a user-friendly GUI
            Toast.makeText(this, "All fields must be filled", Toast.LENGTH_LONG).show();
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.US);
        try {
            Date start = sdf.parse(startDateString);
            Date end = sdf.parse(endDateString);
            if (start.after(end)) {
                //Date Validation
                Toast.makeText(this, "End date must be after start date", Toast.LENGTH_LONG).show();
                return;
            }
        } catch (ParseException e) {
            Toast.makeText(this, "Invalid date format", Toast.LENGTH_LONG).show();
            return;
        }

        Vacation vacation;
        if (vacationID == -1) {
            List<Vacation> vacations = repository.getAllVacations();
            vacationID = vacations.isEmpty() ? 1 : vacations.get(vacations.size() - 1).getVacationId() + 1;
            vacation = new Vacation(vacationID, title, hotel, startDateString, endDateString);
            //add data to database
            repository.insert(vacation);
        } else {
            vacation = new Vacation(vacationID, title, hotel, startDateString, endDateString);
            //modify data in database
            repository.update(vacation);
        }

        finish();
    }

    private void deleteVacation() {
        Vacation currentVacation = null;
        for (Vacation vac : repository.getAllVacations()) {
            if (vac.getVacationId() == vacationID) currentVacation = vac;
        }
        if (currentVacation == null) return;

        for (Excursion e : repository.getAllExcursions()) {
            if (e.getVacationID() == vacationID) {
                //Delete Validation
                Toast.makeText(this, "Cannot delete a vacation with excursions", Toast.LENGTH_LONG).show();
                return;
            }
        }

        //delete data from database
        repository.delete(currentVacation);
        Toast.makeText(this, currentVacation.getVacationTitle() + " was deleted", Toast.LENGTH_LONG).show();
        finish();
    }

    private void setAlert(String dateString, String message) {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.US);
        try {
            Date date = sdf.parse(dateString);
            if (date.before(new Date())) {
                //Date Validation
                Toast.makeText(this, "Alert date must be in the future", Toast.LENGTH_LONG).show();
                return;
            }

            Intent intent = new Intent(this, MyReceiver.class);
            intent.putExtra("key", message);
            PendingIntent sender = PendingIntent.getBroadcast(this, ++MainActivity.numAlert, intent, PendingIntent.FLAG_IMMUTABLE);
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null) alarmManager.set(AlarmManager.RTC_WAKEUP, date.getTime(), sender);

        } catch (ParseException ignored) {}
    }

    private void shareVacationDetails() {
        StringBuilder shareData = new StringBuilder();
        shareData.append("Vacation title: ").append(editTitle.getText()).append("\n");
        shareData.append("Hotel: ").append(editHotel.getText()).append("\n");
        shareData.append("Start date: ").append(editStartDate.getText()).append("\n");
        shareData.append("End date: ").append(editEndDate.getText()).append("\n");

        if (!filteredExcursions.isEmpty()) {
            shareData.append("Excursions:\n");
            for (Excursion e : filteredExcursions) {
                shareData.append("• ").append(e.getExcursionTitle())
                        .append(" on ").append(e.getExcursionDate()).append("\n");
            }
        }

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, shareData.toString());
        startActivity(Intent.createChooser(intent, "Share via"));
    }
}
