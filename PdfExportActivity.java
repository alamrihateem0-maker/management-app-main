package com.management.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.telephony.SmsManager;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.management.R;
import com.management.database.DatabaseHelper;
import com.management.models.Tenant;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PdfExportActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 100;
    private static final int SMS_PERMISSION_REQUEST_CODE = 101;

    private TextView tvStatus;
    private Button btnShare, btnView, btnWhatsApp, btnSms;
    private DatabaseHelper dbHelper;
    private int tenantId, year, month;
    private File pdfFile;
    private DatabaseHelper.InvoiceData invoiceData;
    private Tenant currentTenant;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pdf_export);

        tenantId = getIntent().getIntExtra("tenant_id", -1);
        year = getIntent().getIntExtra("year", 2026);
        month = getIntent().getIntExtra("month", 1);

        dbHelper = new DatabaseHelper(this);

        tvStatus = findViewById(R.id.tv_pdf_status);
        btnShare = findViewById(R.id.btn_share_pdf);
        btnView = findViewById(R.id.btn_view_pdf);
        btnWhatsApp = findViewById(R.id.btn_whatsapp_share);
        btnSms = findViewById(R.id.btn_sms_share);

        btnShare.setEnabled(false);
        btnView.setEnabled(false);
        btnWhatsApp.setEnabled(false);
        btnSms.setEnabled(false);

        btnShare.setOnClickListener(v -> sharePdf());
        btnView.setOnClickListener(v -> viewPdf());
        btnWhatsApp.setOnClickListener(v -> shareViaWhatsApp());
        btnSms.setOnClickListener(v -> sendSms());

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        List<Tenant> tenants = dbHelper.getAllTenants();
        for (Tenant t : tenants) {
            if (t.getId() == tenantId) {
                currentTenant = t;
                break;
            }
        }

        invoiceData = dbHelper.getInvoiceData(tenantId, year, month);
        if (invoiceData == null) {
            tvStatus.setText("خطأ: لا توجد بيانات لهذا الشهر");
            return;
        }

        checkPermissionAndGenerate();
    }

    private void checkPermissionAndGenerate() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {
                generatePdf();
            } else {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                        PERMISSION_REQUEST_CODE);
            }
        } else {
            generatePdf();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                generatePdf();
            } else {
                tvStatus.setText("تم رفض الإذن، لا يمكن حفظ الملف");
            }
        } else if (requestCode == SMS_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                sendSms();
            } else {
                Toast.makeText(this, "صلاحية إرسال SMS مطلوبة", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void generatePdf() {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create(); // A4
        PdfDocument.Page page = document.startPage(pageInfo);

        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();
        paint.setAntiAlias(true);

        int pageWidth = pageInfo.getPageWidth();
        int margin = 40;
        int xRight = pageWidth - margin;
        int xLeft = margin;
        int y = 40;
        int lineHeight = 24;

        NumberFormat nf = NumberFormat.getInstance();

        // الأسعار الفعلية
        double rentPrice = dbHelper.getEffectiveRentPrice(tenantId);
        double cleanPrice = dbHelper.getEffectiveCleanPrice(tenantId);
        double waterRate = dbHelper.getEffectiveWaterRate(tenantId);
        double elecRate = dbHelper.getEffectiveElecRate(tenantId);

        // جلب أرقام التواصل
        String[] contacts = dbHelper.getContactNumbers();
        String complaints = contacts[0];
        String manager = contacts[1];
        String guard = contacts[2];

        // ========== الترويسة العلوية ==========
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(44, 62, 80)); // أزرق داكن
        int headerHeight = 70;
        canvas.drawRect(margin - 10, y - 20, xRight + 10, y + headerHeight, paint);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setColor(Color.WHITE);

        // السطر الأول: فاتورة إيجار
        paint.setTextSize(28);
        paint.setFakeBoldText(true);
        canvas.drawText("فاتورة إيجار", pageWidth / 2, y + 10, paint);

        // السطر الثاني: عمارة النجدي
        paint.setTextSize(18);
        paint.setFakeBoldText(false);
        canvas.drawText("عمارة النجدي", pageWidth / 2, y + 40, paint);

        // السطر الثالث: الشهر والسنة (على اليسار)
        String[] monthNames = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};
        String monthYear = monthNames[month - 1] + " " + year;
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTextSize(14);
        canvas.drawText(monthYear, xLeft, y + 65, paint);

        // تحريك y لأسفل بعد الترويسة
        y += headerHeight + 20;

        // ========== إضافة اسم المستأجر ورقم الشقة ==========
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setColor(Color.BLACK);
        paint.setTextSize(14);
        paint.setFakeBoldText(true);
        canvas.drawText("المستأجر: " + invoiceData.tenantName, xLeft, y, paint);
        y += lineHeight;
        canvas.drawText("شقة رقم: " + invoiceData.tenantNumber, xLeft, y, paint);
        y += lineHeight * 1.2f; // مسافة قبل أسعار الوحدات

        // ========== أسعار الوحدات ==========
        paint.setTextSize(12);
        paint.setFakeBoldText(true);
        canvas.drawText("سعر الكيلو واط: " + formatMoney(elecRate) + " ريال", xLeft, y, paint);
        y += lineHeight;
        canvas.drawText("سعر لتر الماء: " + formatMoney(waterRate) + " ريال", xLeft, y, paint);
        y += lineHeight * 1.2f;

        // ========== أرقام التواصل (على اليمين) ==========
        paint.setTextSize(11);
        paint.setFakeBoldText(false);
        paint.setTextAlign(Paint.Align.RIGHT);
        int yContact = y - lineHeight * 4; // نبدأ من نفس y تقريباً
        if (!complaints.isEmpty()) {
            canvas.drawText("مقترحات وشكاوى: " + complaints, xRight, yContact, paint);
            yContact += lineHeight;
        }
        if (!manager.isEmpty()) {
            canvas.drawText("مدير عام: " + manager, xRight, yContact, paint);
            yContact += lineHeight;
        }
        if (!guard.isEmpty()) {
            canvas.drawText("حارس: " + guard, xRight, yContact, paint);
            yContact += lineHeight;
        }
        // تحديث y إلى أسفل أرقام التواصل أو الأسعار أيهما أكبر
        y = Math.max(yContact, y) + 10;

        // ========== الجدول ==========
        int tableTop = y;
        int rowHeight = 28;
        int colWidth = (pageWidth - 2 * margin) / 5;
        int[] colX = new int[5];
        for (int i = 0; i < 5; i++) {
            colX[i] = margin + i * colWidth;
        }

        // رسم خلفية رؤوس الأعمدة
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(52, 152, 219)); // أزرق
        canvas.drawRect(margin, tableTop, xRight, tableTop + rowHeight, paint);

        // رسم رؤوس الأعمدة
        paint.setColor(Color.WHITE);
        paint.setTextSize(11);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("البيان", colX[0] + colWidth / 2, tableTop + rowHeight - 8, paint);
        canvas.drawText("القراءة السابقة", colX[1] + colWidth / 2, tableTop + rowHeight - 8, paint);
        canvas.drawText("القراءة الحالية", colX[2] + colWidth / 2, tableTop + rowHeight - 8, paint);
        canvas.drawText("كمية الاستهلاك", colX[3] + colWidth / 2, tableTop + rowHeight - 8, paint);
        canvas.drawText("سعر الاستهلاك", colX[4] + colWidth / 2, tableTop + rowHeight - 8, paint);

        // بيانات الصفوف
        String[] rowLabels = {"كهرباء", "ماء", "إيجار", "تنظيف", "متأخرات سابقة"};
        int[] prevReadings = {invoiceData.elecPrev, invoiceData.waterPrev, 0, 0, 0};
        int[] currReadings = {invoiceData.elecCurr, invoiceData.waterCurr, 0, 0, 0};
        int[] consumptions = {invoiceData.elecConsumption, invoiceData.waterConsumption, 0, 0, 0};
        double[] prices = {elecRate, waterRate, rentPrice, cleanPrice, 0};
        double[] costs = {
                invoiceData.elecConsumption * elecRate,
                invoiceData.waterConsumption * waterRate,
                rentPrice,
                cleanPrice,
                dbHelper.getTotalDebtForTenantExcludingMonth(tenantId, year, month)
        };

        paint.setColor(Color.BLACK);
        paint.setFakeBoldText(false);
        paint.setTextSize(10);
        paint.setTextAlign(Paint.Align.CENTER);

        for (int i = 0; i < 5; i++) {
            int rowY = tableTop + (i + 1) * rowHeight;

            // خلفية الصف (رمادي فاتح للصفوف الفردية)
            if (i % 2 == 0) {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(Color.rgb(236, 240, 241));
                canvas.drawRect(margin, rowY, xRight, rowY + rowHeight, paint);
                paint.setColor(Color.BLACK);
            }

            canvas.drawText(rowLabels[i], colX[0] + colWidth / 2, rowY + rowHeight - 8, paint);
            canvas.drawText(i < 2 ? String.valueOf(prevReadings[i]) : "-", colX[1] + colWidth / 2, rowY + rowHeight - 8, paint);
            canvas.drawText(i < 2 ? String.valueOf(currReadings[i]) : "-", colX[2] + colWidth / 2, rowY + rowHeight - 8, paint);
            canvas.drawText(i < 2 ? consumptions[i] + (i == 0 ? " كيلو" : " لتر") : "-", colX[3] + colWidth / 2, rowY + rowHeight - 8, paint);
            canvas.drawText((i < 4 ? formatMoney(prices[i]) + " ريال" : formatMoney(costs[i]) + " ريال"), colX[4] + colWidth / 2, rowY + rowHeight - 8, paint);
        }

        // رسم حدود الجدول
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1);
        paint.setColor(Color.BLACK);
        for (int i = 0; i <= 5; i++) {
            canvas.drawLine(margin + i * colWidth, tableTop, margin + i * colWidth, tableTop + 6 * rowHeight, paint);
        }
        for (int i = 0; i <= 6; i++) {
            canvas.drawLine(margin, tableTop + i * rowHeight, xRight, tableTop + i * rowHeight, paint);
        }

        y = tableTop + 6 * rowHeight + 25;

        // ========== ملخص المبالغ على شكل مربعات ملونة ==========
        double waterCost = invoiceData.waterConsumption * waterRate;
        double elecCost = invoiceData.elecConsumption * elecRate;
        double totalMonth = rentPrice + cleanPrice + waterCost + elecCost;
        int paid = dbHelper.getTotalPaidForTenantMonth(tenantId, year, month);
        double previousDebt = dbHelper.getTotalDebtForTenantExcludingMonth(tenantId, year, month);
        double remaining = totalMonth - paid + previousDebt;

        // إعدادات المربعات
        int boxWidth = 100;  // عرض كل مربع
        int boxHeight = 60;  // ارتفاع كل مربع
        int boxSpacing = 20; // المسافة بين المربعات
        int startX = margin; // بداية المربعات من اليسار
        int startY = y + 10; // بداية المربعات (بعد الجدول)

        // صف المربعات الأول (4 مربعات)
        int row1Y = startY;

        // مربع 1: تكلفة الكهرباء (برتقالي)
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(230, 126, 34)); // برتقالي
        canvas.drawRect(startX, row1Y, startX + boxWidth, row1Y + boxHeight, paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(14);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("تكلفة الكهرباء", startX + boxWidth/2, row1Y + 25, paint);
        paint.setTextSize(16);
        paint.setFakeBoldText(false);
        canvas.drawText(nf.format(elecCost) + " ريال", startX + boxWidth/2, row1Y + 55, paint);

        // مربع 2: تكلفة الماء (أزرق)
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(52, 152, 219)); // أزرق
        canvas.drawRect(startX + boxWidth + boxSpacing, row1Y, startX + 2*boxWidth + boxSpacing, row1Y + boxHeight, paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(14);
        paint.setFakeBoldText(true);
        canvas.drawText("تكلفة الماء", startX + boxWidth + boxSpacing + boxWidth/2, row1Y + 25, paint);
        paint.setTextSize(16);
        paint.setFakeBoldText(false);
        canvas.drawText(nf.format(waterCost) + " ريال", startX + boxWidth + boxSpacing + boxWidth/2, row1Y + 55, paint);

        // مربع 3: الإيجار (أخضر)
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(46, 204, 113)); // أخضر
        canvas.drawRect(startX + 2*(boxWidth + boxSpacing), row1Y, startX + 3*boxWidth + 2*boxSpacing, row1Y + boxHeight, paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(14);
        paint.setFakeBoldText(true);
        canvas.drawText("الإيجار", startX + 2*(boxWidth + boxSpacing) + boxWidth/2, row1Y + 25, paint);
        paint.setTextSize(16);
        paint.setFakeBoldText(false);
        canvas.drawText(nf.format(rentPrice) + " ريال", startX + 2*(boxWidth + boxSpacing) + boxWidth/2, row1Y + 55, paint);

        // مربع 4: التنظيف (بنفسجي)
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(155, 89, 182)); // بنفسجي
        canvas.drawRect(startX + 3*(boxWidth + boxSpacing), row1Y, startX + 4*boxWidth + 3*boxSpacing, row1Y + boxHeight, paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(14);
        paint.setFakeBoldText(true);
        canvas.drawText("التنظيف", startX + 3*(boxWidth + boxSpacing) + boxWidth/2, row1Y + 25, paint);
        paint.setTextSize(16);
        paint.setFakeBoldText(false);
        canvas.drawText(nf.format(cleanPrice) + " ريال", startX + 3*(boxWidth + boxSpacing) + boxWidth/2, row1Y + 55, paint);

        // صف المربعات الثاني (إجمالي الشهر، المدفوع، متأخرات، المتبقي)
        int row2Y = startY + boxHeight + 20;

        // مربع 5: إجمالي الشهر (أزرق غامق)
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(41, 128, 185)); // أزرق غامق
        canvas.drawRect(startX, row2Y, startX + boxWidth, row2Y + boxHeight, paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(14);
        paint.setFakeBoldText(true);
        canvas.drawText("إجمالي الشهر", startX + boxWidth/2, row2Y + 25, paint);
        paint.setTextSize(16);
        paint.setFakeBoldText(false);
        canvas.drawText(nf.format(totalMonth) + " ريال", startX + boxWidth/2, row2Y + 55, paint);

        // مربع 6: المدفوع (أخضر غامق)
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(39, 174, 96)); // أخضر غامق
        canvas.drawRect(startX + boxWidth + boxSpacing, row2Y, startX + 2*boxWidth + boxSpacing, row2Y + boxHeight, paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(14);
        paint.setFakeBoldText(true);
        canvas.drawText("المدفوع", startX + boxWidth + boxSpacing + boxWidth/2, row2Y + 25, paint);
        paint.setTextSize(16);
        paint.setFakeBoldText(false);
        canvas.drawText(nf.format(paid) + " ريال", startX + boxWidth + boxSpacing + boxWidth/2, row2Y + 55, paint);

        // مربع 7: متأخرات (أحمر)
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(192, 57, 43)); // أحمر
        canvas.drawRect(startX + 2*(boxWidth + boxSpacing), row2Y, startX + 3*boxWidth + 2*boxSpacing, row2Y + boxHeight, paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(14);
        paint.setFakeBoldText(true);
        canvas.drawText("متأخرات", startX + 2*(boxWidth + boxSpacing) + boxWidth/2, row2Y + 25, paint);
        paint.setTextSize(16);
        paint.setFakeBoldText(false);
        canvas.drawText(nf.format(previousDebt) + " ريال", startX + 2*(boxWidth + boxSpacing) + boxWidth/2, row2Y + 55, paint);

        // مربع 8: المتبقي (برتقالي غامق)
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(243, 156, 18)); // برتقالي غامق
        canvas.drawRect(startX + 3*(boxWidth + boxSpacing), row2Y, startX + 4*boxWidth + 3*boxSpacing, row2Y + boxHeight, paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(14);
        paint.setFakeBoldText(true);
        canvas.drawText("المتبقي", startX + 3*(boxWidth + boxSpacing) + boxWidth/2, row2Y + 25, paint);
        paint.setTextSize(16);
        paint.setFakeBoldText(false);
        canvas.drawText(nf.format(remaining) + " ريال", startX + 3*(boxWidth + boxSpacing) + boxWidth/2, row2Y + 55, paint);

        // تحديث y إلى أسفل المربعات (غير مستخدم بعد ذلك)
        y = row2Y + boxHeight + 30;

        document.finishPage(page);

        // حفظ الملف
        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String safeTenantName = invoiceData.tenantName.replaceAll("[^a-zA-Z0-9\\u0621-\\u064A\\s]", "").trim();
        String fileName = "فاتورة_" + safeTenantName + "_" + timeStamp + ".pdf";
        pdfFile = new File(downloadsDir, fileName);

        try {
            FileOutputStream fos = new FileOutputStream(pdfFile);
            document.writeTo(fos);
            document.close();
            fos.close();
            tvStatus.setText("تم إنشاء الفاتورة بنجاح");
            btnShare.setEnabled(true);
            btnView.setEnabled(true);
            btnWhatsApp.setEnabled(true);
            btnSms.setEnabled(true);
        } catch (IOException e) {
            e.printStackTrace();
            tvStatus.setText("خطأ في حفظ الملف: " + e.getMessage());
        }
    }

    private Uri getSafeUri(File file) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
        } else {
            return Uri.fromFile(file);
        }
    }

    private String formatMoney(double value) {
        NumberFormat nf = NumberFormat.getInstance(Locale.ENGLISH);
        nf.setMaximumFractionDigits(2);
        nf.setMinimumFractionDigits(0);
        return nf.format(value);
    }

    private void sharePdf() {
        if (pdfFile == null || !pdfFile.exists()) {
            Toast.makeText(this, "الملف غير موجود", Toast.LENGTH_SHORT).show();
            return;
        }
        Uri uri = getSafeUri(pdfFile);
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("application/pdf");
        share.putExtra(Intent.EXTRA_STREAM, uri);
        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(Intent.createChooser(share, "مشاركة الفاتورة عبر"));
        } catch (Exception e) {
            Toast.makeText(this, "لا يوجد تطبيق للمشاركة", Toast.LENGTH_SHORT).show();
        }
    }

    private void viewPdf() {
        if (pdfFile == null || !pdfFile.exists()) {
            Toast.makeText(this, "الملف غير موجود", Toast.LENGTH_SHORT).show();
            return;
        }
        Uri uri = getSafeUri(pdfFile);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/pdf");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "لا يوجد تطبيق لعرض PDF", Toast.LENGTH_SHORT).show();
        }
    }

    

    private void shareViaWhatsApp() {
    // جلب بيانات المستأجر
    if (currentTenant == null || currentTenant.getPhone() == null || currentTenant.getPhone().isEmpty()) {
        Toast.makeText(this, "رقم هاتف المستأجر غير متوفر", Toast.LENGTH_SHORT).show();
        return;
    }

    // تنظيف رقم الهاتف
    String phone = currentTenant.getPhone().replaceAll("[^0-9]", "");
    if (!phone.startsWith("967") && !phone.startsWith("0")) {
        phone = "967" + phone;
    }
    if (phone.startsWith("0")) {
        phone = phone.substring(1);
    }

    // ========== حساب جميع القيم ==========
    double rentPrice = dbHelper.getEffectiveRentPrice(tenantId);
    double cleanPrice = dbHelper.getEffectiveCleanPrice(tenantId);
    double waterRate = dbHelper.getEffectiveWaterRate(tenantId);
    double elecRate = dbHelper.getEffectiveElecRate(tenantId);
    double waterCost = invoiceData.waterConsumption * waterRate;
    double elecCost = invoiceData.elecConsumption * elecRate;
    double totalMonth = rentPrice + cleanPrice + waterCost + elecCost;
    int paid = dbHelper.getTotalPaidForTenantMonth(tenantId, year, month);
    double previousDebt = dbHelper.getTotalDebtForTenantExcludingMonth(tenantId, year, month);
    double remaining = totalMonth - paid + previousDebt;

    String[] monthNames = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};
    NumberFormat nf = NumberFormat.getInstance(Locale.ENGLISH);
    String firstName = invoiceData.tenantName.split(" ")[0];

    // ========== بناء الرسالة المبسطة ==========
    StringBuilder message = new StringBuilder();

    // عنوان
    message.append("📋 *فاتورة إيجار شهرية*\n");
    message.append("────────────────────\n");

    // معلومات المستأجر
    message.append("👤 المستأجر: ").append(invoiceData.tenantName).append("\n");
    message.append("🏠 شقة رقم: ").append(invoiceData.tenantNumber).append("\n");
    message.append("📅 الشهر: ").append(monthNames[month-1]).append(" ").append(year).append("\n");
    message.append("────────────────────\n");

    // الإيجار
    message.append("💰 الإيجار: ").append(nf.format(rentPrice)).append(" ريال\n");
    message.append("────────────────────\n");

    // قراءات الكهرباء
    message.append("⚡ الكهرباء:\n");
    message.append("   السابق: ").append(nf.format(invoiceData.elecPrev)).append("\n");
    message.append("   الحالي: ").append(nf.format(invoiceData.elecCurr)).append("\n");
    message.append("   الاستهلاك: ").append(nf.format(invoiceData.elecConsumption)).append(" كيلو\n");
    message.append("   السعر: ").append(nf.format(elecCost)).append(" ريال\n");
    message.append("────────────────────\n");

    // قراءات الماء
    message.append("💧 الماء:\n");
    message.append("   السابق: ").append(nf.format(invoiceData.waterPrev)).append("\n");
    message.append("   الحالي: ").append(nf.format(invoiceData.waterCurr)).append("\n");
    message.append("   الاستهلاك: ").append(nf.format(invoiceData.waterConsumption)).append(" لتر\n");
    message.append("   السعر: ").append(nf.format(waterCost)).append(" ريال\n");
    message.append("────────────────────\n");

    // التنظيف
    message.append("🧹 التنظيف: ").append(nf.format(cleanPrice)).append(" ريال\n");
    message.append("────────────────────\n");

    // إجمالي الشهر
    message.append("💰 إجمالي الشهر: ").append(nf.format(totalMonth)).append(" ريال\n");
    message.append("💵 المدفوع: ").append(nf.format(paid)).append(" ريال\n");

    // المتأخرات والمتبقي
    if (previousDebt > 0) {
        message.append("📌 متأخرات سابقة: ").append(nf.format(previousDebt)).append(" ريال\n");
    }
    message.append("📊 المتبقي: ").append(nf.format(remaining)).append(" ريال\n");
    message.append("────────────────────\n");

    ;

    // فتح واتساب
    try {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse("https://api.whatsapp.com/send?phone=" + phone + "&text=" + Uri.encode(message.toString())));
        startActivity(intent);
    } catch (Exception e) {
        Toast.makeText(this, "لم يتم العثور على تطبيق واتساب. تأكد من تثبيته.", Toast.LENGTH_LONG).show();
    }
}
    private void sendSms() {
    double rentPrice = dbHelper.getEffectiveRentPrice(tenantId);
    double cleanPrice = dbHelper.getEffectiveCleanPrice(tenantId);
    double waterRate = dbHelper.getEffectiveWaterRate(tenantId);
    double elecRate = dbHelper.getEffectiveElecRate(tenantId);
    double waterCost = invoiceData.waterConsumption * waterRate;
    double elecCost = invoiceData.elecConsumption * elecRate;
    double totalMonth = rentPrice + cleanPrice + waterCost + elecCost;
    int paid = dbHelper.getTotalPaidForTenantMonth(tenantId, year, month);
    double previousDebt = dbHelper.getTotalDebtForTenantExcludingMonth(tenantId, year, month);
    double remaining = totalMonth - paid + previousDebt;

    String[] monthNames = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};

    // استخدام الأرقام الإنجليزية
    NumberFormat nf = NumberFormat.getInstance(Locale.ENGLISH);

    // استخراج الاسم الأول
    String firstName = invoiceData.tenantName.split(" ")[0];

    // ========== بناء الرسالة الجديدة مع أسعار الاستهلاك ==========
    StringBuilder smsBody = new StringBuilder();
    smsBody.append(monthNames[month-1]).append(" ").append(year).append("\n");
    smsBody.append("السلام عليكم أخي ").append(firstName).append(" رقم شقة ").append(invoiceData.tenantNumber).append("\n");
    smsBody.append("الإيجار للشهر القادم: ").append(nf.format(rentPrice)).append("\n");

    // القراءات السابقة والحالية للكهرباء
    smsBody.append("قراءات الكهرباء: السابق ").append(nf.format(invoiceData.elecPrev))
           .append("، الحالي ").append(nf.format(invoiceData.elecCurr))
           .append(" (الاستهلاك ").append(nf.format(invoiceData.elecConsumption)).append(" كيلو)\n");

    // القراءات السابقة والحالية للماء
    smsBody.append("قراءات الماء: السابق ").append(nf.format(invoiceData.waterPrev))
           .append("، الحالي ").append(nf.format(invoiceData.waterCurr))
           .append(" (الاستهلاك ").append(nf.format(invoiceData.waterConsumption)).append(" لتر)\n");

    // ========== إضافة أسعار الاستهلاك ==========
    smsBody.append("ت: ").append(nf.format(cleanPrice))
           .append(" م: ").append(nf.format(waterCost))
           .append(" ك: ").append(nf.format(elecCost)).append("\n");

    // إجمالي الشهر والمدفوع
    smsBody.append("إجمالي الشهر: ").append(nf.format(totalMonth)).append(" ريال ، المدفوع: ").append(nf.format(paid)).append(" ريال\n");

    // المتأخرات والمتبقي
    smsBody.append("متأخرات: ").append(nf.format(previousDebt)).append(" ريال ، المتبقي: ").append(nf.format(remaining)).append(" ريال");

    // فتح تطبيق SMS
    Intent smsIntent = new Intent(Intent.ACTION_VIEW);
    smsIntent.setData(Uri.parse("sms:" + currentTenant.getPhone()));
    smsIntent.putExtra("sms_body", smsBody.toString());
    try {
        startActivity(smsIntent);
    } catch (Exception e) {
        Toast.makeText(this, "لا يوجد تطبيق رسائل", Toast.LENGTH_SHORT).show();
    }
}
}