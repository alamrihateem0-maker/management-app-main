package com.management.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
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
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.channels.FileChannel;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ExportImportActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 300;
    private static final int REQUEST_CODE_IMPORT = 301;

    private CardView btnExport, btnImport, cardWarning;
    private TextView tvStatus;
    private DatabaseHelper dbHelper;
    private File currentDB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_export_import);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);
        currentDB = getDatabasePath("Emanage.db");

        btnExport = findViewById(R.id.btn_export);
        btnImport = findViewById(R.id.btn_import);
        tvStatus = findViewById(R.id.tv_status);
        cardWarning = findViewById(R.id.card_warning);

        btnExport.setOnClickListener(v -> checkPermissionAndExport());
        btnImport.setOnClickListener(v -> {
            cardWarning.setVisibility(View.VISIBLE);
            checkPermissionAndImport();
        });
    }

    private void checkPermissionAndExport() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {
                performExport();
            } else {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                        PERMISSION_REQUEST_CODE);
            }
        } else {
            performExport();
        }
    }

    private void checkPermissionAndImport() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {
                performImport();
            } else {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        PERMISSION_REQUEST_CODE);
            }
        } else {
            performImport();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "تم منح الإذن، حاول مرة أخرى", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "الإذن مطلوب للمتابعة", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void performExport() {
        try {
            if (!currentDB.exists()) {
                tvStatus.setText("❌ قاعدة البيانات غير موجودة!");
                return;
            }

            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            File exportFile = new File(getExternalCacheDir(), "Emanage_export_" + timeStamp + ".db");
            copyFile(currentDB, exportFile);

            Uri fileUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", exportFile);
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/octet-stream");
            shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            String chooserTitle = "مشاركة ملف قاعدة البيانات";
            startActivity(Intent.createChooser(shareIntent, chooserTitle));

            tvStatus.setText("✅ تم تجهيز الملف للتصدير.");

        } catch (Exception e) {
            e.printStackTrace();
            tvStatus.setText("❌ خطأ في التصدير: " + e.getMessage());
        }
    }

    private void performImport() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, REQUEST_CODE_IMPORT);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_IMPORT && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            importFromUri(uri);
        }
    }

    private void importFromUri(Uri uri) {
        try {
            // عمل نسخة احتياطية من قاعدة البيانات الحالية
            backupCurrentDB();

            // فتح InputStream من uri
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) {
                tvStatus.setText("❌ لا يمكن فتح الملف");
                return;
            }

            // نسخ المحتويات إلى قاعدة البيانات الحالية
            FileOutputStream outputStream = new FileOutputStream(currentDB);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.close();
            inputStream.close();

            tvStatus.setText("✅ تم استيراد البيانات بنجاح. أعد تشغيل التطبيق.");
            Toast.makeText(this, "استيراد ناجح. قد تحتاج لإعادة تشغيل التطبيق.", Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            e.printStackTrace();
            tvStatus.setText("❌ خطأ في الاستيراد: " + e.getMessage());
        }
    }

    private void backupCurrentDB() {
        try {
            if (currentDB.exists()) {
                String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
                File backupFile = new File(getExternalCacheDir(), "Emanage_backup_before_import_" + timeStamp + ".db");
                copyFile(currentDB, backupFile);
                tvStatus.setText("ℹ️ تم عمل نسخة احتياطية قبل الاستيراد.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void copyFile(File src, File dst) throws Exception {
        try (FileInputStream inStream = new FileInputStream(src);
             FileOutputStream outStream = new FileOutputStream(dst);
             FileChannel inChannel = inStream.getChannel();
             FileChannel outChannel = outStream.getChannel()) {
            inChannel.transferTo(0, inChannel.size(), outChannel);
        }
    }
}