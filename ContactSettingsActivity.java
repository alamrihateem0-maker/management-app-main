package com.management.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.management.R;
import com.management.database.DatabaseHelper;

public class ContactSettingsActivity extends AppCompatActivity {

    private EditText etComplaints, etManager, etGuard;
    private Button btnSave;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_settings);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);

        etComplaints = findViewById(R.id.et_complaints);
        etManager = findViewById(R.id.et_manager);
        etGuard = findViewById(R.id.et_guard);
        btnSave = findViewById(R.id.btn_save);

        // تحميل الأرقام الحالية
        String[] contacts = dbHelper.getContactNumbers();
        etComplaints.setText(contacts[0]);
        etManager.setText(contacts[1]);
        etGuard.setText(contacts[2]);

        btnSave.setOnClickListener(v -> {
            String complaints = etComplaints.getText().toString().trim();
            String manager = etManager.getText().toString().trim();
            String guard = etGuard.getText().toString().trim();

            dbHelper.updateContactNumbers(complaints, manager, guard);
            Toast.makeText(this, "تم حفظ الأرقام", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}