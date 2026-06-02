package com.example.integrasikamera;

import android.Manifest;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private Button btnAmbilFoto;
    private ImageView ivPreview;
    private Uri imageUri;
    private EditText etWatermark;

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode()== RESULT_OK){
                    String teksInput=etWatermark.getText().toString().trim();
                    if(teksInput.isEmpty()){
                        teksInput="Teks Input default yang harus muncul sebagai watermark / pastikan tidak kosong edittextnya";
                    }
                    prosesCetakWatermark(teksInput);
                }else {
                    Toast.makeText(this,"Pengambilan foto dibatalkan", Toast.LENGTH_SHORT).show();
                }
            }
    );
//
    private final ActivityResultLauncher<String[]> requestPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(),
            result -> {
                Boolean cameraGranted = result.getOrDefault(Manifest.permission.CAMERA, false);
                if (cameraGranted) {
                    bukaKamera();
                } else {
                    Toast.makeText(this, "Izin kamera ditolak. Aplikasi tidak bisa berjalan.", Toast.LENGTH_SHORT).show();
                }
            }
    );


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        btnAmbilFoto=findViewById(R.id.btnAmbilFoto);
        ivPreview=findViewById(R.id.ivPreview);
        etWatermark=findViewById(R.id.edWatermark);

        btnAmbilFoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                cekIzinDanBukaKamera();
            }
        });

    }

    //fun
    private void cekIzinDanBukaKamera() {
        // Cek apakah izin kamera sudah diberikan
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            bukaKamera();
        } else {
            // Minta izin secara runtime jika belum ada izin
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q) {
                requestPermissionLauncher.launch(new String[]{
                        Manifest.permission.CAMERA,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                });
            } else {
                requestPermissionLauncher.launch(new String[]{Manifest.permission.CAMERA});
            }
        }
    }

    //func
    private void bukaKamera() {
        // Pembuatan nama file unik berdasarkan timestamp waktu saat ini
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageName = "JPEG_" + timeStamp + "_";

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, imageName);
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");

        // Mengarahkan lokasi penyimpanan langsung ke folder publik "Pictures" di galeri
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/AplikasiKameraKu");
        }

        // Mendapatkan URI penampung dari MediaStore (Menyiapkan slot kosong di galeri)
        imageUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

        // Membuka Aplikasi Kamera Bawaan HP
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri); // Menyuruh kamera menyimpan hasilnya ke Uri tersebut
        cameraLauncher.launch(intent);
    }

    // func cetakwatermak
    private void prosesCetakWatermark(String teksWatermark){
        try {
            Bitmap srcBitmap= BitmapFactory.decodeStream(getContentResolver().openInputStream(imageUri));

            Bitmap mutableBitmap=srcBitmap.copy(Bitmap.Config.ARGB_8888,true);
            srcBitmap.recycle();

            Canvas canvas = new Canvas(mutableBitmap);
            Paint paint =new Paint();

            paint.setColor(Color.WHITE);
            paint.setTextSize(mutableBitmap.getWidth()/25f);
            paint.setAntiAlias(true);

            Paint rectPaint=new Paint();
            rectPaint.setColor(Color.parseColor("#60000000"));

            float xPos=40f;
            float yPOs=mutableBitmap.getHeight()-60f;


            canvas.drawRect(xPos-10,yPOs-paint.getTextSize()-10, canvas.getWidth()-40, yPOs+2,rectPaint);
            canvas.drawText(teksWatermark, xPos, yPOs, paint);

            OutputStream outStream=getContentResolver().openOutputStream(imageUri);
            mutableBitmap.compress(Bitmap.CompressFormat.JPEG,90,outStream);
            if (outStream !=null){
                outStream.flush();
                outStream.close();
            }

            ivPreview.setImageURI(null);
            ivPreview.setImageURI(imageUri);

            Toast.makeText(this, "Foto disimpan dan ada watermaknya", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Gagal"+ e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}