package com.management.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.management.R;
import com.management.database.DatabaseHelper;
import java.util.Calendar;

public class AddTenantActivity extends AppCompatActivity {

    private EditText etName, etPhone, etTenantNumber, etWhatsapp, etStartDate;
    private Button btnSave;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_tenant);

        // زر العودة
        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);

        etName = findViewById(R.id.et_name);
        etPhone = findViewById(R.id.et_phone);
        etTenantNumber = findViewById(R.id.et_tenant_number);
        etWhatsapp = findViewById(R.id.et_whatsapp);
        etStartDate = findViewById(R.id.et_start_date);
        btnSave = findViewById(R.id.btn_save_tenant);

        // إضافة مستمع النقر لحقل التاريخ
        etStartDate.setOnClickListener(v -> showDatePickerDialog());

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTenant();
            }
        });
    }

    private void showDatePickerDialog() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog datePicker = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    String date = year + "-" + (month + 1) + "-" + dayOfMonth;
                    etStartDate.setText(date);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH));
        datePicker.show();
    }

    private void saveTenant() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String tenantNumber = etTenantNumber.getText().toString().trim();
        String whatsapp = etWhatsapp.getText().toString().trim();
        String startDate = etStartDate.getText().toString().trim();

        if (name.isEmpty() || tenantNumber.isEmpty()) {
            Toast.makeText(this, "الرجاء ملء الاسم ورقم الشقة", Toast.LENGTH_SHORT).show();
            return;
        }

        // الأسعار ستؤخذ من الإعدادات العامة، لذا نمرر 0 مؤقتاً
        long id = dbHelper.addTenant(name, phone, tenantNumber, 0, 0, whatsapp, startDate);
        if (id != -1) {
            Toast.makeText(this, "تم حفظ المستأجر بنجاح", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "حدث خطأ أثناء الحفظ", Toast.LENGTH_SHORT).show();
        }
    }
}