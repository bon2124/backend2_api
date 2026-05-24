package com.example.diary245;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.util.*;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    FloatingActionButton fabAdd;
    SearchView searchView;          // THÊM MỚI
    NoteAdapter adapter;
    List<Note> noteList = new ArrayList<>();

    FirebaseAuth mAuth;
    FirebaseFirestore db;
    String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        userId = mAuth.getCurrentUser().getUid();

        recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);
        searchView = findViewById(R.id.searchView);  // THÊM MỚI

        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        adapter = new NoteAdapter(noteList, new NoteAdapter.OnNoteClickListener() {
            @Override
            public void onNoteClick(Note note) {
                Intent intent = new Intent(MainActivity.this, AddNoteActivity.class);
                intent.putExtra("noteId", note.getId());
                intent.putExtra("noteTitle", note.getTitle());
                intent.putExtra("noteContent", note.getContent());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Note note) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Xóa ghi chú")
                        .setMessage("Bạn có chắc muốn xóa?")
                        .setPositiveButton("Xóa", (dialog, which) -> xoaNote(note))
                        .setNegativeButton("Hủy", null)
                        .show();
            }
        });

        recyclerView.setAdapter(adapter);

        // ====== XỬ LÝ TÌM KIẾM ======
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Tìm kiếm realtime khi gõ
                adapter.filter(newText);
                return false;
            }
        });

        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddNoteActivity.class))
        );

        findViewById(R.id.btnLogout).setOnClickListener(v -> dangXuat());

        loadNotes();
    }

    private void loadNotes() {
        db.collection("users").document(userId).collection("notes")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) return;

                    List<Note> newList = new ArrayList<>();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Note note = doc.toObject(Note.class);
                            if (note != null) {
                                note.setId(doc.getId());
                                newList.add(note);
                            }
                        }
                    }
                    // Dùng updateData thay vì notify trực tiếp
                    adapter.updateData(newList);
                });
    }

    private void xoaNote(Note note) {
        db.collection("users").document(userId)
                .collection("notes").document(note.getId())
                .delete()
                .addOnSuccessListener(v ->
                        Toast.makeText(this, "Đã xóa!", Toast.LENGTH_SHORT).show()
                );
    }

    private void dangXuat() {
        mAuth.signOut();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}