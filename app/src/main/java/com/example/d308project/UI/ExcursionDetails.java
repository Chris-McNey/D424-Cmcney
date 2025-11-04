package com.example.d308project.UI;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.d308project.R;
import com.example.d308project.database.Repository;
import com.example.d308project.entities.Excursion;
import com.example.d308project.entities.Vacation;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

//Separate UI activities allow independent testing to facilitate scalability
public class ExcursionDetails extends AppCompatActivity {

    private EditText editTitle;
    private Button editExcursionDate;
    private int excursionID;
    private int vacationID;
    private Repository repository;
    private Calendar myCalendarDate = Calendar.getInstance();
    private DatePickerDialog.OnDateSetListener excursionDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_excursion_details);

        repository = new Repository(getApplication());
        editTitle = findViewById(R.id.excursionTitle);
        editExcursionDate = findViewById(R.id.excursionDate);

        excursionID = getIntent().getIntExtra("id", -1);
        vacationID = getIntent().getIntExtra("vacationID", -1);
        String title = getIntent().getStringExtra("title");
        editTitle.setText(title);

        excursionDate = (view, year, month, dayOfMonth) -> {
            myCalendarDate.set(Calendar.YEAR, year);
            myCalendarDate.set(Calendar.MONTH, month);
            myCalendarDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateLabel();
        };

        editExcursionDate.setOnClickListener(v -> new DatePickerDialog(
                ExcursionDetails.this,
                excursionDate,
                myCalendarDate.get(Calendar.YEAR),
                myCalendarDate.get(Calendar.MONTH),
                myCalendarDate.get(Calendar.DAY_OF_MONTH)
        ).show());
    }

    private void updateLabel() {
        String myFormat = "MM/dd/yy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        editExcursionDate.setText(sdf.format(myCalendarDate.getTime()));
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_excursion_details, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }

        if (item.getItemId() == R.id.excursionSave) {
            saveExcursion();
            return true;
        }

        if (item.getItemId() == R.id.excursionDelete) {
            deleteExcursion();
            return true;
        }

        if (item.getItemId() == R.id.excursionAlert) {
            setExcursionAlert();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void saveExcursion() {
        String excursionTitle = editTitle.getText().toString();
        String excursionDateString = editExcursionDate.getText().toString();
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.US);

        List<Vacation> vacations = repository.getAllVacations();
        Vacation associatedVacation = null;
        for (Vacation vac : vacations) {
            if (vac.getVacationId() == vacationID) {
                associatedVacation = vac;
                break;
            }
        }

        if (associatedVacation == null) {
            Toast.makeText(this, "Associated vacation not found", Toast.LENGTH_LONG).show();
            return;
        }

        try {
            Date excursionDateCheck = sdf.parse(excursionDateString);
            Date startDate = sdf.parse(associatedVacation.getStartDate());
            Date endDate = sdf.parse(associatedVacation.getEndDate());

            if (excursionDateCheck.before(startDate) || excursionDateCheck.after(endDate)) {
                //Date Validation
                Toast.makeText(this, "Excursion Date must be within the Vacation's Start and End dates", Toast.LENGTH_LONG).show();
                return;
            }

            Excursion excursion;
            if (excursionID == -1) {
                int newID = repository.getAllExcursions().isEmpty() ? 1 :
                        repository.getAllExcursions().get(repository.getAllExcursions().size() - 1).getExcursionID() + 1;
                excursion = new Excursion(newID, excursionTitle, vacationID, excursionDateString);
                repository.insert(excursion);
            } else {
                excursion = new Excursion(excursionID, excursionTitle, vacationID, excursionDateString);
                repository.update(excursion);
            }
            finish();

        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private void deleteExcursion() {
        Excursion currentExcursion = null;
        for (Excursion excursion : repository.getAllExcursions()) {
            if (excursion.getExcursionID() == excursionID) {
                currentExcursion = excursion;
                break;
            }
        }
        if (currentExcursion != null) {
            repository.delete(currentExcursion);
            Toast.makeText(this, currentExcursion.getExcursionTitle() + " was deleted", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void setExcursionAlert() {
        String dateFromScreen = editExcursionDate.getText().toString();
        String alert = "Excursion " + editTitle.getText().toString() + " is today";
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.US);
        try {
            Date myDate = sdf.parse(dateFromScreen);
            long trigger = myDate.getTime();

            Intent intent = new Intent(ExcursionDetails.this, MyReceiver.class);
            intent.putExtra("key", alert);

            PendingIntent sender = PendingIntent.getBroadcast(
                    ExcursionDetails.this,
                    ++MainActivity.numAlert,
                    intent,
                    PendingIntent.FLAG_IMMUTABLE
            );

            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            alarmManager.set(AlarmManager.RTC_WAKEUP, trigger, sender);

        } catch (ParseException e) {
            e.printStackTrace();
        }
    }
}
