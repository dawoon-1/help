package com.example.javaproject;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.*;

public class QrActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = FirebaseFirestore.getInstance();

        userId = getIntent().getStringExtra("userId");
        if (userId == null) {
            Toast.makeText(this, "사용자 정보가 없습니다.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        saveEatRecord();
    }

    /** 오늘 먹었다고 Firestore에 저장 */
    private void saveEatRecord() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.KOREA)
                .format(new Date());

        Map<String, Object> data = new HashMap<>();
        data.put("ate", true);

        db.collection("eatHistory")
                .document(userId)
                .collection("days")
                .document(today)
                .set(data)
                .addOnSuccessListener(v -> {
                    Toast.makeText(this, "오늘 식사 기록이 저장되었습니다!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "기록 저장 오류 발생", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }
}
