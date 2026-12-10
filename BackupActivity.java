package com.management.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.management.R;
import com.management.database.DatabaseHelper;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.channels.FileChannel;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BackupActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 200;
    private static final int REQUEST_CODE_DRIVE_PICK = 201;
    private static final int REQUEST_CODE_CREATE_DOCUMENT = 202; // لإنشاء ملف جديد
    private static final int REQUEST_CODE_OPEN_DOCUMENT = 203;   // لفتح ملف موجود

    private TextView tvStatus;
    private CardView btnLocalBackup, btnLocalRestore, btnDriveBackup, btnDriveRestore;
    private DatabaseHelper dbHelper;
    private File currentDB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_backup);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);
        currentDB = getDatabasePath("Emanage.db");

        tvStatus = findViewById(R.id.tv_status);
        btnLocalBackup = findViewById(R.id.btn_local_backup);
        btnLocalRestore = findViewById(R.id.btn_local_restore);
        btnDriveBackup = findViewById(R.id.btn_drive_backup);
        btnDriveRestore = findViewById(R.id.btn_drive_restore);

        btnLocalBackup.setOnClickListener(v -> checkPermissionAndPerform(ACTION_LOCAL_BACKUP));
        btnLocalRestore.setOnClickListener(v -> checkPermissionAndPerform(ACTION_LOCAL_RESTORE));
        btnDriveBackup.setOnClickListener(v -> checkPermissionAndPerform(ACTION_DRIVE_BACKUP));
        btnDriveRestore.setOnClickListener(v -> checkPermissionAndPerform(ACTION_DRIVE_RESTORE));
    }

    private static final int ACTION_LOCAL_BACKUP = 1;
    private static final int ACTION_LOCAL_RESTORE = 2;
    private static final int ACTION_DRIVE_BACKUP = 3;
    private static final int ACTION_DRIVE_RESTORE = 4;
    private int currentAction = 0;

    private void checkPermissionAndPerform(int action) {
        currentAction = action;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {
                performAction();
            } else {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                        PERMISSION_REQUEST_CODE);
            }
        } else {
            performAction();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                performAction();
            } else {
                Toast.makeText(this, "الإذن مطلوب للمتابعة", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void performAction() {
        switch (currentAction) {
            case ACTION_LOCAL_BACKUP:
                performLocalBackup();
                break;
            case ACTION_LOCAL_RESTORE:
                performLocalRestore();
                break;
            case ACTION_DRIVE_BACKUP:
                performDriveBackup();
                break;
            case ACTION_DRIVE_RESTORE:
                performDriveRestore();
                break;
        }
    }

    // ========== النسخ الاحتياطي المحلي مع اختيار المستخدم للمكان واسم الملف ==========
    private void performLocalBackup() {
        try {
            if (!currentDB.exists()) {
                tvStatus.setText("قاعدة البيانات غير موجودة!");
                return;
            }

            // إنشاء اسم افتراضي للملف
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String fileName = "Emanage_backup_" + timeStamp + ".db";

            // فتح نظام الملفات ليختار المستخدم المكان
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/octet-stream");
            intent.putExtra(Intent.EXTRA_TITLE, fileName);

            startActivityForResult(intent, REQUEST_CODE_CREATE_DOCUMENT);
        } catch (Exception e) {
            e.printStackTrace();
            tvStatus.setText("خطأ في التصدير: " + e.getMessage());
        }
    }

    // ========== استعادة محلية مع اختيار الملف ==========
    private void performLocalRestore() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        startActivityForResult(intent, REQUEST_CODE_OPEN_DOCUMENT);
    }

    // ========== النسخ الاحتياطي إلى Drive ==========
    private void performDriveBackup() {
        try {
            if (!currentDB.exists()) {
                tvStatus.setText("قاعدة البيانات غير موجودة!");
                return;
            }

            // إنشاء ملف مؤقت
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            File tempFile = new File(getExternalCacheDir(), "Emanage_backup_" + timeStamp + ".db");
            copyFile(currentDB, tempFile);

            // مشاركة الملف عبر Intent (يمكن للمستخدم اختيار Drive)
            Uri fileUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", tempFile);
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/octet-stream");
            shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            // نرشح Drive إذا كان متاحاً (ولكن نترك المستخدم يختار)
            startActivity(Intent.createChooser(shareIntent, "احفظ في Drive أو أي تطبيق آخر"));

            tvStatus.setText("تم تجهيز الملف. اختر Drive لحفظه.");
        } catch (Exception e) {
            e.printStackTrace();
            tvStatus.setText("خطأ في التصدير: " + e.getMessage());
        }
    }

    // ========== استعادة من Drive (نفتح متصفح الملفات الذي يمكنه الوصول إلى Drive) ==========
    private void performDriveRestore() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        // نضيف هذا الخيار لفتح Drive مباشرة إذا كان مثبتاً (اختياري)
        intent.putExtra(Intent.EXTRA_TITLE, "اختر ملف قاعدة البيانات من Drive");
        startActivityForResult(intent, REQUEST_CODE_DRIVE_PICK);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri == null) return;

            switch (requestCode) {
                case REQUEST_CODE_CREATE_DOCUMENT:
                    // المستخدم اختار مكاناً لإنشاء ملف النسخ الاحتياطي
                    saveBackupToUri(uri);
                    break;
                case REQUEST_CODE_OPEN_DOCUMENT:
                case REQUEST_CODE_DRIVE_PICK:
                    // المستخدم اختار ملفاً للاستعادة
                    restoreFromUri(uri);
                    break;
            }
        }
    }

    private void saveBackupToUri(Uri uri) {
        try {
            // نسخ قاعدة البيانات إلى الموقع الذي اختاره المستخدم
            OutputStream outputStream = getContentResolver().openOutputStream(uri);
            if (outputStream == null) {
                tvStatus.setText("لا يمكن الكتابة إلى هذا الموقع");
                return;
            }

            FileInputStream inputStream = new FileInputStream(currentDB);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.close();
            inputStream.close();

            tvStatus.setText("تم حفظ النسخة الاحتياطية بنجاح.");
            Toast.makeText(this, "تم الحفظ", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            tvStatus.setText("خطأ في الحفظ: " + e.getMessage());
        }
    }

    private void restoreFromUri(Uri uri) {
        try {
            // عمل نسخة احتياطية من قاعدة البيانات الحالية أولاً
            backupCurrentDB();

            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) {
                tvStatus.setText("لا يمكن فتح الملف");
                return;
            }

            FileOutputStream outputStream = new FileOutputStream(currentDB);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.close();
            inputStream.close();

            tvStatus.setText("تمت الاستعادة بنجاح. أعد تشغيل التطبيق.");
            Toast.makeText(this, "تمت الاستعادة. قد تحتاج لإعادة تشغيل التطبيق.", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.printStackTrace();
            tvStatus.setText("خطأ في الاستعادة: " + e.getMessage());
        }
    }

    private void backupCurrentDB() {
        try {
            if (currentDB.exists()) {
                String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
                File backupFile = new File(getExternalCacheDir(), "Emanage_backup_before_restore_" + timeStamp + ".db");
                copyFile(currentDB, backupFile);
                tvStatus.setText("تم عمل نسخة احتياطية قبل الاستعادة.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void copyFile(File src, File dst) throws IOException {
        try (FileInputStream inStream = new FileInputStream(src);
             FileOutputStream outStream = new FileOutputStream(dst);
             FileChannel inChannel = inStream.getChannel();
             FileChannel outChannel = outStream.getChannel()) {
            inChannel.transferTo(0, inChannel.size(), outChannel);
        }
    }
}