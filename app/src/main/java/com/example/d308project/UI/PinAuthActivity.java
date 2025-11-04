package com.example.d308project.UI;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.d308project.R;

public class PinAuthActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "PinPrefs";
    private static final String PREF_PIN = "userPin";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String savedPin = prefs.getString(PREF_PIN, null);

        if (savedPin == null) {
            showCreatePinDialog(prefs);
        } else {
            showEnterPinDialog(savedPin);
        }
    }

    private void showCreatePinDialog(SharedPreferences prefs) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Create a PIN");

        LayoutInflater inflater = getLayoutInflater();
        final android.view.View dialogView = inflater.inflate(R.layout.dialog_pin_input, null);
        builder.setView(dialogView);

        final EditText pinInput = dialogView.findViewById(R.id.pinInput);
        TextView prompt = dialogView.findViewById(R.id.pinPrompt);
        prompt.setText("Create a 4 digit PIN");

        builder.setCancelable(false);
        builder.setPositiveButton("Set PIN", (dialog, which) -> {
            String pin = pinInput.getText().toString().trim();
            if (pin.length() != 4) {
                Toast.makeText(this, "PIN must be 4 digits", Toast.LENGTH_LONG).show();
                showCreatePinDialog(prefs);
            } else {
                prefs.edit().putString(PREF_PIN, pin).apply();
                Toast.makeText(this, "PIN created successfully", Toast.LENGTH_SHORT).show();
                openMainActivity();
            }
        });

        builder.show();
    }

    private void showEnterPinDialog(String savedPin) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter PIN");

        LayoutInflater inflater = getLayoutInflater();
        final android.view.View dialogView = inflater.inflate(R.layout.dialog_pin_input, null);
        builder.setView(dialogView);

        final EditText pinInput = dialogView.findViewById(R.id.pinInput);
        TextView prompt = dialogView.findViewById(R.id.pinPrompt);
        prompt.setText("Enter your 4 digit PIN");

        builder.setCancelable(false);
        builder.setPositiveButton("Unlock", (dialog, which) -> {
            String enteredPin = pinInput.getText().toString().trim();
            if (enteredPin.equals(savedPin)) {
                openMainActivity();
            } else {
                Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show();
                showEnterPinDialog(savedPin);
            }
        });

        builder.show();
    }

    private void openMainActivity() {
        Intent intent = new Intent(PinAuthActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
