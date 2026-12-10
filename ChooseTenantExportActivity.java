package com.management.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.management.R;
import com.management.database.DatabaseHelper;
import com.management.models.Tenant;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ChooseTenantExportActivity extends AppCompatActivity {

    private ListView listView;
    private EditText etSearch;
    private DatabaseHelper dbHelper;
    private List<Tenant> allTenants;
    private List<Tenant> filteredTenants;
    private TenantsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choose_tenant_export);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);
        listView = findViewById(R.id.list_tenants_export);
        etSearch = findViewById(R.id.et_search);

        allTenants = dbHelper.getAllTenants();
        if (allTenants.isEmpty()) {
            Toast.makeText(this, "لا يوجد مستأجرين", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        filteredTenants = new ArrayList<>(allTenants);
        adapter = new TenantsAdapter();
        listView.setAdapter(adapter);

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

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Tenant selected = filteredTenants.get(position);
            Intent intent = new Intent(ChooseTenantExportActivity.this, ChooseYearMonthExportActivity.class);
            intent.putExtra("tenant_id", selected.getId());
            intent.putExtra("tenant_name", selected.getName());
            startActivity(intent);
        });
    }

    private void filterTenants(String query) {
        filteredTenants.clear();
        if (query.isEmpty()) {
            filteredTenants.addAll(allTenants);
        } else {
            for (Tenant t : allTenants) {
                if (t.getName().toLowerCase().contains(query.toLowerCase())) {
                    filteredTenants.add(t);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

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

            // تعيين الحرف الأول من الاسم
            String name = tenant.getName();
            if (name != null && !name.isEmpty()) {
                tvInitial.setText(String.valueOf(name.charAt(0)).toUpperCase());
            } else {
                tvInitial.setText("?");
            }

            tvName.setText(name);
            tvDetails.setText("شقة " + tenant.getTenantNumber());

            // حساب الإجماليات لجميع الشهور (نفس الدوال المستخدمة في BrowseTenantsActivity)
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