package com.management;

import com.management.R;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.management.activities.BrowseTenantsActivity;
import com.management.activities.ChooseTenantExportActivity;
import com.management.activities.ChooseTenantImagesActivity;
import com.management.activities.ChooseTenantMonthReadingActivity;
import com.management.activities.ChooseTenantPaymentActivity;
import com.management.activities.ExpensesMainActivity;
import com.management.activities.SettingsActivity;
import com.management.activities.SummaryActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ربط البطاقات
        CardView cardSettings = findViewById(R.id.card_settings);
        CardView cardMonthly = findViewById(R.id.card_monthly);
        CardView cardBrowse = findViewById(R.id.card_browse);
        CardView cardExport = findViewById(R.id.card_export);
        CardView cardMeterImages = findViewById(R.id.card_meter_images);
        CardView cardSummary = findViewById(R.id.card_summary);
        CardView cardExpenses = findViewById(R.id.card_expenses);
        CardView cardPayments = findViewById(R.id.card_payments);

        cardSettings.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SettingsActivity.class)));
        cardMonthly.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ChooseTenantMonthReadingActivity.class)));
        cardBrowse.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, BrowseTenantsActivity.class)));
        cardExport.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ChooseTenantExportActivity.class)));
        cardMeterImages.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ChooseTenantImagesActivity.class)));
        cardSummary.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SummaryActivity.class)));
        // تعديل: ربط زر المصروفات بالنشاط الجديد ExpensesMainActivity
        cardExpenses.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ExpensesMainActivity.class)));
        cardPayments.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ChooseTenantPaymentActivity.class)));

        // معالج النقر على رقم المطور (لفتح الاتصال)
        TextView tvDeveloperNumber = findViewById(R.id.tv_developer_number);
        tvDeveloperNumber.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:779483006"));
                startActivity(intent);
            }
        });
    }
}