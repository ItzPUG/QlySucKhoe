package com.example.qlysuckhoe;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.*;
import android.graphics.Color;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ExportActivity extends AppCompatActivity {

    private Spinner spinnerProfiles;
    private Button btnExportPdf, btnExportExcel, btnViewExcel;
    private List<HealthProfile> profileList = new ArrayList<>();
    private List<String> profileNames = new ArrayList<>();
    private int selectedIndex = -1;

    private File lastPdfFile;
    private File lastExcelFile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_export);

        spinnerProfiles = findViewById(R.id.spinnerProfiles);
        btnExportPdf = findViewById(R.id.btnExportPdf);
        btnExportExcel = findViewById(R.id.btnExportExcel);
        btnViewExcel = findViewById(R.id.btnViewExcel);

        loadProfilesFromFirebase();

        spinnerProfiles.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                selectedIndex = position;
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { selectedIndex = -1; }
        });

        btnExportPdf.setOnClickListener(v -> {
            if (selectedIndex < 0 || profileList.isEmpty()) {
                Toast.makeText(this, "Chưa chọn hồ sơ!", Toast.LENGTH_SHORT).show();
                return;
            }
            HealthProfile hp = profileList.get(selectedIndex);
            exportToPdf(hp);
        });

        btnExportExcel.setOnClickListener(v -> {
            if (selectedIndex < 0 || profileList.isEmpty()) {
                Toast.makeText(this, "Chưa chọn hồ sơ!", Toast.LENGTH_SHORT).show();
                return;
            }
            HealthProfile hp = profileList.get(selectedIndex);
            exportToExcel(hp);
        });

        btnViewExcel.setOnClickListener(v -> {
            if (lastExcelFile != null && lastExcelFile.exists()) {
                openFile(lastExcelFile, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            } else {
                Toast.makeText(this, "Chưa có file Excel để mở", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadProfilesFromFirebase() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Vui lòng đăng nhập trước", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("HealthProfiles")
                .child(user.getUid());

        ref.get().addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                Toast.makeText(this, "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show();
                return;
            }

            profileList.clear();
            profileNames.clear();
            for (DataSnapshot snap : task.getResult().getChildren()) {
                HealthProfile hp = snap.getValue(HealthProfile.class);
                if (hp != null) {
                    profileList.add(hp);
                    profileNames.add(hp.getFullName() + " - Tuổi " + hp.getAge());
                }
            }

            if (profileList.isEmpty()) {
                profileNames.add("Không có hồ sơ nào");
                spinnerProfiles.setEnabled(false);
            } else {
                spinnerProfiles.setEnabled(true);
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_item, profileNames);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerProfiles.setAdapter(adapter);
        });
    }

    private void exportToPdf(HealthProfile hp) {
        PdfDocument pdf = new PdfDocument();
        Paint paint = new Paint();
        Paint titlePaint = new Paint();

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdf.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        titlePaint.setTextSize(22);
        titlePaint.setColor(Color.rgb(63, 81, 181));
        canvas.drawText("HỒ SƠ SỨC KHỎE", 150, 60, titlePaint);

        paint.setTextSize(15);
        paint.setColor(Color.BLACK);

        int y = 100;
        canvas.drawText("Họ tên: " + hp.getFullName(), 40, y, paint); y+=25;
        canvas.drawText("Tuổi: " + hp.getAge(), 40, y, paint); y+=25;
        canvas.drawText("Giới tính: " + hp.getGender(), 40, y, paint); y+=25;
        canvas.drawText("Chiều cao: " + hp.getHeight() + " cm", 40, y, paint); y+=25;
        canvas.drawText("Cân nặng: " + hp.getWeight() + " kg", 40, y, paint); y+=25;
        canvas.drawText("BMI: " + hp.getBmi(), 40, y, paint); y+=25;
        canvas.drawText("Huyết áp: " + hp.getBloodPressure(), 40, y, paint); y+=25;
        canvas.drawText("Nhịp tim: " + hp.getHeartRate() + " bpm", 40, y, paint); y+=25;
        canvas.drawText("SĐT: " + hp.getPhone(), 40, y, paint); y+=25;
        canvas.drawText("Ghi chú: " + hp.getNote(), 40, y, paint); y+=25;

        pdf.finishPage(page);

        File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, hp.getFullName().replaceAll("\\s+","") + ".pdf");

        try {
            pdf.writeTo(new FileOutputStream(file));
            lastPdfFile = file;
            Toast.makeText(this, "Xuất PDF xong: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
            openFile(file, "application/pdf");
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi xuất PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            pdf.close();
        }
    }

    private void exportToExcel(HealthProfile hp) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Hồ sơ sức khỏe");

        String[] headers = {"Họ tên","Tuổi","Giới tính","Chiều cao (cm)","Cân nặng (kg)","BMI","Huyết áp","Nhịp tim","SĐT","Ghi chú"};
        Row headerRow = sheet.createRow(0);
        for (int i=0;i<headers.length;i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }

        Row row = sheet.createRow(1);
        row.createCell(0).setCellValue(hp.getFullName());
        row.createCell(1).setCellValue(hp.getAge());
        row.createCell(2).setCellValue(hp.getGender());
        row.createCell(3).setCellValue(hp.getHeight());
        row.createCell(4).setCellValue(hp.getWeight());
        row.createCell(5).setCellValue(hp.getBmi());
        row.createCell(6).setCellValue(hp.getBloodPressure());
        row.createCell(7).setCellValue(hp.getHeartRate());
        row.createCell(8).setCellValue(hp.getPhone());
        row.createCell(9).setCellValue(hp.getNote());

        File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, hp.getFullName().replaceAll("\\s+","") + ".xlsx");

        try (FileOutputStream fos = new FileOutputStream(file)) {
            workbook.write(fos);
            lastExcelFile = file;
            Toast.makeText(this, "Xuất Excel xong: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
            openFile(file, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi xuất Excel: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            try { workbook.close(); } catch (IOException e) { e.printStackTrace(); }
        }
    }

    private void openFile(File file, String mimeType) {
        try {
            Uri uri = FileProvider.getUriForFile(this, getPackageName()+".provider", file);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, mimeType);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Mở bằng..."));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Không có ứng dụng mở file này", Toast.LENGTH_SHORT).show();
        }
    }
}
