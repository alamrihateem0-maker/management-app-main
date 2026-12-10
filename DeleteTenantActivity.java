package com.management.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.management.R;
import com.management.database.DatabaseHelper;
import com.management.models.Tenant;

import java.util.ArrayList;
import java.util.List;

public class DeleteTenantActivity extends AppCompatActivity {

    private ListView listView;
    private DatabaseHelper dbHelper;
    private List<Tenant> tenants;
    private TenantAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_delete_tenant);
            
            // التحقق من وجود toolbar وربط زر العودة
            View toolbar = findViewById(R.id.toolbar);
            if (toolbar != null) {
                toolbar.setOnClickListener(v -> finish());
            } else {
                // إذا لم يوجد toolbar، نستخدم زر العودة الافتراضي
                // لا نفعل شيئاً
            }

            dbHelper = new DatabaseHelper(this);
            listView = findViewById(R.id.list_delete_tenants);
            
            if (listView == null) {
                throw new NullPointerException("ListView not found in layout");
            }

            loadTenants();

        } catch (Exception e) {
            e.printStackTrace();
            // عرض رسالة خطأ للمستخدم قبل إنهاء النشاط
            showErrorAndFinish("خطأ في تهيئة الشاشة: " + e.getMessage());
        }
    }

    private void loadTenants() {
        try {
            tenants = dbHelper.getAllTenants();
            if (tenants == null) {
                tenants = new ArrayList<>();
            }
            adapter = new TenantAdapter();
            listView.setAdapter(adapter);
            
            // إذا كانت القائمة فارغة، نعرض رسالة
            if (tenants.isEmpty()) {
                Toast.makeText(this, "لا يوجد مستأجرين لحذفهم", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAndFinish("خطأ في تحميل المستأجرين: " + e.getMessage());
        }
    }

    private void showErrorAndFinish(String message) {
        // عرض رسالة الخطأ ثم إنهاء النشاط
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        // استخدام Handler لتأخير الإنهاء قليلاً حتى تظهر الرسالة
        new Handler(Looper.getMainLooper()).postDelayed(this::finish, 1500);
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
            try {
                if (convertView == null) {
                    convertView = LayoutInflater.from(DeleteTenantActivity.this)
                            .inflate(R.layout.item_delete_tenant, parent, false);
                }

                Tenant tenant = tenants.get(position);

                TextView tvName = convertView.findViewById(R.id.tv_tenant_name);
                TextView tvDetails = convertView.findViewById(R.id.tv_tenant_details);
                Button btnDelete = convertView.findViewById(R.id.btn_delete);

                if (tvName != null) tvName.setText(tenant.getName());
                if (tvDetails != null) tvDetails.setText("شقة " + tenant.getTenantNumber() + " | هاتف: " + tenant.getPhone());

                if (btnDelete != null) {
                    btnDelete.setOnClickListener(v -> {
                        new AlertDialog.Builder(DeleteTenantActivity.this)
                                .setTitle("تأكيد الحذف")
                                .setMessage("هل أنت متأكد من حذف " + tenant.getName() + "؟")
                                .setPositiveButton("نعم", (dialog, which) -> {
                                    try {
                                        dbHelper.deleteTenant(tenant.getId());
                                        tenants.remove(position);
                                        notifyDataSetChanged();
                                        Toast.makeText(DeleteTenantActivity.this, "تم الحذف", Toast.LENGTH_SHORT).show();
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                        Toast.makeText(DeleteTenantActivity.this, "خطأ في الحذف: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                    }
                                })
                                .setNegativeButton("لا", null)
                                .show();
                    });
                }

                return convertView;
            } catch (Exception e) {
                e.printStackTrace();
                // إذا فشل إنشاء العنصر، نعيد عرض فارغ
                return new View(DeleteTenantActivity.this);
            }
        }
    }
}