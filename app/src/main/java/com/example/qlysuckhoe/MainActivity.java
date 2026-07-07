package com.example.qlysuckhoe;

import android.content.Intent;
import android.graphics.*;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.os.Environment;
import android.text.Html;
import android.util.TypedValue;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private MaterialToolbar topAppBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        Toast.makeText(this, "Xin chào: " + currentUser.getEmail(), Toast.LENGTH_SHORT).show();

        LinearLayout btnExportPdf = findViewById(R.id.btnExportPdf);
        btnExportPdf.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ExportActivity.class))
        );
        loadHealthNews();

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        topAppBar = findViewById(R.id.topAppBar);
        setSupportActionBar(topAppBar);

        LinearLayout banner = findViewById(R.id.healthBanner);
        Animation anim = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        banner.startAnimation(anim);

        // --- 4 nút chính ---
        LinearLayout btnHealthProfile = findViewById(R.id.btnHealthProfile);
        LinearLayout btnReminder = findViewById(R.id.btnReminder);
        LinearLayout btnBmi = findViewById(R.id.btnBmi);
        LinearLayout btnActi = findViewById(R.id.btnActi);

        LinearLayout btnPlan = findViewById(R.id.btnPlan);
        btnPlan.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, WeightPlanActivity.class))
        );


        btnReminder.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ReminderListActivity.class))
        );

        btnHealthProfile.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HealthProfileListActivity.class))
        );

        btnBmi.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, BmiActivity.class))
        );

        btnActi.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MyActivity.class))
        );

        // --- DrawerLayout ---
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, topAppBar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_stats) {
                startActivity(new Intent(MainActivity.this, StatsActivity.class));
                return true;
            } else if (id == R.id.nav_health) {
                startActivity(new Intent(MainActivity.this, HealthProfileListActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                return true;
            }
            return false;
        });

        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v -> {
            Intent it = new Intent(MainActivity.this, ReminderActivity.class);
            startActivity(it);
        });

        // --- Header email ---
        if (navigationView.getHeaderCount() > 0) {
            navigationView.getHeaderView(0)
                    .<android.widget.TextView>findViewById(R.id.tvEmail)
                    .setText(" " + currentUser.getEmail());
        }

        // --- Navigation click ---
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                Toast.makeText(MainActivity.this, "Trang chủ", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.nav_statistics) {
                startActivity(new Intent(MainActivity.this, StatsActivity.class));
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
            } else if (id == R.id.nav_bmi) {
                startActivity(new Intent(MainActivity.this, BmiActivity.class));
            } else if (id == R.id.nav_reminder) {
                startActivity(new Intent(MainActivity.this, ReminderActivity.class));
            } else if (id == R.id.nav_reminder_list) {
                startActivity(new Intent(MainActivity.this, ReminderListActivity.class));
            } else if (id == R.id.nav_chat) {
                startActivity(new Intent(MainActivity.this, ChatActivity.class));
            } else if (id == R.id.nav_logout) {
                mAuth.signOut();
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
                finish();
            }

            drawerLayout.closeDrawers();
            return true;
        });
    }
    private void loadHealthNews() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            List<String> mainTitles = new ArrayList<>();

            try {
                URL url = new URL("https://thanhnien.vn/rss/suc-khoe.rss");
                XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
                XmlPullParser parser = factory.newPullParser();
                parser.setInput(url.openStream(), "UTF-8");

                boolean insideItem = false;
                int eventType = parser.getEventType();

                while (eventType != XmlPullParser.END_DOCUMENT) {
                    if (eventType == XmlPullParser.START_TAG) {
                        if (parser.getName().equalsIgnoreCase("item")) {
                            insideItem = true;
                        } else if (insideItem && parser.getName().equalsIgnoreCase("title")) {
                            String rawTitle = parser.nextText();
                            String decodedTitle = Html.fromHtml(rawTitle, Html.FROM_HTML_MODE_LEGACY).toString();
                            mainTitles.add(decodedTitle);
                        }
                    } else if (eventType == XmlPullParser.END_TAG && parser.getName().equalsIgnoreCase("item")) {
                        insideItem = false;
                    }
                    eventType = parser.next();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            // Chỉ lấy 3 tin đầu tiên và tạo biến final để lambda dùng
            final List<String> titlesToShow;
            if (!mainTitles.isEmpty()) {
                titlesToShow = mainTitles.subList(0, Math.min(3, mainTitles.size()));
            } else {
                titlesToShow = new ArrayList<>();
            }

            runOnUiThread(() -> {
                LinearLayout container = findViewById(R.id.newsContainer);
                container.removeAllViews();

                if (titlesToShow.isEmpty()) {
                    TextView tv = new TextView(this);
                    tv.setText("Không có tin tức mới hoặc không thể tải tin.");
                    tv.setTextColor(Color.WHITE);
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                    tv.setPadding(0, 8, 0, 8);
                    container.addView(tv);
                } else {
                    for (String t : titlesToShow) {
                        TextView tv = new TextView(this);
                        tv.setText("• " + t);
                        tv.setTextColor(Color.WHITE);
                        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                        tv.setPadding(0, 8, 0, 8);
                        container.addView(tv);
                    }
                }
            });
        });
    }


    // === XUẤT PDF VỚI DỮ LIỆU FIREBASE (phiên bản đúng với HealthProfile.java) ===
    private void exportHealthReport() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Vui lòng đăng nhập trước", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = user.getUid();
        DatabaseReference healthRef = FirebaseDatabase.getInstance()
                .getReference("HealthProfiles")
                .child(uid);

        // Lấy tất cả hồ sơ sức khỏe của user (vì có thể có nhiều)
        healthRef.get().addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                Toast.makeText(this, "Lỗi đọc dữ liệu hồ sơ", Toast.LENGTH_SHORT).show();
                return;
            }

            List<HealthProfile> profiles = new ArrayList<>();
            for (DataSnapshot snap : task.getResult().getChildren()) {
                HealthProfile profile = snap.getValue(HealthProfile.class);
                if (profile != null) profiles.add(profile);
            }

            if (profiles.isEmpty()) {
                Toast.makeText(this, "Chưa có hồ sơ nào để xuất", Toast.LENGTH_SHORT).show();
                return;
            }

            createPdfReport(profiles);
        });
    }

    // === HÀM TẠO FILE PDF ===
    private void createPdfReport(List<HealthProfile> profiles) {
        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();
        Paint titlePaint = new Paint();

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        // === TIÊU ĐỀ ===
        titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        titlePaint.setTextSize(22);
        titlePaint.setColor(Color.rgb(63, 81, 181));
        canvas.drawText("BÁO CÁO HỒ SƠ SỨC KHỎE", 150, 60, titlePaint);

        paint.setTextSize(15);
        paint.setColor(Color.BLACK);

        int y = 100;
        int count = 1;

        for (HealthProfile hp : profiles) {
            canvas.drawText("Hồ sơ #" + count, 40, y, titlePaint);
            y += 25;
            canvas.drawText("Họ tên: " + hp.getFullName(), 60, y, paint);
            y += 20;
            canvas.drawText("Tuổi: " + hp.getAge(), 60, y, paint);
            y += 20;
            canvas.drawText("Giới tính: " + hp.getGender(), 60, y, paint);
            y += 20;
            canvas.drawText("Chiều cao: " + hp.getHeight() + " cm", 60, y, paint);
            y += 20;
            canvas.drawText("Cân nặng: " + hp.getWeight() + " kg", 60, y, paint);
            y += 20;
            canvas.drawText("BMI: " + hp.getBmi(), 60, y, paint);
            y += 20;
            canvas.drawText("Huyết áp: " + hp.getBloodPressure(), 60, y, paint);
            y += 20;
            canvas.drawText("Nhịp tim: " + hp.getHeartRate() + " bpm", 60, y, paint);
            y += 20;
            canvas.drawText("SĐT: " + hp.getPhone(), 60, y, paint);
            y += 20;
            canvas.drawText("Ghi chú: " + hp.getNote(), 60, y, paint);
            y += 40;
            count++;

            // Nếu sắp hết trang thì tạo trang mới
            if (y > 750) {
                pdfDocument.finishPage(page);
                pageInfo = new PdfDocument.PageInfo.Builder(595, 842, count).create();
                page = pdfDocument.startPage(pageInfo);
                canvas = page.getCanvas();
                y = 100;
            }
        }

        pdfDocument.finishPage(page);

        File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (!dir.exists()) dir.mkdirs();

        File file = new File(dir, "HoSoSucKhoe.pdf");
        try {
            pdfDocument.writeTo(new FileOutputStream(file));
            Toast.makeText(this, "Đã xuất PDF: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(FileProvider.getUriForFile(
                    this,
                    getApplicationContext().getPackageName() + ".provider",
                    file), "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Mở bằng..."));

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi tạo PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            pdfDocument.close();
        }
    }
}