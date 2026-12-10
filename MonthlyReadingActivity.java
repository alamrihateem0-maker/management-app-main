package com.management.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.management.R;
import com.management.database.DatabaseHelper;
import com.management.models.MonthlyReading;
import com.management.models.Tenant;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class MonthlyReadingActivity extends AppCompatActivity {

    private TextView tvHeader;
    private EditText etElecPrev, etElecCurr, etWaterPrev, etWaterCurr, etNotes;
    private Button btnSave;
    private DatabaseHelper dbHelper;

    private int tenantId, year, month;
    private String tenantName;
    private MonthlyReading existingReading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_monthly_reading);

        // زر الرجوع
        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        tenantId = getIntent().getIntExtra("tenant_id", -1);
        tenantName = getIntent().getStringExtra("tenant_name");
        year = getIntent().getIntExtra("year", 0);
        month = getIntent().getIntExtra("month", 0);

        if (tenantId == -1 || year == 0 || month == 0) {
            Toast.makeText(this, "بيانات غير صحيحة", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);

        tvHeader = findViewById(R.id.tv_reading_header);
        etElecPrev = findViewById(R.id.et_elec_prev);
        etElecCurr = findViewById(R.id.et_elec_curr);
        etWaterPrev = findViewById(R.id.et_water_prev);
        etWaterCurr = findViewById(R.id.et_water_curr);
        etNotes = findViewById(R.id.et_notes);
        btnSave = findViewById(R.id.btn_save_reading);

        String[] monthNames = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};
        tvHeader.setText(tenantName + " - " + monthNames[month-1] + " " + year);

        existingReading = dbHelper.getMonthlyReading(tenantId, year, month);
        if (existingReading != null) {
            etElecPrev.setText(String.valueOf(existingReading.getElecPrev()));
            etElecCurr.setText(String.valueOf(existingReading.getElecCurr()));
            etWaterPrev.setText(String.valueOf(existingReading.getWaterPrev()));
            etWaterCurr.setText(String.valueOf(existingReading.getWaterCurr()));
            etNotes.setText(existingReading.getNotes());
            btnSave.setText("تحديث القراءة");
        } else {
            fillPreviousReading();
        }

        btnSave.setOnClickListener(v -> saveReading());
    }

    private void fillPreviousReading() {
        List<MonthlyReading> allReadings = dbHelper.getAllReadingsForTenant(tenantId);
        if (!allReadings.isEmpty()) {
            MonthlyReading last = allReadings.get(0);
            etElecPrev.setText(String.valueOf(last.getElecCurr()));
            etWaterPrev.setText(String.valueOf(last.getWaterCurr()));
        } else {
            etElecPrev.setText("");
            etWaterPrev.setText("");
        }
    }

    private void saveReading() {
        String elecPrevStr = etElecPrev.getText().toString().trim();
        String elecCurrStr = etElecCurr.getText().toString().trim();
        String waterPrevStr = etWaterPrev.getText().toString().trim();
        String waterCurrStr = etWaterCurr.getText().toString().trim();

        if (elecPrevStr.isEmpty() || elecCurrStr.isEmpty() || waterPrevStr.isEmpty() || waterCurrStr.isEmpty()) {
            Toast.makeText(this, "الرجاء ملء جميع قراءات العدادات", Toast.LENGTH_SHORT).show();
            return;
        }

        int elecPrev = Integer.parseInt(elecPrevStr);
        int elecCurr = Integer.parseInt(elecCurrStr);
        int waterPrev = Integer.parseInt(waterPrevStr);
        int waterCurr = Integer.parseInt(waterCurrStr);
        String notes = etNotes.getText().toString().trim();

        if (elecCurr < elecPrev || waterCurr < waterPrev) {
            Toast.makeText(this, "القراءة الحالية لا يمكن أن تكون أقل من السابقة", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success;
        if (existingReading != null) {
            dbHelper.updateMonthlyReading(existingReading.getId(), elecPrev, elecCurr, waterPrev, waterCurr, 0, notes);
            Toast.makeText(this, "تم تحديث القراءة", Toast.LENGTH_SHORT).show();
            success = true;
        } else {
            long id = dbHelper.addMonthlyReading(tenantId, year, month, elecPrev, elecCurr, waterPrev, waterCurr, 0, notes);
            if (id != -1) {
                Toast.makeText(this, "تم حفظ القراءة", Toast.LENGTH_SHORT).show();
                success = true;
            } else {
                Toast.makeText(this, "خطأ في الحفظ", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // ===================== إرسال رسالة واتساب =====================
        if (success) {
            sendWhatsAppMessage(elecPrev, elecCurr, waterPrev, waterCurr);
        }

        finish();
    }

    // ===================== دالة إرسال واتساب =====================
    private void sendWhatsAppMessage(int elecPrev, int elecCurr, int waterPrev, int waterCurr) {
        // جلب رقم المستأجر من قاعدة البيانات
        Tenant tenant = null;
        for (Tenant t : dbHelper.getAllTenants()) {
            if (t.getId() == tenantId) {
                tenant = t;
                break;
            }
        }
        if (tenant == null || tenant.getPhone() == null || tenant.getPhone().isEmpty()) {
            Toast.makeText(this, "رقم المستأجر غير متوفر لإرسال واتساب", Toast.LENGTH_SHORT).show();
            return;
        }

        // تنظيف رقم الهاتف (إزالة المسافات والأقواس)
        String phone = tenant.getPhone().replaceAll("[^0-9]", "");
        if (!phone.startsWith("967") && !phone.startsWith("0")) {
            phone = "967" + phone; // إضافة مفتاح اليمن إن لم يكن موجوداً
        }
        if (phone.startsWith("0")) {
            phone = phone.substring(1);
        }

        // جلب الأسعار الفعلية
        double rentPrice = dbHelper.getEffectiveRentPrice(tenantId);
        double cleanPrice = dbHelper.getEffectiveCleanPrice(tenantId);
        double waterRate = dbHelper.getEffectiveWaterRate(tenantId);
        double elecRate = dbHelper.getEffectiveElecRate(tenantId);

        // حساب الاستهلاك
        int elecConsumption = elecCurr - elecPrev;
        int waterConsumption = waterCurr - waterPrev;

        // حساب التكاليف
        double waterCost = waterConsumption * waterRate;
        double elecCost = elecConsumption * elecRate;
        double totalMonth = rentPrice + cleanPrice + waterCost + elecCost;

        // المدفوع لهذا الشهر (إذا وجد)
        int paid = dbHelper.getTotalPaidForTenantMonth(tenantId, year, month);

        // المتأخرات السابقة (شاملة اليدوية)
        double previousDebt = dbHelper.getTotalDebtForTenantExcludingMonth(tenantId, year, month);

        // المتبقي
        double remaining = totalMonth - paid + previousDebt;

        NumberFormat nf = NumberFormat.getInstance();
        String[] monthNames = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};

        // بناء الرسالة
        StringBuilder message = new StringBuilder();
        message.append("📋 *تقرير قراءات الشهر*\n");
        message.append("----------------------------\n");
        message.append("👤 المستأجر: ").append(tenant.getName()).append("\n");
        message.append("🏠 شقة رقم: ").append(tenant.getTenantNumber()).append("\n");
        message.append("📅 الشهر: ").append(monthNames[month-1]).append(" ").append(year).append("\n");
        message.append("----------------------------\n");
        message.append("⚡ الكهرباء:\n");
        message.append("   السابق: ").append(elecPrev).append("\n");
        message.append("   الحالي: ").append(elecCurr).append("\n");
        message.append("   الاستهلاك: ").append(elecConsumption).append(" كيلو\n");
        
        message.append("💧 الماء:\n");
        message.append("   السابق: ").append(waterPrev).append("\n");
        message.append("   الحالي: ").append(waterCurr).append("\n");
        message.append("   الاستهلاك: ").append(waterConsumption).append(" لتر\n");
        
        
        // فتح واتساب
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://api.whatsapp.com/send?phone=" + phone + "&text=" + Uri.encode(message.toString())));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "لم يتم العثور على تطبيق واتساب. تأكد من تثبيته.", Toast.LENGTH_LONG).show();
        }
    }
}