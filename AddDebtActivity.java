package com.management.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.management.R;
import com.management.database.DatabaseHelper;

import java.util.Calendar;

public class AddDebtActivity extends AppCompatActivity {

    private TextView etYear, etMonth;
    private com.google.android.material.textfield.TextInputEditText etAmount, etDescription;
    private Button btnSave;
    private DatabaseHelper dbHelper;
    private int tenantId;
    private int selectedMonth = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_add_debt);

            findViewById(R.id.toolbar).setOnClickListener(v -> finish());

            tenantId = getIntent().getIntExtra("tenant_id", -1);
            String tenantName = getIntent().getStringExtra("tenant_name");

            if (tenantId == -1) {
                Toast.makeText(this, "خطأ: لم يتم تحديد المستأجر", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            dbHelper = new DatabaseHelper(this);

            TextView etTenantName = findViewById(R.id.et_tenant_name);
            if (etTenantName != null) {
                etTenantName.setText(tenantName);
            } else {
                Toast.makeText(this, "خطأ في تحميل الواجهة", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            etYear = findViewById(R.id.et_year);
            etMonth = findViewById(R.id.et_month);
            etAmount = findViewById(R.id.et_amount);
            etDescription = findViewById(R.id.et_description);
            btnSave = findViewById(R.id.btn_save);

            if (etYear == null || etMonth == null || etAmount == null || btnSave == null) {
                Toast.makeText(this, "خطأ في تحميل عناصر الواجهة", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            // تعيين السنة والشهر الحاليين
            Calendar cal = Calendar.getInstance();
            int currentYear = cal.get(Calendar.YEAR);
            int currentMonth = cal.get(Calendar.MONTH) + 1; // 1-12
            etYear.setText(String.valueOf(currentYear));
            selectedMonth = currentMonth;
            updateMonthDisplay();

            // مستمعي النقر
            etYear.setOnClickListener(v -> showYearPicker());
            etMonth.setOnClickListener(v -> showMonthPicker());

            btnSave.setOnClickListener(v -> saveDebt());

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "خطأ في فتح النشاط: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void updateMonthDisplay() {
        String[] monthNames = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};
        if (etMonth != null) {
            etMonth.setText(monthNames[selectedMonth - 1]);
        }
    }

    private void showYearPicker() {
        try {
            int currentYear = Integer.parseInt(etYear.getText().toString());
            DatePickerDialog datePicker = new DatePickerDialog(this,
                    (view, year, monthOfYear, dayOfMonth) -> {
                        etYear.setText(String.valueOf(year));
                    }, currentYear, 0, 1);
            datePicker.show();
        } catch (Exception e) {
            Toast.makeText(this, "خطأ في اختيار السنة", Toast.LENGTH_SHORT).show();
        }
    }

    private void showMonthPicker() {
        try {
            String[] monthNames = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                    "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("اختر الشهر");
            builder.setItems(monthNames, (dialog, which) -> {
                selectedMonth = which + 1;
                updateMonthDisplay();
            });
            builder.show();
        } catch (Exception e) {
            Toast.makeText(this, "خطأ في اختيار الشهر", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveDebt() {
        try {
            String yearStr = etYear.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();

            if (yearStr.isEmpty()) {
                Toast.makeText(this, "الرجاء تحديد السنة", Toast.LENGTH_SHORT).show();
                return;
            }
            if (amountStr.isEmpty()) {
                Toast.makeText(this, "الرجاء إدخال المبلغ", Toast.LENGTH_SHORT).show();
                return;
            }

            int year = Integer.parseInt(yearStr);
            int amount = Integer.parseInt(amountStr);
            String desc = etDescription.getText().toString().trim();

            long id = dbHelper.addManualDebt(tenantId, year, selectedMonth, amount, desc);
            if (id != -1) {
                Toast.makeText(this, "تمت الإضافة بنجاح", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "فشل في إضافة المتأخرات", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "الرجاء إدخال أرقام صحيحة", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "خطأ غير متوقع: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}