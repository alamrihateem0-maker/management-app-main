package com.management.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.management.R;
import com.management.MainActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvError, tvDeveloperContact;

    private final String USERNAME_MAIN = "صدام";
    private final String USERNAME_BACKUP = "حطيم";
    private final String PASSWORD_BACKUP = "7144";

    private int failedAttempts = 0;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        prefs = getSharedPreferences("login", MODE_PRIVATE);

        // لا نحفظ حالة تسجيل الدخول (يطلب في كل مرة)

        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvError = findViewById(R.id.tv_error);
        tvDeveloperContact = findViewById(R.id.tv_developer_contact);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = etUsername.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
                    showError("الرجاء إدخال اسم المستخدم وكلمة المرور");
                    return;
                }

                // التحقق من كلمة المرور الرئيسية (المخزنة في SharedPreferences)
                String savedPassword = prefs.getString("password_main", "2026"); // القيمة الافتراضية 2026

                if (username.equals(USERNAME_MAIN) && password.equals(savedPassword)) {
                    // دخول ناجح للمستخدم الرئيسي
                    startMainActivity();
                } else if (username.equals(USERNAME_BACKUP) && password.equals(PASSWORD_BACKUP)) {
                    // دخول ناجح للمستخدم الاحتياطي
                    startMainActivity();
                } else {
                    failedAttempts++;
                    if (failedAttempts >= 2) {
                        tvDeveloperContact.setVisibility(View.VISIBLE);
                    }
                    showError("اسم المستخدم أو كلمة المرور غير صحيحة");
                }
            }
        });
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }

    private void startMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}