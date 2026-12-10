package com.management.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.management.R;
import com.management.database.DatabaseHelper;
import com.management.models.MonthlyReading;
import com.management.models.Tenant;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class TenantReadingsActivity extends AppCompatActivity {

    private TextView tvTenantName, tvTenantDetails;
    private TextView tvTotalDue, tvTotalPaid, tvManualDebts, tvRemaining;
    private LinearLayout readingsContainer;
    private DatabaseHelper dbHelper;
    private int tenantId;
    private Tenant tenant;
    private List<MonthlyReading> allReadings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tenant_readings);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        tenantId = getIntent().getIntExtra("tenant_id", -1);

        dbHelper = new DatabaseHelper(this);

        for (Tenant t : dbHelper.getAllTenants()) {
            if (t.getId() == tenantId) {
                tenant = t;
                break;
            }
        }
        if (tenant == null) {
            Toast.makeText(this, "المستأجر غير موجود", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvTenantName = findViewById(R.id.tv_tenant_name);
        tvTenantDetails = findViewById(R.id.tv_tenant_details);
        tvTotalDue = findViewById(R.id.tv_total_due);
        tvTotalPaid = findViewById(R.id.tv_total_paid);
        tvManualDebts = findViewById(R.id.tv_manual_debts);
        tvRemaining = findViewById(R.id.tv_remaining);
        readingsContainer = findViewById(R.id.readings_container);

        tvTenantName.setText(tenant.getName());
        tvTenantDetails.setText("شقة " + tenant.getTenantNumber() + " | هاتف: " + tenant.getPhone());

        loadData();
    }

    private void loadData() {
        allReadings = dbHelper.getAllReadingsForTenant(tenantId);
        double totalDue = 0; // إجمالي المستحق من القراءات
        int totalPaid = 0; // إجمالي المدفوعات
        int manualDebts = dbHelper.getTotalManualDebtsForTenant(tenantId); // ديون يدوية

        for (MonthlyReading r : allReadings) {
            double rentPrice = dbHelper.getEffectiveRentPrice(tenantId);
            double cleanPrice = dbHelper.getEffectiveCleanPrice(tenantId);
            double waterRate = dbHelper.getEffectiveWaterRate(tenantId);
            double elecRate = dbHelper.getEffectiveElecRate(tenantId);
            double waterCost = r.getWaterConsumption() * waterRate;
            double elecCost = r.getElecConsumption() * elecRate;
            double monthDue = rentPrice + cleanPrice + waterCost + elecCost;
            totalDue += monthDue;

            int paid = dbHelper.getTotalPaidForTenantMonth(tenantId, r.getYear(), r.getMonth());
            totalPaid += paid;
        }

        double remaining = totalDue - totalPaid + manualDebts; // إجمالي المتبقي

        NumberFormat nf = NumberFormat.getInstance();
        tvTotalDue.setText(nf.format(totalDue) + " ريال");
        tvTotalPaid.setText(nf.format(totalPaid) + " ريال");
        tvManualDebts.setText(nf.format(manualDebts) + " ريال");
        tvRemaining.setText(nf.format(remaining) + " ريال");

        // عرض القراءات
        readingsContainer.removeAllViews();
        if (allReadings.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("لا توجد قراءات مسجلة");
            empty.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            empty.setPadding(16, 16, 16, 16);
            readingsContainer.addView(empty);
            return;
        }

        String[] monthNames = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};

        for (MonthlyReading r : allReadings) {
            CardView card = new CardView(this);
            card.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            card.setCardElevation(4);
            card.setRadius(12);
            card.setUseCompatPadding(true);
            card.setCardBackgroundColor(ContextCompat.getColor(this, android.R.color.white));
            ((LinearLayout.LayoutParams) card.getLayoutParams()).setMargins(0, 0, 0, 16);

            LinearLayout content = new LinearLayout(this);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(16, 16, 16, 16);

            // عنوان الشهر مع خلفية ملونة
            TextView tvMonth = new TextView(this);
            tvMonth.setText(monthNames[r.getMonth() - 1] + " " + r.getYear());
            tvMonth.setTextSize(18);
            tvMonth.setTypeface(null, android.graphics.Typeface.BOLD);
            tvMonth.setTextColor(ContextCompat.getColor(this, android.R.color.white));
            tvMonth.setBackgroundColor(ContextCompat.getColor(this, R.color.colorPrimary));
            tvMonth.setPadding(12, 8, 12, 8);
            tvMonth.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            content.addView(tvMonth);

            // الأسعار
            double rentPrice = dbHelper.getEffectiveRentPrice(tenantId);
            double cleanPrice = dbHelper.getEffectiveCleanPrice(tenantId);
            double waterRate = dbHelper.getEffectiveWaterRate(tenantId);
            double elecRate = dbHelper.getEffectiveElecRate(tenantId);

            // صف الكهرباء
            LinearLayout rowElec = new LinearLayout(this);
            rowElec.setOrientation(LinearLayout.HORIZONTAL);
            rowElec.setPadding(0, 8, 0, 8);
            TextView tvElecLabel = new TextView(this);
            tvElecLabel.setText("⚡ كهرباء: ");
            tvElecLabel.setTextSize(14);
            tvElecLabel.setTextColor(ContextCompat.getColor(this, R.color.textPrimary));
            TextView tvElecValue = new TextView(this);
            tvElecValue.setText(r.getElecPrev() + " ← " + r.getElecCurr() + " (استهلاك: " + r.getElecConsumption() + " كيلو) × " + elecRate + " = " + (r.getElecConsumption() * elecRate) + " ريال");
            tvElecValue.setTextSize(14);
            tvElecValue.setTextColor(ContextCompat.getColor(this, R.color.textSecondary));
            rowElec.addView(tvElecLabel);
            rowElec.addView(tvElecValue);
            content.addView(rowElec);

            // صف الماء
            LinearLayout rowWater = new LinearLayout(this);
            rowWater.setOrientation(LinearLayout.HORIZONTAL);
            rowWater.setPadding(0, 8, 0, 8);
            TextView tvWaterLabel = new TextView(this);
            tvWaterLabel.setText("💧 ماء: ");
            tvWaterLabel.setTextSize(14);
            tvWaterLabel.setTextColor(ContextCompat.getColor(this, R.color.textPrimary));
            TextView tvWaterValue = new TextView(this);
            tvWaterValue.setText(r.getWaterPrev() + " ← " + r.getWaterCurr() + " (استهلاك: " + r.getWaterConsumption() + " لتر) × " + waterRate + " = " + (r.getWaterConsumption() * waterRate) + " ريال");
            tvWaterValue.setTextSize(14);
            tvWaterValue.setTextColor(ContextCompat.getColor(this, R.color.textSecondary));
            rowWater.addView(tvWaterLabel);
            rowWater.addView(tvWaterValue);
            content.addView(rowWater);

            // الإيجار والتنظيف
            LinearLayout rowRent = new LinearLayout(this);
            rowRent.setOrientation(LinearLayout.HORIZONTAL);
            rowRent.setPadding(0, 8, 0, 8);
            TextView tvRentLabel = new TextView(this);
            tvRentLabel.setText("🏠 إيجار: ");
            tvRentLabel.setTextSize(14);
            tvRentLabel.setTextColor(ContextCompat.getColor(this, R.color.textPrimary));
            TextView tvRentValue = new TextView(this);
            tvRentValue.setText(rentPrice + " ريال");
            tvRentValue.setTextSize(14);
            tvRentValue.setTextColor(ContextCompat.getColor(this, R.color.textSecondary));
            rowRent.addView(tvRentLabel);
            rowRent.addView(tvRentValue);
            content.addView(rowRent);

            LinearLayout rowClean = new LinearLayout(this);
            rowClean.setOrientation(LinearLayout.HORIZONTAL);
            rowClean.setPadding(0, 8, 0, 8);
            TextView tvCleanLabel = new TextView(this);
            tvCleanLabel.setText("🧹 تنظيف: ");
            tvCleanLabel.setTextSize(14);
            tvCleanLabel.setTextColor(ContextCompat.getColor(this, R.color.textPrimary));
            TextView tvCleanValue = new TextView(this);
            tvCleanValue.setText(cleanPrice + " ريال");
            tvCleanValue.setTextSize(14);
            tvCleanValue.setTextColor(ContextCompat.getColor(this, R.color.textSecondary));
            rowClean.addView(tvCleanLabel);
            rowClean.addView(tvCleanValue);
            content.addView(rowClean);

            // خط فاصل
            View divider = new View(this);
            divider.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    1
            ));
            divider.setBackgroundColor(ContextCompat.getColor(this, R.color.divider));
            divider.setPadding(0, 8, 0, 8);
            content.addView(divider);

            // إجمالي الشهر والمدفوع والمتبقي
            double monthTotal = rentPrice + cleanPrice +
                    (r.getWaterConsumption() * waterRate) + (r.getElecConsumption() * elecRate);
            int paid = dbHelper.getTotalPaidForTenantMonth(tenantId, r.getYear(), r.getMonth());
            double monthRemaining = monthTotal - paid;

            LinearLayout rowTotal = new LinearLayout(this);
            rowTotal.setOrientation(LinearLayout.HORIZONTAL);
            rowTotal.setPadding(0, 8, 0, 8);
            TextView tvTotalLabel = new TextView(this);
            tvTotalLabel.setText("💰 إجمالي الشهر: ");
            tvTotalLabel.setTextSize(14);
            tvTotalLabel.setTextColor(ContextCompat.getColor(this, R.color.textPrimary));
            TextView tvTotalValue = new TextView(this);
            tvTotalValue.setText(nf.format(monthTotal) + " ريال");
            tvTotalValue.setTextSize(14);
            tvTotalValue.setTypeface(null, android.graphics.Typeface.BOLD);
            tvTotalValue.setTextColor(ContextCompat.getColor(this, R.color.colorAccent));
            rowTotal.addView(tvTotalLabel);
            rowTotal.addView(tvTotalValue);
            content.addView(rowTotal);

            LinearLayout rowPaid = new LinearLayout(this);
            rowPaid.setOrientation(LinearLayout.HORIZONTAL);
            rowPaid.setPadding(0, 8, 0, 8);
            TextView tvPaidLabel = new TextView(this);
            tvPaidLabel.setText("💵 المدفوع: ");
            tvPaidLabel.setTextSize(14);
            tvPaidLabel.setTextColor(ContextCompat.getColor(this, R.color.textPrimary));
            TextView tvPaidValue = new TextView(this);
            tvPaidValue.setText(nf.format(paid) + " ريال");
            tvPaidValue.setTextSize(14);
            tvPaidValue.setTypeface(null, android.graphics.Typeface.BOLD);
            tvPaidValue.setTextColor(ContextCompat.getColor(this, R.color.colorPaid));
            rowPaid.addView(tvPaidLabel);
            rowPaid.addView(tvPaidValue);
            content.addView(rowPaid);

            LinearLayout rowRem = new LinearLayout(this);
            rowRem.setOrientation(LinearLayout.HORIZONTAL);
            rowRem.setPadding(0, 8, 0, 8);
            TextView tvRemLabel = new TextView(this);
            tvRemLabel.setText("⚠️ المتبقي: ");
            tvRemLabel.setTextSize(14);
            tvRemLabel.setTextColor(ContextCompat.getColor(this, R.color.textPrimary));
            TextView tvRemValue = new TextView(this);
            tvRemValue.setText(nf.format(monthRemaining) + " ريال");
            tvRemValue.setTextSize(14);
            tvRemValue.setTypeface(null, android.graphics.Typeface.BOLD);
            tvRemValue.setTextColor(monthRemaining > 0 ?
                    ContextCompat.getColor(this, R.color.colorUnpaid) :
                    ContextCompat.getColor(this, R.color.colorPaid));
            rowRem.addView(tvRemLabel);
            rowRem.addView(tvRemValue);
            content.addView(rowRem);

            // زر التعديل
            Button btnEdit = new Button(this);
            btnEdit.setText("تعديل القراءة");
            btnEdit.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.colorPrimary));
            btnEdit.setOnClickListener(v -> {
                Intent intent = new Intent(TenantReadingsActivity.this, MonthlyReadingActivity.class);
                intent.putExtra("tenant_id", tenantId);
                intent.putExtra("tenant_name", tenant.getName());
                intent.putExtra("year", r.getYear());
                intent.putExtra("month", r.getMonth());
                startActivity(intent);
            });
            content.addView(btnEdit);

            card.addView(content);
            readingsContainer.addView(card);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }
}