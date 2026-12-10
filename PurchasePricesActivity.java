package com.management.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.management.R;
import com.management.database.DatabaseHelper;

public class PurchasePricesActivity extends AppCompatActivity {

    private EditText etWaterPrice, etElecPrice;
    private Button btnSave;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_purchase_prices);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);
        etWaterPrice = findViewById(R.id.et_water_price);
        etElecPrice = findViewById(R.id.et_elec_price);
        btnSave = findViewById(R.id.btn_save);

        double[] prices = dbHelper.getLatestPurchasePrices();
        etWaterPrice.setText(String.valueOf(prices[0]));
        etElecPrice.setText(String.valueOf((int) prices[1]));

        btnSave.setOnClickListener(v -> {
            String waterStr = etWaterPrice.getText().toString().trim();
            String elecStr = etElecPrice.getText().toString().trim();

            if (waterStr.isEmpty() || elecStr.isEmpty()) {
                Toast.makeText(this, "الرجاء إدخال الأسعار", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double waterPrice = Double.parseDouble(waterStr);
                double elecPrice = Double.parseDouble(elecStr);
                dbHelper.updatePurchasePrices(waterPrice, elecPrice, "");
                Toast.makeText(this, "تم حفظ الأسعار", Toast.LENGTH_SHORT).show();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "الرجاء إدخال أرقام صحيحة", Toast.LENGTH_SHORT).show();
            }
        });
    }
}