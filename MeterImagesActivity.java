package com.management.activities;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.management.R;
import com.management.database.DatabaseHelper;
import com.management.models.MeterImage;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MeterImagesActivity extends AppCompatActivity {

    private static final int REQUEST_CAMERA_PERMISSION = 200;
    private static final int REQUEST_CAMERA_IMAGE = 201;
    private static final int REQUEST_GALLERY_IMAGE = 202;

    private TextView tvTenantName;
    private Button btnTakePhoto, btnChooseGallery;
    private GridView gridView;
    private DatabaseHelper dbHelper;
    private int tenantId;
    private String tenantName;
    private List<MeterImage> images;
    private GridAdapter gridAdapter;
    private File currentPhotoFile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meter_images);

        tenantId = getIntent().getIntExtra("tenant_id", -1);
        tenantName = getIntent().getStringExtra("tenant_name");

        dbHelper = new DatabaseHelper(this);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        tvTenantName = findViewById(R.id.tv_tenant_name_images);
        btnTakePhoto = findViewById(R.id.btn_take_photo);
        btnChooseGallery = findViewById(R.id.btn_choose_gallery);
        gridView = findViewById(R.id.grid_images);

        tvTenantName.setText("📸 " + tenantName);

        btnTakePhoto.setOnClickListener(v -> checkCameraPermissionAndTakePhoto());
        btnChooseGallery.setOnClickListener(v -> chooseFromGallery());

        loadImages();

        gridView.setOnItemClickListener((parent, view, position, id) -> {
            MeterImage img = images.get(position);
            showImageOptions(img);
        });
    }

    private void loadImages() {
        images = dbHelper.getImagesForTenant(tenantId);
        gridAdapter = new GridAdapter();
        gridView.setAdapter(gridAdapter);
    }

    private class GridAdapter extends ArrayAdapter<MeterImage> {
        GridAdapter() {
            super(MeterImagesActivity.this, 0, images);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.item_meter_image, parent, false);
            }

            MeterImage img = images.get(position);
            ImageView imageView = convertView.findViewById(R.id.iv_image);
            TextView tvInfo = convertView.findViewById(R.id.tv_info);

            // عرض الصورة من الملف
            File file = new File(img.getImagePath());
            if (file.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
                imageView.setImageBitmap(bitmap);
            } else {
                imageView.setImageResource(android.R.drawable.ic_menu_gallery);
            }

            String typeText;
            switch (img.getType()) {
                case "elec": typeText = "⚡ كهرباء"; break;
                case "water": typeText = "💧 ماء"; break;
                default: typeText = "📷 عام";
            }
            tvInfo.setText(typeText + " - " + img.getDate());

            return convertView;
        }
    }

    private void showImageOptions(MeterImage image) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("خيارات الصورة")
                .setItems(new CharSequence[]{"👁️ عرض الصورة", "🗑️ حذف"}, (dialog, which) -> {
                    if (which == 0) {
                        viewImage(image);
                    } else {
                        deleteImage(image);
                    }
                })
                .show();
    }

    private void viewImage(MeterImage image) {
        File imgFile = new File(image.getImagePath());
        if (imgFile.exists()) {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                Uri uri = FileProvider.getUriForFile(this,
                        getPackageName() + ".fileprovider",
                        imgFile);
                intent.setDataAndType(uri, "image/*");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } else {
                intent.setDataAndType(Uri.fromFile(imgFile), "image/*");
            }
            startActivity(intent);
        } else {
            Toast.makeText(this, "الملف غير موجود", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteImage(MeterImage image) {
        new AlertDialog.Builder(this)
                .setTitle("تأكيد الحذف")
                .setMessage("هل أنت متأكد من حذف هذه الصورة؟")
                .setPositiveButton("نعم", (dialog, which) -> {
                    File file = new File(image.getImagePath());
                    if (file.exists()) file.delete();
                    dbHelper.deleteMeterImage(image.getId());
                    Toast.makeText(this, "تم الحذف", Toast.LENGTH_SHORT).show();
                    loadImages();
                })
                .setNegativeButton("لا", null)
                .show();
    }

    private void checkCameraPermissionAndTakePhoto() {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION);
        } else {
            takePhoto();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                takePhoto();
            } else {
                Toast.makeText(this, "صلاحية الكاميرا مطلوبة", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void takePhoto() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            try {
                currentPhotoFile = createImageFile();
                Uri photoURI = FileProvider.getUriForFile(this,
                        getPackageName() + ".fileprovider",
                        currentPhotoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                startActivityForResult(takePictureIntent, REQUEST_CAMERA_IMAGE);
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "خطأ في إنشاء الملف", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void chooseFromGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_GALLERY_IMAGE);
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "METER_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }

    private String getRealPathFromURI(Uri uri) {
        String[] projection = {MediaStore.Images.Media.DATA};
        android.database.Cursor cursor = getContentResolver().query(uri, projection, null, null, null);
        if (cursor != null) {
            int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
            cursor.moveToFirst();
            String path = cursor.getString(column_index);
            cursor.close();
            return path;
        }
        return null;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            String imagePath = null;
            if (requestCode == REQUEST_CAMERA_IMAGE && currentPhotoFile != null) {
                imagePath = currentPhotoFile.getAbsolutePath();
            } else if (requestCode == REQUEST_GALLERY_IMAGE && data != null) {
                Uri selectedImage = data.getData();
                if (selectedImage != null) {
                    imagePath = getRealPathFromURI(selectedImage);
                }
            }

            if (imagePath != null) {
                showImageTypeDialog(imagePath);
            }
        }
    }

    private void showImageTypeDialog(String imagePath) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("نوع الصورة");

        final String[] types = {"⚡ عداد كهرباء", "💧 عداد ماء", "📷 صورة عامة"};
        final String[] typeValues = {"elec", "water", "general"};

        builder.setItems(types, (dialog, which) -> {
            showNotesDialog(imagePath, typeValues[which]);
        });

        builder.show();
    }

    private void showNotesDialog(String imagePath, String type) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("ملاحظات (اختياري)");

        final android.widget.EditText input = new android.widget.EditText(this);
        builder.setView(input);

        builder.setPositiveButton("حفظ", (dialog, which) -> {
            String notes = input.getText().toString().trim();
            dbHelper.addMeterImage(tenantId, imagePath, type, notes);
            Toast.makeText(this, "تم حفظ الصورة", Toast.LENGTH_SHORT).show();
            loadImages();
        });
        builder.setNegativeButton("إلغاء", null);

        builder.show();
    }
}