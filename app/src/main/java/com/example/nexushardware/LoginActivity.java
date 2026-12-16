package com.example.nexushardware;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class LoginActivity extends AppCompatActivity {

    private Button btnBackToRole;
    private TextView tvLoginHeader;
    private TextView tvLoginTitle;
    private TextView tvSelectedRoleBadge;
    private TextView tvEmailLabel;
    private EditText etLoginEmail;
    private TextView tvPasswordLabel;
    private EditText etLoginPassword;
    private Button btnLoginSubmit;
    private TextView tvNoAccountPrompt;
    private TextView tvGoToRegister;

    private String selectedRole;
    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);

        btnBackToRole = findViewById(R.id.btnBackToRole);
        tvLoginHeader = findViewById(R.id.tvLoginHeader);
        tvLoginTitle = findViewById(R.id.tvLoginTitle);
        tvSelectedRoleBadge = findViewById(R.id.tvSelectedRoleBadge);
        tvEmailLabel = findViewById(R.id.tvEmailLabel);
        etLoginEmail = findViewById(R.id.etLoginEmail);
        tvPasswordLabel = findViewById(R.id.tvPasswordLabel);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        btnLoginSubmit = findViewById(R.id.btnLoginSubmit);
        tvNoAccountPrompt = findViewById(R.id.tvNoAccountPrompt);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);

        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("users");

        selectedRole = getIntent().getStringExtra(MainActivity.EXTRA_SELECTED_ROLE);
        if (selectedRole == null || selectedRole.isEmpty()) {
            selectedRole = "BUYER";
        }

        tvSelectedRoleBadge.setText("Role: " + selectedRole);

        btnBackToRole.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnLoginSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String email = etLoginEmail.getText().toString().trim();
                String password = etLoginPassword.getText().toString().trim();

                if (TextUtils.isEmpty(email)) {
                    etLoginEmail.setError("Email is required");
                    etLoginEmail.requestFocus();
                    return;
                }
                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    etLoginEmail.setError("Enter a valid email address (e.g. name@example.com)");
                    etLoginEmail.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(password)) {
                    etLoginPassword.setError("Password is required");
                    etLoginPassword.requestFocus();
                    return;
                }
                if (password.length() < 6) {
                    etLoginPassword.setError("Password must be at least 6 characters");
                    etLoginPassword.requestFocus();
                    return;
                }

                btnLoginSubmit.setEnabled(false);

                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(LoginActivity.this, new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()) {
                                    FirebaseUser user = mAuth.getCurrentUser();
                                    if (user != null) {
                                        usersRef.child(user.getUid()).get()
                                                .addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
                                                    @Override
                                                    public void onComplete(@NonNull Task<DataSnapshot> dbTask) {
                                                        btnLoginSubmit.setEnabled(true);
                                                        String finalRole = selectedRole;
                                                        if (dbTask.isSuccessful() && dbTask.getResult().exists()) {
                                                            String savedRole = dbTask.getResult().child("role").getValue(String.class);
                                                            if (savedRole != null && !savedRole.isEmpty()) {
                                                                finalRole = savedRole;
                                                            }
                                                        }

                                                        Toast.makeText(LoginActivity.this, "Welcome back!", Toast.LENGTH_SHORT).show();
                                                        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                                                        intent.putExtra(MainActivity.EXTRA_SELECTED_ROLE, finalRole);
                                                        intent.putExtra(HomeActivity.EXTRA_USER_EMAIL, email);
                                                        startActivity(intent);
                                                        finish();
                                                    }
                                                });
                                    } else {
                                        btnLoginSubmit.setEnabled(true);
                                    }
                                } else {
                                    btnLoginSubmit.setEnabled(true);
                                    String errorMsg = task.getException() != null
                                            ? task.getException().getMessage()
                                            : "Invalid email or password";
                                    Toast.makeText(LoginActivity.this, "Login denied: " + errorMsg, Toast.LENGTH_LONG).show();
                                }
                            }
                        });
            }
        });

        tvGoToRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                intent.putExtra(MainActivity.EXTRA_SELECTED_ROLE, selectedRole);
                startActivity(intent);
            }
        });
    }
}