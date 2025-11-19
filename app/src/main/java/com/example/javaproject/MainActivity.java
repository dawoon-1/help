package com.example.javaproject;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText editID, editPassword;
    private Button loginButton;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        //Firebase Auth 초기화
        db = FirebaseFirestore.getInstance();

        //XML 연결
        editID = findViewById(R.id.editID);
        editPassword = findViewById(R.id.editPassword);
        loginButton = findViewById(R.id.loginButton);

        //로그인 버튼 클릭
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginUser();
            }
        });
    }

    private void loginUser() {
        String userId = editID.getText().toString().trim();
        String password = editPassword.getText().toString().trim();

        if (TextUtils.isEmpty(userId)) {
            Toast.makeText(this, "아이디(학번)를 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }
        if(TextUtils.isEmpty(password)){
            Toast.makeText(this,"비밀번호를 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Firestore에서 학번으로 사용자 문서 조회
        db.collection("user").whereEqualTo("user_id", userId).get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        DocumentSnapshot document = queryDocumentSnapshots.getDocuments().get(0);
                        String dbPassword = document.getString("password");

                        if (password.equals(dbPassword)) {
                            Toast.makeText(MainActivity.this, "로그인 성공!", Toast.LENGTH_SHORT).show();

                            // 로그인 성공 시 다음 화면 이동
                            Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                            intent.putExtra("userId", userId);
                            intent.putExtra("name", document.getString("name"));
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(MainActivity.this, "비밀번호가 일치하지 않습니다.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(MainActivity.this, "해당 학번이 존재하지 않습니다.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity.this, "로그인 중 오류가 발생했습니다.", Toast.LENGTH_SHORT).show();
                });
    }
}