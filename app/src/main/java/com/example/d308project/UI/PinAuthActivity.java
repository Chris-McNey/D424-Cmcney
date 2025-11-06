package com.example.d308project.UI;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.d308project.R;

public class PinAuthActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "pin_prefs";
    private static final String PIN_KEY = "user_pin";
    private boolean isSetupMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String savedPin = prefs.getString(PIN_KEY, null);
        if (savedPin == null) {
            showPinSetupDialog();
        } else {
            showPinVerificationDialog();
        }
    }

    private void showPinSetupDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Create PIN");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        EditText pinInput = new EditText(this);
        pinInput.setHint("Enter 4 digit PIN");
        pinInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        layout.addView(pinInput);

        EditText pinConfirm = new EditText(this);
        pinConfirm.setHint("Confirm PIN");
        pinConfirm.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        layout.addView(pinConfirm);

        builder.setView(layout);

        builder.setCancelable(false);
        builder.setPositiveButton("Save", (dialog, which) -> {
            String pin = pinInput.getText().toString().trim();
            String confirm = pinConfirm.getText().toString().trim();

            if (pin.length() != 4 || !pin.equals(confirm)) {
                Toast.makeText(this, "PINs must match and be 4 digits", Toast.LENGTH_LONG).show();
                showPinSetupDialog();
            } else {
                SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                prefs.edit().putString(PIN_KEY, pin).apply();
                Toast.makeText(this, "PIN saved successfully", Toast.LENGTH_SHORT).show();
                launchMain();
            }
        });

        builder.show();
    }

    private void showPinVerificationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter PIN");

        EditText pinInput = new EditText(this);
        pinInput.setHint("4 digit PIN");
        pinInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        builder.setView(pinInput);

        builder.setCancelable(false);
        builder.setPositiveButton("Verify", (dialog, which) -> {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String savedPin = prefs.getString(PIN_KEY, null);
            String enteredPin = pinInput.getText().toString().trim();

            if (savedPin != null && savedPin.equals(enteredPin)) {
                launchMain();
            } else {
                Toast.makeText(this, "Incorrect PIN. Try again.", Toast.LENGTH_SHORT).show();
                showPinVerificationDialog();
            }
        });

        builder.show();
    }

    private void launchMain() {
        Intent intent = new Intent(PinAuthActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
