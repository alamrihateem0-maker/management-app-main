package com.management.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.management.R;
import com.management.database.DatabaseHelper;
import com.management.models.ManualDebt;
import com.management.models.Tenant;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ManageDebtsActivity extends AppCompatActivity {

    private Spinner spinnerTenant;
    private ListView listView;
    private TextView tvTotalDebts, tvSelectedTenantInfo;
    private FloatingActionButton fabAdd;
    private DatabaseHelper dbHelper;
    private List<Tenant> tenants;
    private List<ManualDebt> currentDebts;
    private int selectedTenantId = -1;
    private DebtAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_debts);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);

        spinnerTenant = findViewById(R.id.spinner_tenant);
        listView = findViewById(R.id.list_debts);
        tvTotalDebts = findViewById(R.id.tv_total_debts);
        tvSelectedTenantInfo = findViewById(R.id.tv_selected_tenant_info);
        fabAdd = findViewById(R.id.fab_add_debt);

        // تحميل المستأجرين
        tenants = dbHelper.getAllTenants();
        String[] tenantNames = new String[tenants.size() + 1];
        tenantNames[0] = "-- اختر مستأجر --";
        for (int i = 0; i < tenants.size(); i++) {
            Tenant t = tenants.get(i);
            tenantNames[i + 1] = t.getName() + " - شقة " + t.getTenantNumber();
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, tenantNames);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTenant.setAdapter(spinnerAdapter);

        spinnerTenant.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    selectedTenantId = -1;
                    currentDebts = new ArrayList<>();
                    tvSelectedTenantInfo.setVisibility(View.GONE);
                } else {
                    selectedTenantId = tenants.get(position - 1).getId();
                    String phone = tenants.get(position - 1).getPhone();
                    tvSelectedTenantInfo.setText("هاتف: " + (phone.isEmpty() ? "غير متوفر" : phone));
                    tvSelectedTenantInfo.setVisibility(View.VISIBLE);
                    loadDebts();
                }
                updateList();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        fabAdd.setOnClickListener(v -> {
            if (selectedTenantId == -1) {
                Toast.makeText(this, "اختر مستأجر أولاً", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(ManageDebtsActivity.this, AddDebtActivity.class);
            intent.putExtra("tenant_id", selectedTenantId);
            intent.putExtra("tenant_name", getTenantName(selectedTenantId));
            startActivity(intent);
        });
    }

    private String getTenantName(int id) {
        for (Tenant t : tenants) {
            if (t.getId() == id) return t.getName();
        }
        return "";
    }

    private void loadDebts() {
        currentDebts = dbHelper.getAllManualDebtsForTenant(selectedTenantId);
    }

    private void updateList() {
        adapter = new DebtAdapter();
        listView.setAdapter(adapter);

        // حساب وعرض إجمالي المتأخرات
        int total = 0;
        for (ManualDebt d : currentDebts) {
            total += d.getAmount();
        }
        NumberFormat nf = NumberFormat.getInstance();
        tvTotalDebts.setText(nf.format(total) + " ريال");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (selectedTenantId != -1) {
            loadDebts();
            updateList();
        }
    }

    private class DebtAdapter extends android.widget.BaseAdapter {
        @Override
        public int getCount() {
            return currentDebts.size();
        }

        @Override
        public Object getItem(int position) {
            return currentDebts.get(position);
        }

        @Override
        public long getItemId(int position) {
            return currentDebts.get(position).getId();
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.item_debt, parent, false);
            }

            ManualDebt debt = currentDebts.get(position);
            String[] monthNames = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                    "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};
            TextView tvInfo = convertView.findViewById(R.id.tv_debt_info);
            tvInfo.setText(monthNames[debt.getMonth()-1] + " " + debt.getYear());

            TextView tvAmount = convertView.findViewById(R.id.tv_debt_amount);
            NumberFormat nf = NumberFormat.getInstance();
            tvAmount.setText(nf.format(debt.getAmount()) + " ريال");

            TextView tvDesc = convertView.findViewById(R.id.tv_debt_desc);
            if (debt.getDescription() != null && !debt.getDescription().isEmpty()) {
                tvDesc.setText(debt.getDescription());
                tvDesc.setVisibility(View.VISIBLE);
            } else {
                tvDesc.setVisibility(View.GONE);
            }

            Button btnDelete = convertView.findViewById(R.id.btn_delete);
            btnDelete.setOnClickListener(v -> {
                new AlertDialog.Builder(ManageDebtsActivity.this)
                        .setTitle("تأكيد الحذف")
                        .setMessage("هل أنت متأكد من حذف هذه المتأخرات؟")
                        .setPositiveButton("نعم", (dialog, which) -> {
                            dbHelper.deleteManualDebt(debt.getId());
                            loadDebts();
                            updateList();
                        })
                        .setNegativeButton("لا", null)
                        .show();
            });

            return convertView;
        }
    }
}