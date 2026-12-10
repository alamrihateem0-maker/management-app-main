package com.management.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.SimpleAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.management.R;
import com.management.database.DatabaseHelper;
import com.management.models.Expense;
import com.management.models.MonthlyReading;
import com.management.models.Purchase;
import com.management.models.Tenant;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SummaryActivity extends AppCompatActivity {

    private Spinner spinnerMonth, spinnerYear;
    private TextView tvTotalDue, tvTotalPaid, tvRemaining, tvCollectionPercent;
    private TextView tvElecIncome, tvWaterIncome;
    private TextView tvRentTotal, tvCleanTotal;
    private TextView tvWaterPurchase, tvElecPurchase;
    private LinearLayout expensesContainer;
    private TextView tvNetProfit;
    private TextView tvYearIncome, tvYearPurchases, tvYearProfit;
    private ProgressBar progressCollection;
    private ListView listView;

    private DatabaseHelper dbHelper;
    private NumberFormat nf = NumberFormat.getInstance();
    private List<Map<String, String>> tenantDisplayList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_summary);

            findViewById(R.id.toolbar).setOnClickListener(v -> finish());

            dbHelper = new DatabaseHelper(this);

            // Initialize views
            spinnerMonth = findViewById(R.id.spinner_summary_month);
            spinnerYear = findViewById(R.id.spinner_summary_year);
            tvTotalDue = findViewById(R.id.tv_total_due);
            tvTotalPaid = findViewById(R.id.tv_total_paid);
            tvRemaining = findViewById(R.id.tv_remaining);
            tvCollectionPercent = findViewById(R.id.tv_collection_percent);
            progressCollection = findViewById(R.id.progress_collection);
            tvElecIncome = findViewById(R.id.tv_elec_income);
            tvWaterIncome = findViewById(R.id.tv_water_income);
            tvRentTotal = findViewById(R.id.tv_rent_total);
            tvCleanTotal = findViewById(R.id.tv_clean_total);
            tvWaterPurchase = findViewById(R.id.tv_water_purchase);
            tvElecPurchase = findViewById(R.id.tv_elec_purchase);
            expensesContainer = findViewById(R.id.expenses_container);
            tvNetProfit = findViewById(R.id.tv_net_profit);
            tvYearIncome = findViewById(R.id.tv_year_income);
            tvYearPurchases = findViewById(R.id.tv_year_purchases);
            tvYearProfit = findViewById(R.id.tv_year_profit);
            listView = findViewById(R.id.list_summary_tenants);

            // Setup year spinner
            Integer[] years = {2026, 2027, 2028, 2029, 2030};
            ArrayAdapter<Integer> yearAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, years);
            yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerYear.setAdapter(yearAdapter);

            // Setup month spinner
            String[] months = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                    "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};
            ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, months);
            monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerMonth.setAdapter(monthAdapter);

            // Set current year and month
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

            // Listeners
            spinnerYear.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    updateData();
                }
                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });
            spinnerMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    updateData();
                }
                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });

            updateData();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "خطأ في فتح الإجمالي: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void updateData() {
        try {
            int year = (int) spinnerYear.getSelectedItem();
            int month = spinnerMonth.getSelectedItemPosition() + 1;

            List<Tenant> tenants = dbHelper.getAllTenants();

            double totalDueMonth = 0;
            int totalPaidMonth = 0;
            double totalRent = 0, totalClean = 0;
            int totalElecKwh = 0;
            double totalElecCost = 0;
            int totalWaterLiters = 0;
            double totalWaterCost = 0;

            tenantDisplayList = new ArrayList<>();

            for (Tenant t : tenants) {
                double rentPrice = dbHelper.getEffectiveRentPrice(t.getId());
                double cleanPrice = dbHelper.getEffectiveCleanPrice(t.getId());
                double waterRate = dbHelper.getEffectiveWaterRate(t.getId());
                double elecRate = dbHelper.getEffectiveElecRate(t.getId());

                MonthlyReading reading = dbHelper.getMonthlyReading(t.getId(), year, month);
                double waterCost = 0, elecCost = 0;
                if (reading != null) {
                    waterCost = reading.getWaterConsumption() * waterRate;
                    elecCost = reading.getElecConsumption() * elecRate;
                    totalElecKwh += reading.getElecConsumption();
                    totalElecCost += elecCost;
                    totalWaterLiters += reading.getWaterConsumption();
                    totalWaterCost += waterCost;
                }

                double monthDue = rentPrice + cleanPrice + waterCost + elecCost;
                int paid = dbHelper.getTotalPaidForTenantMonth(t.getId(), year, month);

                totalDueMonth += monthDue;
                totalPaidMonth += paid;
                totalRent += rentPrice;
                totalClean += cleanPrice;

                double previousDebt = dbHelper.getTotalDebtForTenantExcludingMonth(t.getId(), year, month);
                double totalDebt = previousDebt + (monthDue - paid);

                Map<String, String> item = new HashMap<>();
                item.put("name", t.getName());
                item.put("details", "شقة " + t.getTenantNumber());
                item.put("due", nf.format(monthDue) + " ريال");
                item.put("paid", nf.format(paid) + " ريال");
                item.put("debt", nf.format(totalDebt) + " ريال");
                tenantDisplayList.add(item);
            }

            // Update income section
            tvTotalDue.setText(nf.format(totalDueMonth) + " ريال");
            tvTotalPaid.setText(nf.format(totalPaidMonth) + " ريال");
            double remaining = totalDueMonth - totalPaidMonth;
            tvRemaining.setText(nf.format(remaining) + " ريال");
            int percent = totalDueMonth > 0 ? (int) (totalPaidMonth * 100 / totalDueMonth) : 0;
            progressCollection.setProgress(percent);
            tvCollectionPercent.setText(percent + "% تم تحصيله");

            // Update income details
            tvElecIncome.setText(totalElecKwh + " كيلو / " + nf.format(totalElecCost) + " ريال");
            tvWaterIncome.setText(totalWaterLiters + " لتر / " + nf.format(totalWaterCost) + " ريال");
            tvRentTotal.setText(nf.format(totalRent) + " ريال");
            tvCleanTotal.setText(nf.format(totalClean) + " ريال");

            // Purchases
            int waterUnits = dbHelper.getTotalWaterPurchaseForMonth(year, month);
            double waterPurchaseCost = dbHelper.getTotalWaterPurchaseCostForMonth(year, month);
            int elecUnits = dbHelper.getTotalElecPurchaseForMonth(year, month);
            double elecPurchaseCost = dbHelper.getTotalElecPurchaseCostForMonth(year, month);

            tvWaterPurchase.setText(waterUnits + " وحدة / " + nf.format(waterPurchaseCost) + " ريال");
            tvElecPurchase.setText(elecUnits + " كيلو / " + nf.format(elecPurchaseCost) + " ريال");

            // Expenses
            List<Expense> allExpenses = dbHelper.getAllExpenses();
            int totalExpenses = 0;
            expensesContainer.removeAllViews();

            for (Expense e : allExpenses) {
                if (e.getYear() == year && e.getMonth() == month) {
                    totalExpenses += e.getValue();

                    LinearLayout row = new LinearLayout(this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setPadding(0, 4, 0, 4);

                    TextView tvDesc = new TextView(this);
                    tvDesc.setText(e.getDescription() + ":");
                    tvDesc.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
                    tvDesc.setTextColor(ContextCompat.getColor(this, android.R.color.white));

                    TextView tvVal = new TextView(this);
                    tvVal.setText(nf.format(e.getValue()) + " ريال");
                    tvVal.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
                    tvVal.setGravity(android.view.Gravity.END);
                    tvVal.setTextColor(ContextCompat.getColor(this, android.R.color.white));

                    row.addView(tvDesc);
                    row.addView(tvVal);
                    expensesContainer.addView(row);
                }
            }

            if (totalExpenses == 0) {
                TextView emptyMsg = new TextView(this);
                emptyMsg.setText("لا توجد مصروفات لهذا الشهر");
                emptyMsg.setTextColor(ContextCompat.getColor(this, android.R.color.white));
                emptyMsg.setPadding(0, 8, 0, 8);
                expensesContainer.addView(emptyMsg);
            }

            double totalPurchasesCost = waterPurchaseCost + elecPurchaseCost;
            double netProfit = totalPaidMonth - (totalPurchasesCost + totalExpenses);
            tvNetProfit.setText(nf.format(netProfit) + " ريال");

            // Year summary
            int yearIncome = 0;
            double yearPurchases = 0;
            int yearExpenses = 0;

            for (Tenant t : tenants) {
                for (int m = 1; m <= 12; m++) {
                    yearIncome += dbHelper.getTotalPaidForTenantMonth(t.getId(), year, m);
                }
            }

            List<Purchase> allPurchases = dbHelper.getAllPurchases();
            for (Purchase p : allPurchases) {
                if (p.getYear() == year) {
                    yearPurchases += p.getTotalPrice();
                }
            }

            for (Expense e : allExpenses) {
                if (e.getYear() == year) {
                    yearExpenses += e.getValue();
                }
            }

            tvYearIncome.setText(nf.format(yearIncome) + " ريال");
            tvYearPurchases.setText(nf.format(yearPurchases) + " ريال");
            tvYearProfit.setText(nf.format(yearIncome - (yearPurchases + yearExpenses)) + " ريال");

            // Tenants list
            String[] from = {"name", "details", "due", "paid", "debt"};
            int[] to = {R.id.tv_tenant_name, R.id.tv_tenant_details, R.id.tv_tenant_due, R.id.tv_tenant_paid, R.id.tv_tenant_debt};

            SimpleAdapter adapter = new SimpleAdapter(this, tenantDisplayList,
                    R.layout.item_summary_tenant_detailed, from, to) {
                @Override
                public void setViewText(TextView v, String text) {
                    super.setViewText(v, text);
                    if (v.getId() == R.id.tv_tenant_debt) {
                        try {
                            String numeric = text.replace(" ريال", "").trim();
                            double debt = Double.parseDouble(numeric.replace(",", ""));
                            if (debt > 0) {
                                v.setTextColor(ContextCompat.getColor(SummaryActivity.this, R.color.colorUnpaid));
                            } else {
                                v.setTextColor(ContextCompat.getColor(SummaryActivity.this, R.color.colorPaid));
                            }
                        } catch (Exception e) { /* ignore */ }
                    }
                }
            };
            listView.setAdapter(adapter);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "خطأ في حساب البيانات: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}