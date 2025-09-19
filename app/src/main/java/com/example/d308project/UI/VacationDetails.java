package com.example.d308project.UI;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.d308project.R;
import com.example.d308project.database.Repository;
import com.example.d308project.entities.Excursion;
import com.example.d308project.entities.Vacation;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class VacationDetails extends AppCompatActivity {

    private EditText editTitle;
    private EditText editHotel;
    private TextView editStartDate;
    private TextView editEndDate;

    private Repository repository;
    private Vacation currentVacation;
    private int vacationID = -1;

    private final Calendar myCalendarStart = Calendar.getInstance();
    private final Calendar myCalendarEnd = Calendar.getInstance();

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
        String title = getIntent().getStringExtra("title");
        String hotel = getIntent().getStringExtra("hotel");

        if (title != null) editTitle.setText(title);
        if (hotel != null) editHotel.setText(hotel);

        setupDatePicker();

    }

    private void setupDatePicker() {
        String myFormat = "MM/dd/yy";
        final SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);

        DatePickerDialog.OnDateSetListener startDateListener = (view, year, month, dayOfMonth) -> {
            myCalendarStart.set(year, month, dayOfMonth);
            editStartDate.setText(sdf.format(myCalendarStart.getTime()));
        };

        DatePickerDialog.OnDateSetListener endDateListener = (view, year, month, dayOfMonth) -> {
            myCalendarEnd.set(year, month, dayOfMonth);
            editEndDate.setText(sdf.format(myCalendarEnd.getTime()));
        };

        editStartDate.setOnClickListener(v -> new DatePickerDialog(VacationDetails.this, startDateListener,
                myCalendarStart.get(Calendar.YEAR), myCalendarStart.get(Calendar.MONTH), myCalendarStart.get(Calendar.DAY_OF_MONTH)).show());

        editEndDate.setOnClickListener(v -> new DatePickerDialog(VacationDetails.this, endDateListener,
                myCalendarEnd.get(Calendar.YEAR), myCalendarEnd.get(Calendar.MONTH), myCalendarEnd.get(Calendar.DAY_OF_MONTH)).show());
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

        if (id == R.id.vacationsave) {
            saveVacation(startDateString, endDateString);
            return true;
        }

        if (id == R.id.vacationdelete) {
            deleteVacation();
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
}
