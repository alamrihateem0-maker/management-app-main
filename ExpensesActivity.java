package com.management.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.management.R;
import com.management.database.DatabaseHelper;
import com.management.models.Expense;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ExpensesActivity extends AppCompatActivity {

    private Spinner spinnerMonth, spinnerYear;
    private TextView tvMonthlyTotal;
    private ListView listView;
    private FloatingActionButton fabAdd;
    private DatabaseHelper dbHelper;
    private List<Expense> expenses;
    private SimpleAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_expenses);

            findViewById(R.id.toolbar).setOnClickListener(v -> finish());

            dbHelper = new DatabaseHelper(this);

            spinnerMonth = findViewById(R.id.spinner_month);
            spinnerYear = findViewById(R.id.spinner_year);
            tvMonthlyTotal = findViewById(R.id.tv_monthly_total);
            listView = findViewById(R.id.list_expenses);
            fabAdd = findViewById(R.id.fab_add_expense);

            if (spinnerMonth == null || spinnerYear == null) {
                Toast.makeText(this, "خطأ في تحميل الواجهة", Toast.LENGTH_LONG).show();
                finish();
                return;
            }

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
                if (years[i] == currentYear) {
                    spinnerYear.setSelection(i);
                    break;
                }
            }
            spinnerMonth.setSelection(currentMonth);

            spinnerYear.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    updateData();
                }
                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });

            spinnerMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    updateData();
                }
                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });

            fabAdd.setOnClickListener(v ->
                    startActivity(new Intent(ExpensesActivity.this, AddExpenseActivity.class))
            );

            updateData();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "خطأ في فتح المصروفات: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void updateData() {
        try {
            int year = (int) spinnerYear.getSelectedItem();
            int month = spinnerMonth.getSelectedItemPosition() + 1;

            List<Expense> allExpenses = dbHelper.getAllExpenses();
            List<Map<String, String>> displayList = new ArrayList<>();
            int totalExpenses = 0;
            NumberFormat nf = NumberFormat.getInstance();

            for (Expense e : allExpenses) {
                if (e.getYear() == year && e.getMonth() == month) {
                    totalExpenses += e.getValue();
                    Map<String, String> item = new HashMap<>();
                    item.put("value", nf.format(e.getValue()) + " ريال");
                    item.put("description", e.getDescription());
                    item.put("date", e.getYear() + "-" + e.getMonth());
                    displayList.add(item);
                }
            }

            tvMonthlyTotal.setText(nf.format(totalExpenses) + " ريال");

            String[] from = {"value", "description", "date"};
            int[] to = {R.id.tv_expense_value, R.id.tv_expense_description, R.id.tv_expense_date};
            adapter = new SimpleAdapter(this, displayList, R.layout.item_expense, from, to);
            listView.setAdapter(adapter);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "خطأ في تحديث البيانات: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateData();
    }
}