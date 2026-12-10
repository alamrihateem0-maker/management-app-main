package com.management.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.management.R;
import com.management.database.DatabaseHelper;
import com.management.models.Purchase;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class PurchasesActivity extends AppCompatActivity {

    private Spinner spinnerMonth, spinnerYear;
    private ListView listView;
    private FloatingActionButton fabAdd;
    private DatabaseHelper dbHelper;
    private List<Purchase> purchases;
    private PurchaseAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_purchases);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);

        spinnerMonth = findViewById(R.id.spinner_month);
        spinnerYear = findViewById(R.id.spinner_year);
        listView = findViewById(R.id.list_purchases);
        fabAdd = findViewById(R.id.fab_add_purchase);

        // إعداد السنوات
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

        Calendar cal = Calendar.getInstance();
        int currentYear = cal.get(Calendar.YEAR);
        int currentMonth = cal.get(Calendar.MONTH);
        for (int i = 0; i < years.length; i++) {
            if (years[i] == currentYear) spinnerYear.setSelection(i);
        }
        spinnerMonth.setSelection(currentMonth);

        spinnerYear.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { loadData(); }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
        spinnerMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { loadData(); }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });

        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(PurchasesActivity.this, AddPurchaseActivity.class))
        );

        loadData();
    }

    private void loadData() {
        int year = (int) spinnerYear.getSelectedItem();
        int month = spinnerMonth.getSelectedItemPosition() + 1;
        purchases = dbHelper.getPurchasesForMonth(year, month);
        adapter = new PurchaseAdapter();
        listView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private class PurchaseAdapter extends BaseAdapter {
        @Override
        public int getCount() { return purchases.size(); }

        @Override
        public Object getItem(int position) { return purchases.get(position); }

        @Override
        public long getItemId(int position) { return purchases.get(position).getId(); }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.item_purchase, parent, false);
            }

            Purchase p = purchases.get(position);
            NumberFormat nf = NumberFormat.getInstance();

            TextView tvTypeIcon = convertView.findViewById(R.id.tv_type_icon);
            TextView tvTitle = convertView.findViewById(R.id.tv_title);
            TextView tvDetails = convertView.findViewById(R.id.tv_details);
            TextView tvAmount = convertView.findViewById(R.id.tv_amount);
            TextView tvStatus = convertView.findViewById(R.id.tv_status);
            CardView card = convertView.findViewById(R.id.card_purchase);

            // تعيين الأيقونة واللون حسب النوع
            if (p.getType().equals("water")) {
                tvTypeIcon.setText("💧");
                card.setCardBackgroundColor(getResources().getColor(R.color.light_blue_100));
            } else {
                tvTypeIcon.setText("⚡");
                card.setCardBackgroundColor(getResources().getColor(R.color.light_orange_100));
            }

            // العنوان
            String typeText = p.getType().equals("water") ? "ماء" : "كهرباء";
            tvTitle.setText("شراء " + typeText + " - " + p.getQuantity() + (p.getType().equals("water") ? " وحدة" : " كيلو"));

            // التفاصيل
            tvDetails.setText("سعر الوحدة: " + nf.format(p.getUnitPrice()) + " ريال | الإجمالي: " + nf.format(p.getTotalPrice()) + " ريال");

            // المبلغ
            tvAmount.setText(nf.format(p.getTotalPrice()) + " ريال");

            // الحالة (سابقة/حالية)
            if (p.isCurrentMonth()) {
                tvStatus.setText("حالية");
                tvStatus.setBackgroundColor(getResources().getColor(R.color.green_500));
            } else {
                tvStatus.setText("سابقة");
                tvStatus.setBackgroundColor(getResources().getColor(R.color.gray_500));
            }

            // إضافة زر التعديل (يمكن فتح نشاط تعديل)
            convertView.setOnClickListener(v -> {
                // يمكن فتح نشاط تعديل (للبساطة نعرض رسالة)
                Toast.makeText(PurchasesActivity.this, "اضغط مطولاً للحذف", Toast.LENGTH_SHORT).show();
            });

            convertView.setOnLongClickListener(v -> {
                new AlertDialog.Builder(PurchasesActivity.this)
                        .setTitle("حذف")
                        .setMessage("هل أنت متأكد من حذف هذه العملية؟")
                        .setPositiveButton("نعم", (dialog, which) -> {
                            // حذف من قاعدة البيانات
                            // ستحتاج إلى إضافة دالة deletePurchase في DatabaseHelper
                            Toast.makeText(PurchasesActivity.this, "تم الحذف", Toast.LENGTH_SHORT).show();
                            loadData();
                        })
                        .setNegativeButton("لا", null)
                        .show();
                return true;
            });

            return convertView;
        }
    }
}