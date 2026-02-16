package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    private ArrayList<Note> noteList;

    public NoteAdapter(ArrayList<Note> noteList) {
        this.noteList = noteList;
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
        holder.tvContent.setText(note.getContent());

        final android.view.GestureDetector gd = new android.view.GestureDetector(holder.itemView.getContext(), new android.view.GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(android.view.MotionEvent e) {
                // formatting/setup
                android.content.Context context = holder.itemView.getContext();
                
                // Create Dialog
                android.app.Dialog dialog = new android.app.Dialog(context);
                dialog.setContentView(R.layout.dialog_note_expanded);
                dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                
                // Bind Data
                TextView tvTitle = dialog.findViewById(R.id.tvExpandedTitle);
                TextView tvContent = dialog.findViewById(R.id.tvExpandedContent);
                android.widget.Button btnClose = dialog.findViewById(R.id.btnCloseExpanded);

                tvTitle.setText("Note Details"); // Or meaningful title if available
                tvContent.setText(note.getContent());

                // Actions
                btnClose.setOnClickListener(v -> dialog.dismiss());

                dialog.show();
                
                // Show Notification AFTER showing dialog
                android.widget.Toast.makeText(context, "Note Expanded Successfully", android.widget.Toast.LENGTH_SHORT).show();
                
                return true;
            }

            @Override
            public void onLongPress(android.view.MotionEvent e) {
                // Show Edit Dialog
                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(holder.itemView.getContext());
                builder.setTitle("Edit Note");

                final android.widget.EditText input = new android.widget.EditText(holder.itemView.getContext());
                input.setText(note.getContent());
                builder.setView(input);

                builder.setPositiveButton("Save", (dialog, which) -> {
                    String newContent = input.getText().toString();
                    if (!newContent.isEmpty()) {
                        note.setContent(newContent);
                        notifyItemChanged(position);
                        android.widget.Toast.makeText(holder.itemView.getContext(), "Note Updated", android.widget.Toast.LENGTH_SHORT).show();
                    }
                });
                builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
                builder.setNeutralButton("Delete", (dialog, which) -> {
                    noteList.remove(position);
                    notifyItemRemoved(position);
                    notifyItemRangeChanged(position, noteList.size());
                    android.widget.Toast.makeText(holder.itemView.getContext(), "Note Deleted", android.widget.Toast.LENGTH_SHORT).show();
                });

                builder.show();
                
                // Show Notification: Long Press Detected
                android.widget.Toast.makeText(holder.itemView.getContext(), "Long Press Detected: Edit Mode Enabled for Note", android.widget.Toast.LENGTH_LONG).show();
            }

            @Override
            public boolean onDown(android.view.MotionEvent e) {
                return true;
            }
        });

        holder.itemView.setOnTouchListener((v, event) -> gd.onTouchEvent(event));
    }

    @Override
    public int getItemCount() {
        return noteList.size();
    }

    public static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView tvContent;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvContent = itemView.findViewById(R.id.tvNoteContent);
        }
    }
}
