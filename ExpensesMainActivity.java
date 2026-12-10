package com.management.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.management.R;

public class ExpensesMainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_expenses_main);

            findViewById(R.id.toolbar).setOnClickListener(v -> finish());

            CardView cardPurchases = findViewById(R.id.card_purchases);
            CardView cardExpenses = findViewById(R.id.card_expenses);

            cardPurchases.setOnClickListener(v -> {
                try {
                    startActivity(new Intent(ExpensesMainActivity.this, PurchasesActivity.class));
                } catch (Exception e) {
                    Toast.makeText(this, "خطأ في فتح المشتريات: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });

            cardExpenses.setOnClickListener(v -> {
                try {
                    startActivity(new Intent(ExpensesMainActivity.this, ExpensesActivity.class));
                } catch (Exception e) {
                    Toast.makeText(this, "خطأ في فتح المصروفات: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "خطأ في فتح المصروفات: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }
}