package com.management.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.management.R;
import com.management.database.DatabaseHelper;
import com.management.models.Tenant;
import java.util.Calendar;
import java.util.List;

public class ChooseYearMonthExportActivity extends AppCompatActivity {

    private TextView tvTenantName, tvTenantDetails;
    private Spinner spinnerYear, spinnerMonth;
    private Button btnGenerate;
    private DatabaseHelper dbHelper;
    private int tenantId;
    private String tenantName;
    private int selectedYear, selectedMonth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choose_year_month_export);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        tenantId = getIntent().getIntExtra("tenant_id", -1);
        tenantName = getIntent().getStringExtra("tenant_name");

        dbHelper = new DatabaseHelper(this);

        tvTenantName = findViewById(R.id.tv_tenant_name);
        tvTenantDetails = findViewById(R.id.tv_tenant_details);
        spinnerYear = findViewById(R.id.spinner_year_export);
        spinnerMonth = findViewById(R.id.spinner_month_export);
        btnGenerate = findViewById(R.id.btn_generate_pdf);

        // عرض معلومات المستأجر
        Tenant tenant = null;
        List<Tenant> tenants = dbHelper.getAllTenants();
        for (Tenant t : tenants) {
            if (t.getId() == tenantId) {
                tenant = t;
                break;
            }
        }
        if (tenant != null) {
            tvTenantName.setText(tenant.getName());
            tvTenantDetails.setText("شقة " + tenant.getTenantNumber() + " | هاتف: " + tenant.getPhone());
        } else {
            tvTenantName.setText(tenantName);
            tvTenantDetails.setText("");
        }

        // إعداد السنوات (2026-2030)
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

        // تعيين السنة والشهر الحاليين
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
                selectedYear = (int) parent.getItemAtPosition(position);
                checkSelection();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });

        spinnerMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedMonth = position + 1;
                checkSelection();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });

        btnGenerate.setOnClickListener(v -> {
            if (!dbHelper.isReadingExists(tenantId, selectedYear, selectedMonth)) {
                Toast.makeText(this, "لا توجد قراءات لهذا الشهر", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(ChooseYearMonthExportActivity.this, PdfExportActivity.class);
            intent.putExtra("tenant_id", tenantId);
            intent.putExtra("year", selectedYear);
            intent.putExtra("month", selectedMonth);
            startActivity(intent);
        });
    }

    private void checkSelection() {
        btnGenerate.setEnabled(selectedYear != 0 && selectedMonth != 0);
    }
}