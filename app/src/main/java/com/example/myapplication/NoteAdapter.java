package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    private List<Note> noteList = new ArrayList<>();
    private OnNoteInteractionListener listener;

    public interface OnNoteInteractionListener {
        void onDeleteClicked(Note note);
        void onNoteClicked(Note note); // Added to support clicking the card for editing
    }

    public NoteAdapter(OnNoteInteractionListener listener) {
        this.listener = listener;
    }

    public void setNotes(List<Note> notes) {
        this.noteList = notes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = noteList.get(position);
        
        // הוספת מרכאות כפולות סביב טקסט הפתק
        holder.tvNoteContent.setText("\"" + note.getContent() + "\"");

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        String formattedDate = sdf.format(new Date(note.getTimestamp()));
        holder.tvNoteTimestamp.setText(formattedDate);

        holder.btnDeleteNote.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClicked(note);
            }
        });

        // פתיחת חלון עריכה בלחיצה על כרטיסיית הפתק
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onNoteClicked(note);
            }
        });
    }

    @Override
    public int getItemCount() {
        return noteList.size();
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView tvNoteContent, tvNoteTimestamp;
        ImageButton btnDeleteNote;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNoteContent = itemView.findViewById(R.id.tvNoteContent);
            tvNoteTimestamp = itemView.findViewById(R.id.tvNoteTimestamp);
            btnDeleteNote = itemView.findViewById(R.id.btnDeleteNote);
        }
    }
}
