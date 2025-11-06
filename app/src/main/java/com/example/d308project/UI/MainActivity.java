package com.example.d308project.UI;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.d308project.R;

//example of inheritance
//Clear progression of layouts (Main page, vacation list, excursion list) for user-friendly GUI
public class MainActivity extends AppCompatActivity {

    public static int numAlert = 0;
    private static final String PREFS_NAME = "pin_prefs";
    private static final String PIN_KEY = "user_pin";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String savedPin = prefs.getString(PIN_KEY, null);

        if (savedPin == null) {
            showPinSetupDialog();
        } else {
            launchApp();
        }
    }

    private void showPinSetupDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Set a PIN");
        builder.setMessage("Please create a 4-digit PIN to secure your app.");
        builder.setCancelable(false);
        builder.setPositiveButton("Set PIN", (dialog, which) -> {
            Intent intent = new Intent(MainActivity.this, PinAuthActivity.class);
            intent.putExtra("setup", true);
            startActivity(intent);
            finish();
        });
        builder.show();
    }

    private void launchApp() {
        setContentView(R.layout.activity_main);

        Button button = findViewById(R.id.button);
        button.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, VacationList.class);
            startActivity(intent);
        });
    }
}
