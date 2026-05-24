package com.example.diary245;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    private List<Note> noteList;
    private List<Note> noteListFull;
    private OnNoteClickListener listener;

    public interface OnNoteClickListener {
        void onNoteClick(Note note);
        void onDeleteClick(Note note);
    }

    public NoteAdapter(List<Note> noteList, OnNoteClickListener listener) {
        this.noteList = noteList;
        this.noteListFull = new ArrayList<>(noteList); // Copy danh sách gốc
        this.listener = listener;
    }

    // ====== HÀM TÌM KIẾM ======
    public void filter(String keyword) {
        noteList.clear();

        if (keyword.isEmpty()) {
            // Nếu không có từ khóa → hiện tất cả
            noteList.addAll(noteListFull);
        } else {
            // Lọc theo tiêu đề (không phân biệt hoa thường)
            String keyLower = keyword.toLowerCase().trim();
            for (Note note : noteListFull) {
                if (note.getTitle().toLowerCase().contains(keyLower)) {
                    noteList.add(note);
                }
            }
        }
        notifyDataSetChanged();
    }

    // ====== CẬP NHẬT DANH SÁCH KHI FIRESTORE THAY ĐỔI ======
    public void updateData(List<Note> newList) {
        noteListFull.clear();
        noteListFull.addAll(newList);
        noteList.clear();
        noteList.addAll(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = noteList.get(position);
        holder.tvTitle.setText(note.getTitle());
        holder.tvContent.setText(note.getContent());

        int[] colors = {0xFFADB5BD, 0xFFB5BD94, 0xFFBDA4B5, 0xFFB5BDAD};
        holder.itemView.setBackgroundColor(colors[position % 4]);

        holder.itemView.setOnClickListener(v -> listener.onNoteClick(note));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(note));
    }

    @Override
    public int getItemCount() { return noteList.size(); }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvContent;
        ImageButton btnDelete;

        NoteViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvNoteTitle);
            tvContent = itemView.findViewById(R.id.tvNoteContent);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}