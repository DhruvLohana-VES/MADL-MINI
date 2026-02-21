package com.example.myapplication;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class NotesActivity extends AppCompatActivity {

    private ArrayList<Note> noteList;
    private NoteAdapter adapter;
    private EditText etNote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_notes);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Check for Gesture Navigation
        if (getIntent().hasExtra("FROM_GESTURE") && "RIGHT_SWIPE".equals(getIntent().getStringExtra("FROM_GESTURE"))) {
            // Delay slightly to ensure transition is mostly done
            new android.os.Handler().postDelayed(() -> {
                com.google.android.material.snackbar.Snackbar.make(findViewById(android.R.id.content), "Gesture Detected: Right Swipe → Notes Screen Loaded", com.google.android.material.snackbar.Snackbar.LENGTH_LONG).show();
            }, 300);
        }

        etNote = findViewById(R.id.etNotes);
        Button btnSave = findViewById(R.id.btnSaveNote);
        RecyclerView recyclerView = findViewById(R.id.rvNotes);
        TextView tvNoteCount = findViewById(R.id.tvNoteCount);

        // Initialize List and Adapter
        noteList = new ArrayList<>();
        adapter = new NoteAdapter(noteList);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        
        // Initial Count
        tvNoteCount.setText("Total Notes: " + noteList.size());

        // Gesture Detection for Navigation (Back to Home)
        final android.view.GestureDetector gestureDetector = new android.view.GestureDetector(this, new android.view.GestureDetector.SimpleOnGestureListener() {
            private static final int SWIPE_THRESHOLD = 100;
            private static final int SWIPE_VELOCITY_THRESHOLD = 100;

            @Override
            public boolean onDown(android.view.MotionEvent e) {
                return true;
            }

            @Override
            public boolean onFling(android.view.MotionEvent e1, android.view.MotionEvent e2, float velocityX, float velocityY) {
                try {
                    float diffY = e2.getY() - e1.getY();
                    float diffX = e2.getX() - e1.getX();
                    if (Math.abs(diffX) > Math.abs(diffY)) {
                        if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                            if (diffX < 0) {
                                // Left Swipe -> Navigate Back to Home
                                android.content.Intent intent = new android.content.Intent(NotesActivity.this, DashboardActivity.class);
                                intent.putExtra("FROM_GESTURE", "LEFT_SWIPE_BACK");
                                startActivity(intent);
                                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                                return true;
                            }
                        }
                    }
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
                return false;
            }
        });

        findViewById(android.R.id.content).setOnTouchListener((v, event) -> gestureDetector.onTouchEvent(event));

        btnSave.setOnClickListener(v -> {
            String content = etNote.getText().toString();

            if (!content.isEmpty()) {
                noteList.add(new Note(content));
                adapter.notifyItemInserted(noteList.size() - 1);
                tvNoteCount.setText("Total Notes: " + noteList.size());
                
                etNote.setText("");
                Toast.makeText(this, "Note Saved", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
