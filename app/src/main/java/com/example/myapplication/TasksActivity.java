package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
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

public class TasksActivity extends AppCompatActivity {

    private ArrayList<Task> taskList;
    private TaskAdapter adapter;
    private EditText etTitle, etDesc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tasks);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Check for Gesture Navigation
        if (getIntent().hasExtra("FROM_GESTURE") && "LEFT_SWIPE".equals(getIntent().getStringExtra("FROM_GESTURE"))) {
            // Delay slightly to ensure transition is mostly done
            new android.os.Handler().postDelayed(() -> {
                com.google.android.material.snackbar.Snackbar.make(findViewById(android.R.id.content), "Gesture Detected: Left Swipe → Tasks Screen Loaded", com.google.android.material.snackbar.Snackbar.LENGTH_LONG).show();
            }, 300);
        }

        etTitle = findViewById(R.id.etTaskTitle);
        etDesc = findViewById(R.id.etTaskDescription);
        Button btnSave = findViewById(R.id.btnSaveTask);
        RecyclerView recyclerView = findViewById(R.id.rvTasks);
        TextView tvTaskCount = findViewById(R.id.tvTaskCount);

        // Initialize List and Adapter
        taskList = new ArrayList<>();
        adapter = new TaskAdapter(taskList);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Add dummy data for testing
        taskList.add(new Task("Study for MADL", "Finish experiment 3", "Today", "High"));
        adapter.notifyDataSetChanged();
        tvTaskCount.setText("Total Tasks: " + taskList.size());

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
                            if (diffX > 0) {
                                // Right Swipe -> Navigate Back to Home
                                android.content.Intent intent = new android.content.Intent(TasksActivity.this, DashboardActivity.class);
                                intent.putExtra("FROM_GESTURE", "RIGHT_SWIPE_BACK");
                                startActivity(intent);
                                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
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

        // Attach to root view
        findViewById(android.R.id.content).setOnTouchListener((v, event) -> gestureDetector.onTouchEvent(event));

        // Add Task Gestures
        btnSave.setOnClickListener(v -> saveTask("Low"));
        btnSave.setOnLongClickListener(v -> {
            saveTask("High");
            return true;
        });

        // Swipe Gestures for Tasks
        new androidx.recyclerview.widget.ItemTouchHelper(new androidx.recyclerview.widget.ItemTouchHelper.SimpleCallback(0, androidx.recyclerview.widget.ItemTouchHelper.LEFT | androidx.recyclerview.widget.ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@androidx.annotation.NonNull RecyclerView recyclerView, @androidx.annotation.NonNull RecyclerView.ViewHolder viewHolder, @androidx.annotation.NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@androidx.annotation.NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                if (direction == androidx.recyclerview.widget.ItemTouchHelper.LEFT) {
                    // Swipe Left -> Delete
                    taskList.remove(position);
                    adapter.notifyItemRemoved(position);
                    tvTaskCount.setText("Total Tasks: " + taskList.size());
                    Toast.makeText(TasksActivity.this, "Task Deleted", Toast.LENGTH_SHORT).show();
                } else {
                    // Swipe Right -> Complete
                    taskList.get(position).setCompleted(true);
                    adapter.notifyItemChanged(position);
                    Toast.makeText(TasksActivity.this, "Task Marked as Completed", Toast.LENGTH_SHORT).show();
                }
            }
        }).attachToRecyclerView(recyclerView);
    }

    private void saveTask(String priority) {
        String title = etTitle.getText().toString();
        String desc = etDesc.getText().toString();

        if (!title.isEmpty()) {
            taskList.add(new Task(title, desc, "Just now", priority));
            adapter.notifyItemInserted(taskList.size() - 1);
            ((android.widget.TextView)findViewById(R.id.tvTaskCount)).setText("Total Tasks: " + taskList.size());
            
            etTitle.setText("");
            etDesc.setText("");
            
            String msg = priority.equals("High") ? "High Priority Task Added" : "Low Priority Task Added";
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Enter a title", Toast.LENGTH_SHORT).show();
        }
    }
}
