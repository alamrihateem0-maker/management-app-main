package com.management.activities;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.management.R;
import com.management.database.DatabaseHelper;
import com.management.models.Tenant;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BrowseTenantsActivity extends AppCompatActivity {

    private ListView listView;
    private EditText etSearch;
    private DatabaseHelper dbHelper;
    private List<Tenant> allTenants;
    private List<Tenant> filteredTenants;
    private TenantsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browse_tenants);

        // زر الرجوع
        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);
        listView = findViewById(R.id.list_tenants_browse);
        etSearch = findViewById(R.id.et_search);

        allTenants = dbHelper.getAllTenants();
        if (allTenants.isEmpty()) {
            Toast.makeText(this, "لا يوجد مستأجرين لعرضهم", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        filteredTenants = new ArrayList<>(allTenants);
        adapter = new TenantsAdapter();
        listView.setAdapter(adapter);

        // البحث
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterTenants(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // النقر العادي: فتح تفاصيل المستأجر
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Tenant selected = filteredTenants.get(position);
            Intent intent = new Intent(BrowseTenantsActivity.this, TenantReadingsActivity.class);
            intent.putExtra("tenant_id", selected.getId());
            intent.putExtra("tenant_name", selected.getName());
            startActivity(intent);
        });

        // ========== الضغط المطول: عرض خيار التعديل ==========
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            Tenant selected = filteredTenants.get(position);
            showEditOptionsDialog(selected);
            return true; // يعني أن الحدث تم معالجته
        });
    }

    // ========== عرض خيارات التعديل ==========
    private void showEditOptionsDialog(Tenant tenant) {
        String[] options = {"✏️ تعديل بيانات المستأجر"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("اختر إجراء");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                showEditTenantDialog(tenant);
            }
        });
        builder.show();
    }

    // ========== عرض واجهة تعديل المستأجر ==========
    private void showEditTenantDialog(Tenant tenant) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("تعديل بيانات المستأجر");

        // تحميل التخطيط المخصص
        View view = getLayoutInflater().inflate(R.layout.dialog_edit_tenant, null);
        builder.setView(view);

        // ربط الحقول
        EditText etName = view.findViewById(R.id.et_edit_name);
        EditText etPhone = view.findViewById(R.id.et_edit_phone);
        EditText etWhatsapp = view.findViewById(R.id.et_edit_whatsapp);

        // تعبئة البيانات الحالية
        etName.setText(tenant.getName());
        etPhone.setText(tenant.getPhone());
        etWhatsapp.setText(tenant.getWhatsapp());

        builder.setPositiveButton("حفظ", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String whatsapp = etWhatsapp.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(this, "الاسم مطلوب", Toast.LENGTH_SHORT).show();
                return;
            }

            // تحديث في قاعدة البيانات
            dbHelper.updateTenant(tenant.getId(), name, phone, whatsapp);

            // تحديث القائمة
            loadTenants();
            Toast.makeText(this, "تم تحديث بيانات المستأجر", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("إلغاء", null);
        builder.show();
    }

    private void filterTenants(String query) {
        filteredTenants.clear();
        if (query.isEmpty()) {
            filteredTenants.addAll(allTenants);
        } else {
            String lowerQuery = query.toLowerCase();
            for (Tenant t : allTenants) {
                if (t.getName().toLowerCase().contains(lowerQuery)) {
                    filteredTenants.add(t);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void loadTenants() {
        allTenants = dbHelper.getAllTenants();
        filteredTenants = new ArrayList<>(allTenants);
        adapter.notifyDataSetChanged();
    }

    // ========== محول القائمة ==========
    private class TenantsAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return filteredTenants.size();
        }

        @Override
        public Object getItem(int position) {
            return filteredTenants.get(position);
        }

        @Override
        public long getItemId(int position) {
            return filteredTenants.get(position).getId();
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.item_tenant_browse, parent, false);
            }

            Tenant tenant = filteredTenants.get(position);
            NumberFormat nf = NumberFormat.getInstance();

            TextView tvInitial = convertView.findViewById(R.id.tv_tenant_initial);
            TextView tvName = convertView.findViewById(R.id.tv_tenant_name);
            TextView tvDetails = convertView.findViewById(R.id.tv_tenant_details);
            TextView tvDue = convertView.findViewById(R.id.tv_total_due);
            TextView tvPaid = convertView.findViewById(R.id.tv_total_paid);
            TextView tvRemaining = convertView.findViewById(R.id.tv_remaining);

            String name = tenant.getName();
            if (name != null && !name.isEmpty()) {
                tvInitial.setText(String.valueOf(name.charAt(0)).toUpperCase());
            } else {
                tvInitial.setText("?");
            }

            tvName.setText(name);
            tvDetails.setText("شقة " + tenant.getTenantNumber());

            int totalDue = dbHelper.getTotalDueForTenantAllTime(tenant.getId());
            int totalPaid = dbHelper.getTotalPaidForTenantAllTime(tenant.getId());
            int totalRemaining = dbHelper.getTotalDebtForTenantAllTime(tenant.getId());

            tvDue.setText(nf.format(totalDue) + " ريال");
            tvPaid.setText(nf.format(totalPaid) + " ريال");
            tvRemaining.setText(nf.format(totalRemaining) + " ريال");

            return convertView;
        }
    }
}