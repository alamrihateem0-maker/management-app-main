package com.management.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.management.R;

public class SettingsActivity extends AppCompatActivity {

    private static final String TAG = "SettingsActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_settings);

            // زر الرجوع
            findViewById(R.id.toolbar).setOnClickListener(v -> finish());

            // تعريف البطاقات
            CardView btnAddTenant = findViewById(R.id.btn_add_tenant_settings);
            CardView btnGeneral = findViewById(R.id.btn_general_prices);
            CardView btnCustomize = findViewById(R.id.btn_customize_prices);
            CardView btnDelete = findViewById(R.id.btn_delete_account);
            CardView btnChangePassword = findViewById(R.id.btn_change_password);
            CardView btnContact = findViewById(R.id.btn_contact_settings);
            CardView btnDebts = findViewById(R.id.btn_manage_debts);
            CardView btnBackup = findViewById(R.id.btn_backup);
            CardView btnPurchasePrices = findViewById(R.id.btn_purchase_prices);
            CardView btnExportImport = findViewById(R.id.btn_export_import);

            // ربط الأزرار بالأنشطة مع معالجة الأخطاء
            if (btnAddTenant != null) {
                btnAddTenant.setOnClickListener(v -> 
                    startActivitySafely(AddTenantActivity.class, "إضافة شقة"));
            } else { Log.e(TAG, "btn_add_tenant_settings not found"); }

            if (btnGeneral != null) {
                btnGeneral.setOnClickListener(v -> 
                    startActivitySafely(GeneralPricesActivity.class, "الأسعار العامة"));
            } else { Log.e(TAG, "btn_general_prices not found"); }

            if (btnCustomize != null) {
                btnCustomize.setOnClickListener(v -> 
                    startActivitySafely(CustomizePricesActivity.class, "تخصيص الأسعار"));
            } else { Log.e(TAG, "btn_customize_prices not found"); }

            if (btnDelete != null) {
                btnDelete.setOnClickListener(v -> 
                    startActivitySafely(DeleteTenantActivity.class, "حذف حساب"));
            } else { Log.e(TAG, "btn_delete_account not found"); }

            if (btnChangePassword != null) {
                btnChangePassword.setOnClickListener(v -> 
                    startActivitySafely(ChangePasswordActivity.class, "تغيير كلمة المرور"));
            } else { Log.e(TAG, "btn_change_password not found"); }

            if (btnContact != null) {
                btnContact.setOnClickListener(v -> 
                    startActivitySafely(ContactSettingsActivity.class, "أرقام التواصل"));
            } else { Log.e(TAG, "btn_contact_settings not found"); }

            if (btnDebts != null) {
                btnDebts.setOnClickListener(v -> 
                    startActivitySafely(ManageDebtsActivity.class, "إدارة المتأخرات"));
            } else { Log.e(TAG, "btn_manage_debts not found"); }

            if (btnBackup != null) {
                btnBackup.setOnClickListener(v -> 
                    startActivitySafely(BackupActivity.class, "نسخ احتياطي"));
            } else { Log.e(TAG, "btn_backup not found"); }

            if (btnPurchasePrices != null) {
                btnPurchasePrices.setOnClickListener(v -> 
                    startActivitySafely(PurchasePricesActivity.class, "أسعار المشتريات"));
            } else { Log.e(TAG, "btn_purchase_prices not found"); }

            if (btnExportImport != null) {
                btnExportImport.setOnClickListener(v -> 
                    startActivitySafely(ExportImportActivity.class, "تصدير/استيراد"));
            } else { Log.e(TAG, "btn_export_import not found"); }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "خطأ في فتح الإعدادات: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void startActivitySafely(Class<?> activityClass, String activityName) {
        try {
            startActivity(new Intent(SettingsActivity.this, activityClass));
        } catch (Exception e) {
            Log.e(TAG, "Error opening " + activityName, e);
            Toast.makeText(this, "خطأ في فتح " + activityName + ": " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}