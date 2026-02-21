package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class DashboardActivity extends AppCompatActivity {

    Button btnTasks, btnNotes, btnReminders, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Check for Gesture Navigation (Returning from Tasks/Notes)
        if (getIntent().hasExtra("FROM_GESTURE")) {
            String tempGesture = getIntent().getStringExtra("FROM_GESTURE");
            if ("RIGHT_SWIPE_BACK".equals(tempGesture)) { // From Tasks
                new android.os.Handler().postDelayed(() -> {
                    com.google.android.material.snackbar.Snackbar.make(findViewById(android.R.id.content), "Gesture Detected: Right Swipe → Home Screen Loaded", com.google.android.material.snackbar.Snackbar.LENGTH_LONG).show();
                }, 300);
            } else if ("LEFT_SWIPE_BACK".equals(tempGesture)) { // From Notes
                new android.os.Handler().postDelayed(() -> {
                    com.google.android.material.snackbar.Snackbar.make(findViewById(android.R.id.content), "Gesture Detected: Left Swipe → Home Screen Loaded", com.google.android.material.snackbar.Snackbar.LENGTH_LONG).show();
                }, 300);
            }
        }

        // Linking UI components
        btnTasks = findViewById(R.id.btnTasks);
        btnNotes = findViewById(R.id.btnNotes);
        btnReminders = findViewById(R.id.btnReminders);
        btnLogout = findViewById(R.id.btnLogout);

        ImageView ivToolbarProfile = findViewById(R.id.ivToolbarProfile);
        com.google.firebase.auth.FirebaseUser user = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();

        if (user != null) {
            // Save email to SharedPreferences as requested
            android.content.SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
            android.content.SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("user_email", user.getEmail());
            editor.apply();

            // Load Profile Picture using Glide
            com.bumptech.glide.Glide.with(this)
                    .load(user.getPhotoUrl())
                    .placeholder(android.R.drawable.ic_menu_myplaces)
                    .circleCrop()
                    .into(ivToolbarProfile);
        }

        ivToolbarProfile.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, ProfileActivity.class));
        });

        // Load HomeFragment (Lab Experiment 3 Requirement)
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new HomeFragment())
                    .commit();
        }

        // Temporary actions (can be replaced later)
        // Navigation actions
        btnTasks.setOnClickListener(v -> {
            startActivity(new Intent(this, TasksActivity.class));
        });

        btnNotes.setOnClickListener(v -> {
            startActivity(new Intent(this, NotesActivity.class));
        });

        btnReminders.setOnClickListener(v ->
                Toast.makeText(this, "Reminders coming soon!", Toast.LENGTH_SHORT).show()
        );

        btnLogout.setOnClickListener(v -> {
            // Sign out from Firebase
            com.google.firebase.auth.FirebaseAuth.getInstance().signOut();

            // Sign out from Google to allow account selection next time
            com.google.android.gms.auth.api.signin.GoogleSignInOptions gso = new com.google.android.gms.auth.api.signin.GoogleSignInOptions.Builder(com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestIdToken(getString(R.string.default_web_client_id))
                    .requestEmail()
                    .build();
            
            com.google.android.gms.auth.api.signin.GoogleSignInClient mGoogleSignInClient = com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(this, gso);
            mGoogleSignInClient.signOut().addOnCompleteListener(this, task -> {
                Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, LoginActivity.class);
                // Clear back stack so user can't go back to dashboard
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        });
        // Gesture Detection
        final android.view.GestureDetector gestureDetector = new android.view.GestureDetector(this, new android.view.GestureDetector.SimpleOnGestureListener() {
            private static final int SWIPE_THRESHOLD = 100;
            private static final int SWIPE_VELOCITY_THRESHOLD = 100;

            @Override
            public boolean onDown(android.view.MotionEvent e) {
                return true;
            }

            @Override
            public boolean onFling(android.view.MotionEvent e1, android.view.MotionEvent e2, float velocityX, float velocityY) {
                boolean result = false;
                try {
                    float diffY = e2.getY() - e1.getY();
                    float diffX = e2.getX() - e1.getX();
                    if (Math.abs(diffX) > Math.abs(diffY)) {
                        if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                            if (diffX > 0) {
                                // Right Swipe -> Notes
                                Intent intent = new Intent(DashboardActivity.this, NotesActivity.class);
                                intent.putExtra("FROM_GESTURE", "RIGHT_SWIPE");
                                startActivity(intent);
                                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                            } else {
                                // Left Swipe -> Tasks
                                Intent intent = new Intent(DashboardActivity.this, TasksActivity.class);
                                intent.putExtra("FROM_GESTURE", "LEFT_SWIPE");
                                startActivity(intent);
                                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                            }
                            result = true;
                        }
                    }
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
                return result;
            }
        });

        // Attach touch listener to the root layout and all major containers to ensure swipes are caught
        findViewById(R.id.contentSection).setOnTouchListener((v, event) -> gestureDetector.onTouchEvent(event));
        findViewById(android.R.id.content).setOnTouchListener((v, event) -> gestureDetector.onTouchEvent(event));
    }
}
