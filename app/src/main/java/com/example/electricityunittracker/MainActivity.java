package com.example.electricityunittracker;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    EditText etPreviousReading;
    EditText etCurrentReading;
    EditText etRate;
    EditText etFixedCharges;

    Button btnCalculate;
    Button btnSave;

    TextView tvUnits;
    TextView tvEnergyCharges;
    TextView tvFixedCharges;
    TextView tvTotalBill;
    TextView tvHistory;

    DatabaseHelper databaseHelper;

    double previousReading;
    double currentReading;
    double rate;
    double fixedCharges;
    double units;
    double energyCharges;
    double totalBill;

    boolean calculationDone = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        etPreviousReading = findViewById(R.id.etPreviousReading);
        etCurrentReading = findViewById(R.id.etCurrentReading);
        etRate = findViewById(R.id.etRate);
        etFixedCharges = findViewById(R.id.etFixedCharges);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);

        tvUnits = findViewById(R.id.tvUnits);
        tvEnergyCharges = findViewById(R.id.tvEnergyCharges);
        tvFixedCharges = findViewById(R.id.tvFixedCharges);
        tvTotalBill = findViewById(R.id.tvTotalBill);
        tvHistory = findViewById(R.id.tvHistory);

        databaseHelper = new DatabaseHelper(this);

        loadHistory();
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                calculateBill();
            }
        });
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveBill();
            }
        });
    }

    private void saveBill() {
        if (!calculateBill()) {
            return;
        }

        String date = new SimpleDateFormat(
                "dd-MM-yyyy",
                Locale.getDefault()
        ).format(new Date());

        boolean result = databaseHelper.saveBill(
                date,
                previousReading,
                currentReading,
                units,
                rate,
                fixedCharges,
                totalBill
        );

        if (result) {

            Toast.makeText(
                    this,
                    "Electricity Bill Saved Successfully!",
                    Toast.LENGTH_LONG
            ).show();

            loadHistory();

        } else {

            Toast.makeText(
                    this,
                    "Unable To Save Bill",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private boolean calculateBill() {
        String previousText =
                etPreviousReading.getText().toString().trim();

        String currentText =
                etCurrentReading.getText().toString().trim();

        String rateText =
                etRate.getText().toString().trim();

        String fixedText =
                etFixedCharges.getText().toString().trim();

        if (previousText.isEmpty()) {

            etPreviousReading.setError("Enter Previous Reading");
            return false;
        }

        if (currentText.isEmpty()) {

            etCurrentReading.setError("Enter Current Reading");
            return false;
        }

        if (rateText.isEmpty()) {

            etRate.setError("Enter Rate Per Unit");
            return false;
        }

        if (fixedText.isEmpty()) {
            fixedText = "0";
        }

        try {

            previousReading = Double.parseDouble(previousText);

            currentReading = Double.parseDouble(currentText);

            rate = Double.parseDouble(rateText);

            fixedCharges = Double.parseDouble(fixedText);

            if (previousReading < 0 ||
                    currentReading < 0 ||
                    rate < 0 ||
                    fixedCharges < 0) {

                Toast.makeText(
                        this,
                        "Values Cannot Be Negative",
                        Toast.LENGTH_SHORT
                ).show();

                return false;
            }

            if (currentReading < previousReading) {

                etCurrentReading.setError(
                        "Current Reading Must Be Greater"
                );

                return false;
            }

            // Calculate Units

            units = currentReading - previousReading;

            // Calculate Energy Charges

            energyCharges = units * rate;

            // Calculate Total Bill

            totalBill = energyCharges + fixedCharges;

            // Display Result

            tvUnits.setText(
                    "Units Consumed: " +
                            String.format(Locale.getDefault(), "%.2f", units)
            );

            tvEnergyCharges.setText(
                    "Energy Charges: ₹" +
                            String.format(Locale.getDefault(), "%.2f", energyCharges)
            );

            tvFixedCharges.setText(
                    "Fixed Charges: ₹" +
                            String.format(Locale.getDefault(), "%.2f", fixedCharges)
            );

            tvTotalBill.setText(
                    "Total Bill: ₹" +
                            String.format(Locale.getDefault(), "%.2f", totalBill)
            );

            calculationDone = true;

            return true;

        } catch (NumberFormatException e) {

            Toast.makeText(
                    this,
                    "Please Enter Valid Numbers",
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }

    }

    private void loadHistory() {
        ArrayList<String> history =
                databaseHelper.getBillHistory();

        StringBuilder builder = new StringBuilder();

        if (history.isEmpty()) {

            builder.append("No Bill History Available");

        } else {

            for (String item : history) {

                builder.append(item);
                builder.append("\n");
                builder.append("--------------------------");
                builder.append("\n\n");
            }
        }

        tvHistory.setText(builder.toString());
    }
}