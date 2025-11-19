package com.example.javaproject;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.CalendarView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private static final String COL_MENUS = "menus";

    private TextView tvWelcome;
    private TextView tvQrMini;
    private TextView tvMore;
    private TextView tvLogout;

    private TextView tvMenuHeader;
    private TextView tvMenuDate;
    private TextView tvMenuItems;
    private TextView tvMonthTitle;
    private CalendarView calendarView;

    private TextView tabBreakfast, tabLunch, tabDinner;

    private FirebaseFirestore db;

    // 현재 선택된 끼니 / 날짜
    private String currentMealType = "아침";
    private String currentDateYmd;

    private String userId; // ★ 추가됨

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // ===== XML 연결 =====
        tvWelcome    = findViewById(R.id.tvWelcome);
        tvQrMini     = findViewById(R.id.tvQrMini);
        tvMore       = findViewById(R.id.tvMore);
        tvLogout     = findViewById(R.id.tvLogout);

        tvMenuHeader = findViewById(R.id.tvMenuHeader);
        tvMenuDate   = findViewById(R.id.tvMenuDate);
        tvMenuItems  = findViewById(R.id.tvMenuItems);
        tvMonthTitle = findViewById(R.id.tvMonthTitle);
        calendarView = findViewById(R.id.calendarView);

        tabBreakfast = findViewById(R.id.tabBreakfast);
        tabLunch     = findViewById(R.id.tabLunch);
        tabDinner    = findViewById(R.id.tabDinner);

        db = FirebaseFirestore.getInstance();

        // ===== 로그인에서 전달된 데이터 수신 =====
        userId = getIntent().getStringExtra("userId");
        String userName = getIntent().getStringExtra("name");

        if (userName == null || userName.trim().isEmpty()) {
            tvWelcome.setText("학생님 반가워요! 👋");
        } else {
            tvWelcome.setText(userName + "님 반가워요! 👋");
        }

        // ===== 달력 설정 =====
        setupDecember2025Calendar();

        // 오늘 날짜 설정
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.KOREA)
                .format(Calendar.getInstance().getTime());
        if (!today.startsWith("2025-12-")) today = "2025-12-01";

        currentDateYmd = today;
        setCalendarTo(today);

        updateMealTabUI();
        loadMenuForDate(today);

        // ===== 달력 날짜 선택 시 =====
        calendarView.setOnDateChangeListener((view, year, month, day) -> {
            Calendar picked = new GregorianCalendar(Locale.KOREA);
            picked.set(year, month, day, 0, 0, 0);
            String ymd = new SimpleDateFormat("yyyy-MM-dd", Locale.KOREA)
                    .format(picked.getTime());
            currentDateYmd = ymd;
            loadMenuForDate(ymd);
        });

        // ===== QR 클릭 =====
        tvQrMini.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, QrActivity.class)));

        // ===== ⭐ 더보기 클릭 → CalendarDetailActivity 로 userId 전달 =====
        tvMore.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, CalendarDetailActivity.class);
            intent.putExtra("userId", userId);   // ★ 핵심 수정
            startActivity(intent);
        });

        // ===== 로그아웃 =====
        tvLogout.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, MainActivity.class));
            finish();
        });

        // ===== 아침/점심/저녁 탭 =====
        tabBreakfast.setOnClickListener(v -> {
            currentMealType = "아침";
            updateMealTabUI();
            loadMenuForDate(currentDateYmd);
        });

        tabLunch.setOnClickListener(v -> {
            currentMealType = "점심";
            updateMealTabUI();
            loadMenuForDate(currentDateYmd);
        });

        tabDinner.setOnClickListener(v -> {
            currentMealType = "저녁";
            updateMealTabUI();
            loadMenuForDate(currentDateYmd);
        });
    }

    private void updateMealTabUI() {
        tabBreakfast.setBackgroundColor(Color.parseColor("#FFF3CD"));
        tabLunch.setBackgroundColor(Color.parseColor("#FFF3CD"));
        tabDinner.setBackgroundColor(Color.parseColor("#FFF3CD"));

        tabBreakfast.setTextColor(Color.parseColor("#666666"));
        tabLunch.setTextColor(Color.parseColor("#666666"));
        tabDinner.setTextColor(Color.parseColor("#666666"));

        if ("아침".equals(currentMealType)) {
            tabBreakfast.setBackgroundColor(Color.parseColor("#FFE7A2"));
            tabBreakfast.setTextColor(Color.parseColor("#000000"));
        } else if ("점심".equals(currentMealType)) {
            tabLunch.setBackgroundColor(Color.parseColor("#FFE7A2"));
            tabLunch.setTextColor(Color.parseColor("#000000"));
        } else if ("저녁".equals(currentMealType)) {
            tabDinner.setBackgroundColor(Color.parseColor("#FFE7A2"));
            tabDinner.setTextColor(Color.parseColor("#000000"));
        }
    }

    private void setupDecember2025Calendar() {
        tvMonthTitle.setText("2025년 12월");

        Calendar min = new GregorianCalendar(Locale.KOREA);
        min.set(2025, Calendar.DECEMBER, 1, 0, 0, 0);
        Calendar max = new GregorianCalendar(Locale.KOREA);
        max.set(2025, Calendar.DECEMBER, 31, 23, 59, 59);

        calendarView.setMinDate(min.getTimeInMillis());
        calendarView.setMaxDate(max.getTimeInMillis());
    }

    private void setCalendarTo(String ymd) {
        try {
            java.util.Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.KOREA).parse(ymd);
            if (date != null) calendarView.setDate(date.getTime(), false, true);
        } catch (Exception ignore) {}
    }

    private void loadMenuForDate(String ymd) {
        tvMenuDate.setText(ymd + "  " + currentMealType);
        tvMenuItems.setText("메뉴 불러오는 중...");

        String docId = ymd + "_" + currentMealType;
        db.collection(COL_MENUS).document(docId).get()
                .addOnSuccessListener(this::applyMenuDoc)
                .addOnFailureListener(e -> tvMenuItems.setText("메뉴 불러오기 실패"));
    }

    private void applyMenuDoc(DocumentSnapshot d) {
        if (d == null || !d.exists()) {
            tvMenuItems.setText("등록된 메뉴가 없습니다.");
            return;
        }
        String items = d.getString("menu_items");
        tvMenuItems.setText(
                (items == null || items.trim().isEmpty())
                        ? "메뉴 정보 없음"
                        : items
        );
    }
}
