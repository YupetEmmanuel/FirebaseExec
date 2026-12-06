package com.example.firebaseexec;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private FirebaseFirestore firestore;
    private EditText etFirstName, etLastName, etDescription;
    private Button btnSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firestore
        firestore = FirebaseFirestore.getInstance();

        // Initialize UI views from activity_main.xml
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etDescription = findViewById(R.id.etDescription);
        btnSubmit = findViewById(R.id.btnSubmit);

        // Set click listener on the submit button to collect input and upload to Firebase
        btnSubmit.setOnClickListener(v -> {
            Toast.makeText(MainActivity.this, "Submit clicked", Toast.LENGTH_SHORT).show();

            String firstName = etFirstName.getText().toString().trim();
            String lastName = etLastName.getText().toString().trim();
            String description = etDescription.getText().toString().trim();

            if (TextUtils.isEmpty(firstName)) {
                etFirstName.setError("First name is required");
                etFirstName.requestFocus();
                Toast.makeText(MainActivity.this, "Please enter First Name", Toast.LENGTH_SHORT).show();
                return;
            }

            // Put the three inputted items into the user map variable
            Map<String, Object> user = new HashMap<>();
            user.put("firstname", firstName);
            user.put("lastname", lastName);
            user.put("description", description);



            Log.d(TAG, "Uploading user: " + firstName + ", " + lastName + ", " + description);

            firestore.collection("users").add(user)
                    .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                        @Override
                        public void onSuccess(DocumentReference documentReference) {
                            Toast.makeText(MainActivity.this, "Successfully saved to Firebase!", Toast.LENGTH_SHORT).show();
                            Log.d(TAG, "Document added with ID: " + documentReference.getId());
                            // Clear inputs after successful save
                            etFirstName.setText("");
                            etLastName.setText("");
                            etDescription.setText("");
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Toast.makeText(MainActivity.this, "Firebase Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            Log.e(TAG, "Error adding document", e);
                        }
                    });
        });
    }
}