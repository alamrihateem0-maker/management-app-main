package com.management.activities;

import android.app.DatePickerDialog;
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
import com.management.models.Payment;
import com.management.models.Tenant;

import java.text.NumberFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddPaymentActivity extends AppCompatActivity {

    private TextView tvInfo;
    private EditText etAmount, etDate, etNotes;
    private Button btnSave;
    private DatabaseHelper dbHelper;

    private int tenantId, year, month;
    private String tenantName;
    private Payment existingPayment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_payment);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        tenantId = getIntent().getIntExtra("tenant_id", -1);
        tenantName = getIntent().getStringExtra("tenant_name");
        year = getIntent().getIntExtra("year", 2026);
        month = getIntent().getIntExtra("month", 1);

        dbHelper = new DatabaseHelper(this);
        tvInfo = findViewById(R.id.tv_info);
        etAmount = findViewById(R.id.et_amount);
        etDate = findViewById(R.id.et_date);
        etNotes = findViewById(R.id.et_notes);
        btnSave = findViewById(R.id.btn_save);

        String[] monthNames = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};
        tvInfo.setText("تسديد دفعة عن " + tenantName + " - " + monthNames[month-1] + " " + year);

        existingPayment = dbHelper.getPayment(tenantId, year, month);
        if (existingPayment != null) {
            etAmount.setText(String.valueOf(existingPayment.getAmount()));
            etDate.setText(existingPayment.getDate());
            etNotes.setText(existingPayment.getNotes());
            btnSave.setText("تحديث الدفعة");
        }

        etDate.setOnClickListener(v -> showDatePickerDialog());

        btnSave.setOnClickListener(v -> savePayment());
    }

    private void showDatePickerDialog() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog datePicker = new DatePickerDialog(this,
                (view, year, monthOfYear, dayOfMonth) -> {
                    String date = year + "-" + (monthOfYear + 1) + "-" + dayOfMonth;
                    etDate.setText(date);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH));
        datePicker.show();
    }

    private void savePayment() {
        String amountStr = etAmount.getText().toString().trim();
        if (amountStr.isEmpty()) {
            Toast.makeText(this, "أدخل المبلغ المدفوع", Toast.LENGTH_SHORT).show();
            return;
        }

        int amount = Integer.parseInt(amountStr);
        String date = etDate.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        boolean success;

        if (existingPayment != null) {
            dbHelper.updatePayment(existingPayment.getId(), amount, date, notes);
            Toast.makeText(this, "تم تحديث الدفعة", Toast.LENGTH_SHORT).show();
            success = true;
        } else {
            long id = dbHelper.addPayment(tenantId, year, month, amount, date, notes);
            if (id != -1) {
                Toast.makeText(this, "تم تسجيل الدفعة", Toast.LENGTH_SHORT).show();
                success = true;
            } else {
                Toast.makeText(this, "فشل في التسجيل", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if (success) {
            sendPaymentMessage(amount);
        }

        finish();
    }

    // ========== دالة إرسال رسالة الدفعة ==========
    private void sendPaymentMessage(int paidAmount) {
        // جلب بيانات المستأجر
        Tenant tenant = null;
        for (Tenant t : dbHelper.getAllTenants()) {
            if (t.getId() == tenantId) {
                tenant = t;
                break;
            }
        }
        if (tenant == null || tenant.getPhone() == null || tenant.getPhone().isEmpty()) {
            Toast.makeText(this, "رقم المستأجر غير متوفر لإرسال رسالة", Toast.LENGTH_SHORT).show();
            return;
        }

        // تنظيف رقم الهاتف (لـ SMS)
        String phone = tenant.getPhone().replaceAll("[^0-9]", "");
        if (!phone.startsWith("967") && !phone.startsWith("0")) {
            phone = "967" + phone;
        }
        if (phone.startsWith("0")) {
            phone = phone.substring(1);
        }

        // حساب المبالغ
        double rentPrice = dbHelper.getEffectiveRentPrice(tenantId);
        double cleanPrice = dbHelper.getEffectiveCleanPrice(tenantId);
        double waterRate = dbHelper.getEffectiveWaterRate(tenantId);
        double elecRate = dbHelper.getEffectiveElecRate(tenantId);

        MonthlyReading reading = dbHelper.getMonthlyReading(tenantId, year, month);
        double waterCost = 0, elecCost = 0;
        if (reading != null) {
            waterCost = reading.getWaterConsumption() * waterRate;
            elecCost = reading.getElecConsumption() * elecRate;
        }
        double monthDue = rentPrice + cleanPrice + waterCost + elecCost;

        double remainingThisMonth = monthDue - paidAmount;
        double previousDebt = dbHelper.getTotalDebtForTenantExcludingMonth(tenantId, year, month);
        double totalRemaining = remainingThisMonth + previousDebt;

        NumberFormat nf = NumberFormat.getInstance(Locale.ENGLISH);
        String[] monthNames = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};

        // بناء الرسائل
        String longMessage = buildWhatsAppMessage(tenant, monthNames, nf, paidAmount, remainingThisMonth, previousDebt, totalRemaining);
        String shortMessage = buildSmsMessage(tenant, monthNames, nf, paidAmount, totalRemaining);

        // ========== التحقق من وجود رابط واتساب ==========
        String whatsappLink = tenant.getWhatsapp();
        if (whatsappLink != null && !whatsappLink.isEmpty()) {
            // يوجد رابط واتساب → إرسال عبر واتساب
            sendWhatsApp(whatsappLink, longMessage);
        } else {
            // لا يوجد رابط واتساب → إرسال عبر SMS
            sendSms(phone, shortMessage);
        }
    }

    // ========== بناء رسالة واتساب (طويلة) ==========
    private String buildWhatsAppMessage(Tenant tenant, String[] monthNames, NumberFormat nf,
                                        int paidAmount, double remainingThisMonth, double previousDebt, double totalRemaining) {
        StringBuilder message = new StringBuilder();
        message.append("💳 *تأكيد تسديد دفعة*\n");
        message.append("────────────────────\n");
        message.append("👤 المستأجر: ").append(tenant.getName()).append("\n");
        message.append("🏠 شقة رقم: ").append(tenant.getTenantNumber()).append("\n");
        message.append("📅 الشهر: ").append(monthNames[month-1]).append(" ").append(year).append("\n");
        message.append("────────────────────\n");
        message.append("✅ المبلغ المسدد: ").append(nf.format(paidAmount)).append(" ريال\n");

        if (totalRemaining < 0) {
            double credit = Math.abs(totalRemaining);
            message.append("💰 *متبقي لك: ").append(nf.format(credit)).append(" ريال* (رصيد دائن)\n");
            message.append("✅ تم تسديد كامل المبلغ مع زيادة\n");
        } else if (totalRemaining == 0) {
            message.append("✅ تم تسديد كامل المبلغ بنجاح\n");
        } else {
            message.append("📊 المتبقي لهذا الشهر: ").append(nf.format(remainingThisMonth)).append(" ريال\n");
            if (previousDebt > 0) {
                message.append("📌 متأخرات سابقة: ").append(nf.format(previousDebt)).append(" ريال\n");
            }
            message.append("💰 إجمالي المتبقي: ").append(nf.format(totalRemaining)).append(" ريال\n");
        }
        return message.toString();
    }

    // ========== بناء رسالة SMS (مختصرة) ==========
    private String buildSmsMessage(Tenant tenant, String[] monthNames, NumberFormat nf,
                                   int paidAmount, double totalRemaining) {
        StringBuilder message = new StringBuilder();
        message.append("تسديد دفعة - ").append(monthNames[month-1]).append(" ").append(year).append("\n");
        message.append("المستأجر: ").append(tenant.getName()).append("\n");
        if (totalRemaining < 0) {
            double credit = Math.abs(totalRemaining);
            message.append("المدفوع: ").append(nf.format(paidAmount)).append(" ريال\n");
            message.append("رصيد دائن: ").append(nf.format(credit)).append(" ريال");
        } else if (totalRemaining == 0) {
            message.append("تم تسديد المبلغ بالكامل");
        } else {
            message.append("المدفوع: ").append(nf.format(paidAmount)).append(" ريال\n");
            message.append("المتبقي: ").append(nf.format(totalRemaining)).append(" ريال");
        }
        return message.toString();
    }

    // ========== إرسال عبر واتساب باستخدام الرابط المخزن ==========
    private void sendWhatsApp(String whatsappLink, String message) {
        try {
            // محاولة فتح واتساب عبر رابط مخصص
            Intent intent = new Intent(Intent.ACTION_VIEW);
            // إضافة النص إلى الرابط إن لم يكن موجوداً
            if (whatsappLink.contains("?")) {
                intent.setData(Uri.parse(whatsappLink + "&text=" + Uri.encode(message)));
            } else {
                intent.setData(Uri.parse(whatsappLink + "?text=" + Uri.encode(message)));
            }
            startActivity(intent);
        } catch (Exception e) {
            // إذا فشل الرابط، نحاول باستخدام Intent.ACTION_SEND
            try {
                Intent sendIntent = new Intent(Intent.ACTION_SEND);
                sendIntent.setType("text/plain");
                sendIntent.setPackage("com.whatsapp");
                sendIntent.putExtra(Intent.EXTRA_TEXT, message);
                startActivity(sendIntent);
            } catch (Exception ex) {
                Toast.makeText(this, "لم يتم العثور على تطبيق واتساب. تأكد من تثبيته.", Toast.LENGTH_LONG).show();
            }
        }
    }

    // ========== إرسال عبر SMS ==========
    // ========== إرسال عبر SMS ==========
private void sendSms(String phone, String message) {
    // استخدام ACTION_SENDTO لفتح تطبيق الرسائل مباشرة
    Intent smsIntent = new Intent(Intent.ACTION_SENDTO);
    smsIntent.setData(Uri.parse("smsto:" + phone));
    smsIntent.putExtra("sms_body", message);
    try {
        startActivity(smsIntent);
    } catch (Exception e) {
        Toast.makeText(this, "لا يوجد تطبيق رسائل", Toast.LENGTH_SHORT).show();
    }
}
}