package com.management.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.management.R;
import com.management.database.DatabaseHelper;

public class GeneralPricesActivity extends AppCompatActivity {

    private EditText etRent, etWater, etElec, etClean;
    private Button btnSave;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_general_prices);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);
        etRent = findViewById(R.id.et_gen_rent);
        etWater = findViewById(R.id.et_gen_water);
        etElec = findViewById(R.id.et_gen_elec);
        etClean = findViewById(R.id.et_gen_clean);
        btnSave = findViewById(R.id.btn_save_general);

        double[] current = dbHelper.getGeneralPrices();
        etRent.setText(String.valueOf((int) current[0]));
        etWater.setText(String.valueOf(current[1]));
        etElec.setText(String.valueOf((int) current[2]));
        etClean.setText(String.valueOf((int) current[3]));

        btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String rentStr = etRent.getText().toString().trim();
        String waterStr = etWater.getText().toString().trim();
        String elecStr = etElec.getText().toString().trim();
        String cleanStr = etClean.getText().toString().trim();

        if (rentStr.isEmpty() || waterStr.isEmpty() || elecStr.isEmpty() || cleanStr.isEmpty()) {
            Toast.makeText(this, "الرجاء ملء جميع الحقول", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int rent = Integer.parseInt(rentStr);
            double water = Double.parseDouble(waterStr);
            int elec = Integer.parseInt(elecStr);
            int clean = Integer.parseInt(cleanStr);

            dbHelper.updateGeneralPrices(rent, water, elec, clean);
            Toast.makeText(this, "تم حفظ الأسعار العامة", Toast.LENGTH_SHORT).show();
            finish();
        } catch (NumberFormatException e) {
            Toast.makeText(this, "الرجاء إدخال أرقام صحيحة (يمكن استخدام الفاصلة العشرية للماء)", Toast.LENGTH_LONG).show();
        }
    }
}