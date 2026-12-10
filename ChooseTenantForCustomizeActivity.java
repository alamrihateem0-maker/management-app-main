package com.management.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import com.management.R;
import com.management.database.DatabaseHelper;
import com.management.models.Tenant;
import java.util.List;

public class ChooseTenantForCustomizeActivity extends AppCompatActivity {

    private ListView listView;
    private DatabaseHelper dbHelper;
    private List<Tenant> tenants;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choose_tenant_customize);

        dbHelper = new DatabaseHelper(this);
        listView = findViewById(R.id.list_tenants);

        tenants = dbHelper.getAllTenants();
        String[] names = new String[tenants.size()];
        for (int i = 0; i < tenants.size(); i++) {
            Tenant t = tenants.get(i);
            names[i] = t.getName() + " - شقة " + t.getTenantNumber();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Tenant selected = tenants.get(position);
            Intent intent = new Intent(ChooseTenantForCustomizeActivity.this, CustomizeTenantPricesActivity.class);
            intent.putExtra("tenant_id", selected.getId());
            intent.putExtra("tenant_name", selected.getName());
            startActivity(intent);
        });
    }
}