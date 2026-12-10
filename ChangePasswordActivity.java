package com.management.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.management.R;

public class ChangePasswordActivity extends AppCompatActivity {

    private EditText etCurrentPassword, etNewPassword, etConfirmPassword;
    private Button btnChange;
    private TextView tvMessage;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        // Toolbar back button
        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        prefs = getSharedPreferences("login", MODE_PRIVATE);

        etCurrentPassword = findViewById(R.id.et_current_password);
        etNewPassword = findViewById(R.id.et_new_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnChange = findViewById(R.id.btn_change_password);
        tvMessage = findViewById(R.id.tv_message);

        btnChange.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changePassword();
            }
        });
    }

    private void changePassword() {
        String current = etCurrentPassword.getText().toString().trim();
        String newPass = etNewPassword.getText().toString().trim();
        String confirm = etConfirmPassword.getText().toString().trim();

        // التحقق من الحقول الفارغة
        if (TextUtils.isEmpty(current) || TextUtils.isEmpty(newPass) || TextUtils.isEmpty(confirm)) {
            showMessage("الرجاء ملء جميع الحقول", false);
            return;
        }

        // التحقق من صحة كلمة المرور الحالية
        String savedPassword = prefs.getString("password_main", "2026");
        if (!current.equals(savedPassword)) {
            showMessage("كلمة المرور الحالية غير صحيحة", false);
            return;
        }

        // التحقق من تطابق كلمة المرور الجديدة مع تأكيدها
        if (!newPass.equals(confirm)) {
            showMessage("كلمة المرور الجديدة وتأكيدها غير متطابقين", false);
            return;
        }

        // التحقق من طول كلمة المرور (اختياري)
        if (newPass.length() < 4) {
            showMessage("كلمة المرور يجب أن تكون 4 أحرف على الأقل", false);
            return;
        }

        // حفظ كلمة المرور الجديدة
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("password_main", newPass);
        editor.apply();

        showMessage("تم تغيير كلمة المرور بنجاح", true);

        // مسح الحقول
        etCurrentPassword.setText("");
        etNewPassword.setText("");
        etConfirmPassword.setText("");

        // العودة بعد ثانيتين
        etCurrentPassword.postDelayed(new Runnable() {
            @Override
            public void run() {
                finish();
            }
        }, 2000);
    }

    private void showMessage(String message, boolean isSuccess) {
        tvMessage.setText(message);
        tvMessage.setVisibility(View.VISIBLE);
        if (isSuccess) {
            tvMessage.setTextColor(ContextCompat.getColor(this, R.color.colorPaid));
            tvMessage.setBackgroundResource(R.drawable.success_message_bg);
        } else {
            tvMessage.setTextColor(ContextCompat.getColor(this, R.color.colorUnpaid));
            tvMessage.setBackgroundResource(R.drawable.error_message_bg);
        }
    }
}