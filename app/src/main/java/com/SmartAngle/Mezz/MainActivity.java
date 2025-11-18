package com.SmartAngle.Mezz;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import java.util.Calendar;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editTextStartDate, inputAmount;
    private Spinner spinnerPeriod;
    private AppCompatButton btnCalculate, btnCopyDate, btnShareDate, btnResetDate;
    private CardView cardDatePlusResult;
    private TextView textDateResult;
    private String outputText = "";

    // Store selected date
    private int year, month, day;
    private boolean dateSelected = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextStartDate = findViewById(R.id.editTextStartDate);
        inputAmount = findViewById(R.id.inputAmount);
        spinnerPeriod = findViewById(R.id.spinnerPeriod);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopyDate = findViewById(R.id.btnCopyDate);
        btnShareDate = findViewById(R.id.btnShareDate);
        btnResetDate = findViewById(R.id.btnResetDate);
        cardDatePlusResult = findViewById(R.id.cardDatePlusResult);
        textDateResult = findViewById(R.id.textDateResult);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.dp_periods, android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPeriod.setAdapter(adapter);

        // Date Picker Dialog on EditText click
        editTextStartDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDatePicker();
            }
        });

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateEndDate();
            }
        });

        btnCopyDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyDateResult();
            }
        });

        btnShareDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareDateResult();
            }
        });

        btnResetDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetDateResult();
            }
        });
    }

    private void openDatePicker() {
        // Use today's date as default
        final Calendar cal = Calendar.getInstance();
        int cYear = cal.get(Calendar.YEAR);
        int cMonth = cal.get(Calendar.MONTH);
        int cDay = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(this, (view, yr, mth, dy) -> {
            year = yr;
            month = mth;
            day = dy;
            dateSelected = true;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            cal.set(yr, mth, dy);
            String selectedDate = sdf.format(cal.getTime());
            editTextStartDate.setText(selectedDate);
        }, cYear, cMonth, cDay);

        dialog.show();
    }

    private void calculateEndDate() {
        String numStr = inputAmount.getText().toString().trim();
        if (!dateSelected) {
            Toast.makeText(this, "Please select a Start Date.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (numStr.isEmpty()) {
            Toast.makeText(this, "Please enter a value.", Toast.LENGTH_SHORT).show();
            return;
        }

        int num = Integer.parseInt(numStr);
        if (num <= 0) {
            Toast.makeText(this, "Value must be positive.", Toast.LENGTH_SHORT).show();
            return;
        }

        Calendar cal = Calendar.getInstance();
        cal.set(year, month, day);

        String choice = spinnerPeriod.getSelectedItem().toString();
        switch (choice) {
            case "Days":
                cal.add(Calendar.DAY_OF_MONTH, num);
                break;
            case "Weeks":
                cal.add(Calendar.DAY_OF_MONTH, num * 7);
                break;
            case "Months":
                cal.add(Calendar.MONTH, num);
                break;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String resultDate = sdf.format(cal.getTime());

        outputText = "End Date: " + resultDate;
        textDateResult.setText(outputText);
        cardDatePlusResult.setVisibility(View.VISIBLE);
    }

    private void copyDateResult() {
        if (outputText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("DatePlus Result", outputText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show();
    }

    private void shareDateResult() {
        if (outputText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, outputText);
        startActivity(Intent.createChooser(shareIntent, "Share DatePlus Result"));
    }

    private void resetDateResult() {
        outputText = "";
        textDateResult.setText("End date will show here");
        cardDatePlusResult.setVisibility(View.GONE);
        editTextStartDate.setText("");
        inputAmount.setText("");
        spinnerPeriod.setSelection(0);
        dateSelected = false;
    }
}