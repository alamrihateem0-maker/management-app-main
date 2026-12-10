package com.management.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.management.R;
import com.management.database.DatabaseHelper;

import java.util.Calendar;

public class AddExpenseActivity extends AppCompatActivity {

    private EditText etDescription, etAmount, etNotes;
    private Spinner spinnerMonth, spinnerYear;
    private Button btnSave;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);

        etDescription = findViewById(R.id.et_description);
        etAmount = findViewById(R.id.et_amount);
        spinnerMonth = findViewById(R.id.spinner_month);
        spinnerYear = findViewById(R.id.spinner_year);
        etNotes = findViewById(R.id.et_notes);
        btnSave = findViewById(R.id.btn_save);

        // إعداد السنوات
        Integer[] years = {2026, 2027, 2028, 2029, 2030};
        ArrayAdapter<Integer> yearAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, years);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerYear.setAdapter(yearAdapter);

        // إعداد الشهور
        String[] months = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, months);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        Calendar cal = Calendar.getInstance();
        int currentYear = cal.get(Calendar.YEAR);
        int currentMonth = cal.get(Calendar.MONTH);
        for (int i = 0; i < years.length; i++) {
            if (years[i] == currentYear) spinnerYear.setSelection(i);
        }
        spinnerMonth.setSelection(currentMonth);

        btnSave.setOnClickListener(v -> saveExpense());
    }

    private void saveExpense() {
        String desc = etDescription.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        int year = (int) spinnerYear.getSelectedItem();
        int month = spinnerMonth.getSelectedItemPosition() + 1;
        String notes = etNotes.getText().toString().trim();

        if (desc.isEmpty() || amountStr.isEmpty()) {
            Toast.makeText(this, "املأ الوصف والمبلغ", Toast.LENGTH_SHORT).show();
            return;
        }

        int amount = Integer.parseInt(amountStr);

        long id = dbHelper.addExpense(amount, desc, year, month, notes);
        if (id != -1) {
            Toast.makeText(this, "تمت الإضافة", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "فشل الإضافة", Toast.LENGTH_SHORT).show();
        }
    }
}