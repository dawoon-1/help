package com.example.javaproject;

import android.graphics.Color;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.DayViewDecorator;
import com.prolificinteractive.materialcalendarview.DayViewFacade;
import com.prolificinteractive.materialcalendarview.MaterialCalendarView;
import com.prolificinteractive.materialcalendarview.spans.DotSpan;

public class CalendarDetailActivity extends AppCompatActivity {

    private MaterialCalendarView detailCalendar;
    private FirebaseFirestore db;
    private String userId;

    private static final int REFUND_AMOUNT = 2800;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar_detail);

        detailCalendar = findViewById(R.id.detailCalendar);
        db = FirebaseFirestore.getInstance();

        // HomeActivity → 아이디 받기
        userId = getIntent().getStringExtra("userId");

        loadEatHistory();  // 달력 표시
    }

    /** Firestore 기록 읽어서 달력에 점 표시 */
    private void loadEatHistory() {

        db.collection("eatHistory")
                .document(userId)
                .collection("days")
                .get()
                .addOnSuccessListener(query -> {

                    detailCalendar.removeDecorators();
                    int eatenCount = 0;

                    for (QueryDocumentSnapshot doc : query) {

                        String date = doc.getId(); // "2025-12-03"
                        Boolean ate = doc.getBoolean("ate");

                        if (ate == null) continue;

                        // 날짜 파싱
                        String[] parts = date.split("-");
                        int y = Integer.parseInt(parts[0]);
                        int m = Integer.parseInt(parts[1]);
                        int d = Integer.parseInt(parts[2]);

                        CalendarDay day = CalendarDay.from(y, m - 1, d);

                        int color = ate ? Color.GREEN : Color.RED;

                        detailCalendar.addDecorator(new DotDecorator(day, color));

                        if (ate) eatenCount++;
                    }

                    ((android.widget.TextView)findViewById(R.id.tvRefund))
                            .setText("총 환급금: " + (eatenCount * REFUND_AMOUNT) + "원");
                });
    }

    /** 내부 클래스 (파일 따로 안만들어도 됨) */
    private class DotDecorator implements DayViewDecorator {

        private final CalendarDay date;
        private final int color;

        public DotDecorator(CalendarDay date, int color) {
            this.date = date;
            this.color = color;
        }

        @Override
        public boolean shouldDecorate(CalendarDay day) {
            return day.equals(date);
        }

        @Override
        public void decorate(DayViewFacade view) {
            view.addSpan(new DotSpan(10, color)); // 점 크기, 색
        }
    }
}
