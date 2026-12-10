package com.management.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.management.R;
import com.management.database.DatabaseHelper;
import com.management.models.Tenant;
import java.util.Calendar;
import java.util.List;

public class ChooseTenantPaymentActivity extends AppCompatActivity {

    private Spinner spinnerTenant, spinnerYear, spinnerMonth;
    private Button btnNext;
    private DatabaseHelper dbHelper;
    private List<Tenant> tenants;
    private int selectedTenantId = -1;
    private int selectedYear, selectedMonth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choose_tenant_payment);

        // زر العودة
        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);
        spinnerTenant = findViewById(R.id.spinner_tenant);
        spinnerYear = findViewById(R.id.spinner_year);
        spinnerMonth = findViewById(R.id.spinner_month);
        btnNext = findViewById(R.id.btn_next);

        // تحميل المستأجرين
        tenants = dbHelper.getAllTenants();
        String[] tenantNames = new String[tenants.size() + 1];
        tenantNames[0] = "-- اختر مستأجر --";
        for (int i = 0; i < tenants.size(); i++) {
            tenantNames[i + 1] = tenants.get(i).getName() + " - شقة " + tenants.get(i).getTenantNumber();
        }
        ArrayAdapter<String> tenantAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, tenantNames);
        tenantAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTenant.setAdapter(tenantAdapter);
        spinnerTenant.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    selectedTenantId = -1;
                } else {
                    selectedTenantId = tenants.get(position - 1).getId();
                }
                checkSelection();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });

        // سنوات
        Integer[] years = {2026, 2027, 2028, 2029, 2030};
        ArrayAdapter<Integer> yearAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, years);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerYear.setAdapter(yearAdapter);

        // شهور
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

        btnNext.setOnClickListener(v -> {
            if (selectedTenantId == -1) {
                Toast.makeText(this, "اختر مستأجر أولاً", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(ChooseTenantPaymentActivity.this, AddPaymentActivity.class);
            intent.putExtra("tenant_id", selectedTenantId);
            intent.putExtra("tenant_name", getTenantName(selectedTenantId));
            intent.putExtra("year", selectedYear);
            intent.putExtra("month", selectedMonth);
            startActivity(intent);
        });
    }

    private String getTenantName(int id) {
        for (Tenant t : tenants) {
            if (t.getId() == id) return t.getName();
        }
        return "";
    }

    private void checkSelection() {
        btnNext.setEnabled(selectedTenantId != -1 && selectedYear != 0 && selectedMonth != 0);
    }
}