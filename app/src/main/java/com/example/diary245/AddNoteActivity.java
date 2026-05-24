package com.example.diary245;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class AddNoteActivity extends AppCompatActivity {

    EditText etTitle, etContent;
    Button btnSave;
    FirebaseFirestore db;
    String userId;

    // Nếu đang sửa thì có noteId, nếu thêm mới thì null
    String noteId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_note);

        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        etTitle = findViewById(R.id.etTitle);
        etContent = findViewById(R.id.etContent);
        btnSave = findViewById(R.id.btnSave);

        // Kiểm tra xem có dữ liệu được truyền vào không (chế độ sửa)
        if (getIntent().hasExtra("noteId")) {
            noteId = getIntent().getStringExtra("noteId");
            etTitle.setText(getIntent().getStringExtra("noteTitle"));
            etContent.setText(getIntent().getStringExtra("noteContent"));
        }

        btnSave.setOnClickListener(v -> luuNote());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void luuNote() {
        String title = etTitle.getText().toString().trim();
        String content = etContent.getText().toString().trim();

        if (title.isEmpty()) {
            etTitle.setError("Vui lòng nhập tiêu đề!");
            return;
        }

        // Tạo map dữ liệu để lưu
        Map<String, Object> noteData = new HashMap<>();
        noteData.put("title", title);
        noteData.put("content", content);
        noteData.put("timestamp", System.currentTimeMillis());

        if (noteId == null) {
            // THÊM MỚI
            db.collection("users").document(userId)
                    .collection("notes")
                    .add(noteData)
                    .addOnSuccessListener(ref -> {
                        Toast.makeText(this, "Đã lưu ghi chú!", Toast.LENGTH_SHORT).show();
                        finish(); // Quay về MainActivity
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        } else {
            // SỬA GHI CHÚ CŨ
            db.collection("users").document(userId)
                    .collection("notes").document(noteId)
                    .update(noteData)
                    .addOnSuccessListener(v -> {
                        Toast.makeText(this, "Đã cập nhật!", Toast.LENGTH_SHORT).show();
                        finish();
                    });
        }
    }
}