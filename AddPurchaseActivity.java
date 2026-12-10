package com.management.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.management.R;
import com.management.database.DatabaseHelper;

import java.text.NumberFormat;
import java.util.Calendar;

public class AddPurchaseActivity extends AppCompatActivity {

    private RadioGroup radioGroupType;
    private RadioButton radioWater, radioElec;
    private EditText etQuantity;
    private TextView tvUnitPrice, tvTotal;
    private Spinner spinnerMonth, spinnerYear;
    private EditText etNotes;
    private Button btnSave;
    private DatabaseHelper dbHelper;

    private String selectedType = "water";
    private int unitPrice = 0;
    private NumberFormat nf = NumberFormat.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_purchase);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);

        radioGroupType = findViewById(R.id.radio_group_type);
        radioWater = findViewById(R.id.radio_water);
        radioElec = findViewById(R.id.radio_elec);
        etQuantity = findViewById(R.id.et_quantity);
        tvUnitPrice = findViewById(R.id.tv_unit_price);
        tvTotal = findViewById(R.id.tv_total);
        spinnerMonth = findViewById(R.id.spinner_month);
        spinnerYear = findViewById(R.id.spinner_year);
        etNotes = findViewById(R.id.et_notes);
        btnSave = findViewById(R.id.btn_save);

        Integer[] years = {2026, 2027, 2028, 2029, 2030};
        ArrayAdapter<Integer> yearAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, years);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerYear.setAdapter(yearAdapter);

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

        double[] prices = dbHelper.getLatestPurchasePrices();

        radioGroupType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radio_water) {
                selectedType = "water";
                unitPrice = (int) prices[0];
                tvUnitPrice.setText(nf.format(unitPrice) + " ريال");
            } else if (checkedId == R.id.radio_elec) {
                selectedType = "elec";
                unitPrice = (int) prices[1];
                tvUnitPrice.setText(nf.format(unitPrice) + " ريال");
            }
            updateTotal();
        });

        etQuantity.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) updateTotal();
        });

        radioWater.setChecked(true);
        unitPrice = (int) prices[0];
        tvUnitPrice.setText(nf.format(unitPrice) + " ريال");

        btnSave.setOnClickListener(v -> savePurchase());
    }

    private void updateTotal() {
        String qStr = etQuantity.getText().toString().trim();
        if (!qStr.isEmpty()) {
            int quantity = Integer.parseInt(qStr);
            int total = quantity * unitPrice;
            tvTotal.setText(nf.format(total) + " ريال");
        } else {
            tvTotal.setText("0 ريال");
        }
    }

    private void savePurchase() {
        String qStr = etQuantity.getText().toString().trim();
        int year = (int) spinnerYear.getSelectedItem();
        int month = spinnerMonth.getSelectedItemPosition() + 1;
        String notes = etNotes.getText().toString().trim();

        if (qStr.isEmpty()) {
            Toast.makeText(this, "الرجاء إدخال الكمية", Toast.LENGTH_SHORT).show();
            return;
        }
        int quantity = Integer.parseInt(qStr);
        int total = quantity * unitPrice;

        long id = dbHelper.addPurchase(selectedType, quantity, unitPrice, total, year, month, notes);
        if (id != -1) {
            Toast.makeText(this, "تمت الإضافة بنجاح", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "فشل في الإضافة", Toast.LENGTH_SHORT).show();
        }
    }
}