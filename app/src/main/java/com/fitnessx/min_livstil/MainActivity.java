package com.fitnessx.min_livstil;

import android.app.TimePickerDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    EditText inputTime1, inputTime2;
    Button btnCalculate, btnReset, btnCopy, btnShare;
    TextView textResult;

    // Store picked times in 24-hour format for calculation
    int hour1 = -1, min1 = -1, sec1 = 0;
    int hour2 = -1, min2 = -1, sec2 = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputTime1 = findViewById(R.id.inputTime1);
        inputTime2 = findViewById(R.id.inputTime2);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnReset = findViewById(R.id.btnReset);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        textResult = findViewById(R.id.textResult);

        inputTime1.setInputType(InputType.TYPE_NULL);
        inputTime2.setInputType(InputType.TYPE_NULL);

        inputTime1.setOnClickListener(v -> showTimePicker(inputTime1, true));
        inputTime2.setOnClickListener(v -> showTimePicker(inputTime2, false));

        btnCalculate.setOnClickListener(v -> calculateDifference());
        btnReset.setOnClickListener(v -> resetAll());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
    }

    private void showTimePicker(EditText editText, boolean isFirst) {
        int hour = 12, minute = 0;
        if (isFirst && hour1 >= 0) {
            hour = hour1;
            minute = min1;
        } else if (!isFirst && hour2 >= 0) {
            hour = hour2;
            minute = min2;
        }

        TimePickerDialog picker = new TimePickerDialog(this, (view, h, m) -> {
            int pickedHour = h;
            int pickedMinute = m;
            String amPm;
            int displayHour;

            if (pickedHour == 0) {
                displayHour = 12;
                amPm = "AM";
            } else if (pickedHour < 12) {
                displayHour = pickedHour;
                amPm = "AM";
            } else if (pickedHour == 12) {
                displayHour = 12;
                amPm = "PM";
            } else {
                displayHour = pickedHour - 12;
                amPm = "PM";
            }

            // Show as 12-hour format in EditText
            String timeString = String.format(Locale.US, "%02d:%02d:00 %s", displayHour, pickedMinute, amPm);
            editText.setText(timeString);

            // Store as 24-hour format for calculation
            if (isFirst) {
                hour1 = pickedHour;
                min1 = pickedMinute;
                sec1 = 0;
            } else {
                hour2 = pickedHour;
                min2 = pickedMinute;
                sec2 = 0;
            }

        }, hour, minute, false); // false for 12-hour format

        picker.show();
    }

    private void calculateDifference() {
        if (hour1 < 0 || hour2 < 0) {
            Toast.makeText(this, "Please select both times.", Toast.LENGTH_SHORT).show();
            return;
        }

        int time1Sec = hour1 * 3600 + min1 * 60 + sec1;
        int time2Sec = hour2 * 3600 + min2 * 60 + sec2;

        int diff = Math.abs(time2Sec - time1Sec);
        int hours = diff / 3600;
        int mins = (diff % 3600) / 60;
        int secs = diff % 60;

        String result = String.format(
                "Gap: %d hour%s, %d min%s, %d sec%s",
                hours, hours == 1 ? "" : "s",
                mins, mins == 1 ? "" : "s",
                secs, secs == 1 ? "" : "s"
        );

        textResult.setText(result);

        // Show the share/copy buttons
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void resetAll() {
        inputTime1.setText("");
        inputTime2.setText("");
        hour1 = min1 = hour2 = min2 = -1;
        sec1 = sec2 = 0;
        textResult.setText("");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }

    private void copyResult() {
        String result = textResult.getText().toString();
        if (!result.isEmpty()) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("TimeGap Result", result);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Result copied to clipboard!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Nothing to copy!", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareResult() {
        String result = textResult.getText().toString();
        if (!result.isEmpty()) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, result);
            startActivity(Intent.createChooser(shareIntent, "Share Time Gap Result"));
        } else {
            Toast.makeText(this, "Nothing to share!", Toast.LENGTH_SHORT).show();
        }
    }
}