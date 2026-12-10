package com.management.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.management.R;
import com.management.database.DatabaseHelper;

public class CustomizeTenantPricesActivity extends AppCompatActivity {

    private TextView tvName;
    private EditText etRent, etWater, etElec, etClean;
    private Button btnSave;
    private DatabaseHelper dbHelper;
    private int tenantId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customize_tenant_prices);

        tenantId = getIntent().getIntExtra("tenant_id", -1);
        String tenantName = getIntent().getStringExtra("tenant_name");

        dbHelper = new DatabaseHelper(this);
        tvName = findViewById(R.id.tv_tenant_name);
        etRent = findViewById(R.id.et_spec_rent);
        etWater = findViewById(R.id.et_spec_water);
        etElec = findViewById(R.id.et_spec_elec);
        etClean = findViewById(R.id.et_spec_clean);
        btnSave = findViewById(R.id.btn_save_special);

        tvName.setText("تخصيص أسعار: " + tenantName);

        // تحميل الأسعار الخاصة إن وجدت
        double[] special = dbHelper.getSpecialPrices(tenantId);
        if (special != null) {
            etRent.setText(String.valueOf((int) special[0]));
            etWater.setText(String.valueOf(special[1]));
            etElec.setText(String.valueOf((int) special[2]));
            etClean.setText(String.valueOf((int) special[3]));
        } else {
            // عرض الأسعار العامة كبداية
            double[] general = dbHelper.getGeneralPrices();
            etRent.setText(String.valueOf((int) general[0]));
            etWater.setText(String.valueOf(general[1]));
            etElec.setText(String.valueOf((int) general[2]));
            etClean.setText(String.valueOf((int) general[3]));
        }

        btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String rentStr = etRent.getText().toString().trim();
        String waterStr = etWater.getText().toString().trim();
        String elecStr = etElec.getText().toString().trim();
        String cleanStr = etClean.getText().toString().trim();

        if (rentStr.isEmpty() || waterStr.isEmpty() || elecStr.isEmpty() || cleanStr.isEmpty()) {
            Toast.makeText(this, "املأ جميع الحقول", Toast.LENGTH_SHORT).show();
            return;
        }

        double rent = Double.parseDouble(rentStr);
        double water = Double.parseDouble(waterStr);
        double elec = Double.parseDouble(elecStr);
        double clean = Double.parseDouble(cleanStr);

        dbHelper.setSpecialPrices(tenantId, rent, water, elec, clean);
        Toast.makeText(this, "تم حفظ الأسعار الخاصة", Toast.LENGTH_SHORT).show();
        finish();
    }
}