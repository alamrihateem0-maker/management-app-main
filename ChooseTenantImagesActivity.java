package com.management.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.management.R;
import com.management.database.DatabaseHelper;
import com.management.models.Tenant;
import java.util.List;

public class ChooseTenantImagesActivity extends AppCompatActivity {

    private ListView listView;
    private DatabaseHelper dbHelper;
    private List<Tenant> tenants;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choose_tenant_images);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);
        listView = findViewById(R.id.list_tenants_images);

        tenants = dbHelper.getAllTenants();
        if (tenants.isEmpty()) {
            Toast.makeText(this, "لا يوجد مستأجرين مضافين", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String[] items = new String[tenants.size()];
        for (int i = 0; i < tenants.size(); i++) {
            Tenant t = tenants.get(i);
            items[i] = t.getName() + " - شقة " + t.getTenantNumber();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Tenant selected = tenants.get(position);
            Intent intent = new Intent(ChooseTenantImagesActivity.this, MeterImagesActivity.class);
            intent.putExtra("tenant_id", selected.getId());
            intent.putExtra("tenant_name", selected.getName());
            startActivity(intent);
        });
    }
}