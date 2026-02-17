package com.example.myapplication;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.firebase.auth.FirebaseAuth;




// MainActivity is the entry point of the app.
public class MainActivity extends AppCompatActivity {
    FirebaseAuth mAuth;

    // onCreate is the first method called when the activity is created.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // This enables the edge-to-edge display feature.
        EdgeToEdge.enable(this);

        // This line sets the user interface layout for this activity.
        // The layout is defined in the "activity_main.xml" file.
        setContentView(R.layout.activity_main);
        mAuth = FirebaseAuth.getInstance();

        // This listener is set to handle window insets, which ensures the UI
        // doesn't overlap with system bars like the status bar or navigation bar.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
