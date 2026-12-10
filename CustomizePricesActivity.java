package com.management.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.management.R;
import com.management.database.DatabaseHelper;
import com.management.models.Tenant;
import java.util.List;

public class CustomizePricesActivity extends AppCompatActivity {

    private ListView listView;
    private DatabaseHelper dbHelper;
    private List<Tenant> tenants;
    private TenantAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customize_prices);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);
        listView = findViewById(R.id.list_tenants);

        tenants = dbHelper.getAllTenants();
        adapter = new TenantAdapter();
        listView.setAdapter(adapter);
    }

    private class TenantAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return tenants.size();
        }

        @Override
        public Object getItem(int position) {
            return tenants.get(position);
        }

        @Override
        public long getItemId(int position) {
            return tenants.get(position).getId();
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(CustomizePricesActivity.this)
                        .inflate(R.layout.item_customize_price, parent, false);
            }

            Tenant tenant = tenants.get(position);
            double[] general = dbHelper.getGeneralPrices();
            double[] special = dbHelper.getSpecialPrices(tenant.getId());

            TextView tvName = convertView.findViewById(R.id.tv_tenant_name);
            TextView tvDetails = convertView.findViewById(R.id.tv_tenant_details);
            EditText etRent = convertView.findViewById(R.id.et_rent);
            EditText etWater = convertView.findViewById(R.id.et_water);
            EditText etElec = convertView.findViewById(R.id.et_elec);
            EditText etClean = convertView.findViewById(R.id.et_clean);
            Button btnSave = convertView.findViewById(R.id.btn_save);

            tvName.setText(tenant.getName());
            tvDetails.setText("شقة " + tenant.getTenantNumber());

            // تعبئة الحقول بالأسعار الحالية (خاصة أو عامة)
            if (special != null) {
                etRent.setText(String.valueOf((int) special[0]));
                etWater.setText(String.valueOf(special[1]));
                etElec.setText(String.valueOf((int) special[2]));
                etClean.setText(String.valueOf((int) special[3]));
            } else {
                etRent.setText(String.valueOf((int) general[0]));
                etWater.setText(String.valueOf(general[1]));
                etElec.setText(String.valueOf((int) general[2]));
                etClean.setText(String.valueOf((int) general[3]));
            }

            btnSave.setOnClickListener(v -> {
                String rentStr = etRent.getText().toString().trim();
                String waterStr = etWater.getText().toString().trim();
                String elecStr = etElec.getText().toString().trim();
                String cleanStr = etClean.getText().toString().trim();

                if (rentStr.isEmpty() || waterStr.isEmpty() || elecStr.isEmpty() || cleanStr.isEmpty()) {
                    Toast.makeText(CustomizePricesActivity.this, "املأ جميع الحقول", Toast.LENGTH_SHORT).show();
                    return;
                }

                double rent = Double.parseDouble(rentStr);
                double water = Double.parseDouble(waterStr);
                double elec = Double.parseDouble(elecStr);
                double clean = Double.parseDouble(cleanStr);

                dbHelper.setSpecialPrices(tenant.getId(), rent, water, elec, clean);
                Toast.makeText(CustomizePricesActivity.this, "تم حفظ الأسعار", Toast.LENGTH_SHORT).show();
            });

            return convertView;
        }
    }
}