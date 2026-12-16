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
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private Button btnBackToLogin;
    private TextView tvRegisterHeader;
    private TextView tvRegisterTitle;
    private TextView tvRegisterRoleBadge;
    private TextView tvFullNameLabel;
    private EditText etRegisterFullName;
    private TextView tvRegisterEmailLabel;
    private EditText etRegisterEmail;
    private TextView tvRegisterPasswordLabel;
    private EditText etRegisterPassword;
    private TextView tvConfirmPasswordLabel;
    private EditText etRegisterConfirmPassword;
    private Button btnRegisterSubmit;
    private TextView tvAlreadyAccountPrompt;
    private TextView tvGoToLogin;

    private String selectedRole;
    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_register);

        btnBackToLogin = findViewById(R.id.btnBackToLogin);
        tvRegisterHeader = findViewById(R.id.tvRegisterHeader);
        tvRegisterTitle = findViewById(R.id.tvRegisterTitle);
        tvRegisterRoleBadge = findViewById(R.id.tvRegisterRoleBadge);
        tvFullNameLabel = findViewById(R.id.tvFullNameLabel);
        etRegisterFullName = findViewById(R.id.etRegisterFullName);
        tvRegisterEmailLabel = findViewById(R.id.tvRegisterEmailLabel);
        etRegisterEmail = findViewById(R.id.etRegisterEmail);
        tvRegisterPasswordLabel = findViewById(R.id.tvRegisterPasswordLabel);
        etRegisterPassword = findViewById(R.id.etRegisterPassword);
        tvConfirmPasswordLabel = findViewById(R.id.tvConfirmPasswordLabel);
        etRegisterConfirmPassword = findViewById(R.id.etRegisterConfirmPassword);
        btnRegisterSubmit = findViewById(R.id.btnRegisterSubmit);
        tvAlreadyAccountPrompt = findViewById(R.id.tvAlreadyAccountPrompt);
        tvGoToLogin = findViewById(R.id.tvGoToLogin);

        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("users");

        selectedRole = getIntent().getStringExtra(MainActivity.EXTRA_SELECTED_ROLE);
        if (selectedRole == null || selectedRole.isEmpty()) {
            selectedRole = "BUYER";
        }

        tvRegisterRoleBadge.setText("Role: " + selectedRole);

        btnBackToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        tvGoToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnRegisterSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String fullName = etRegisterFullName.getText().toString().trim();
                final String email = etRegisterEmail.getText().toString().trim();
                String password = etRegisterPassword.getText().toString().trim();
                String confirmPassword = etRegisterConfirmPassword.getText().toString().trim();

                if (TextUtils.isEmpty(fullName)) {
                    etRegisterFullName.setError("Full name is required");
                    etRegisterFullName.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(email)) {
                    etRegisterEmail.setError("Email is required");
                    etRegisterEmail.requestFocus();
                    return;
                }
                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    etRegisterEmail.setError("Enter a valid email address (e.g. name@example.com)");
                    etRegisterEmail.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(password) || password.length() < 6) {
                    etRegisterPassword.setError("Password must be at least 6 characters");
                    etRegisterPassword.requestFocus();
                    return;
                }
                if (!password.equals(confirmPassword)) {
                    etRegisterConfirmPassword.setError("Passwords do not match");
                    etRegisterConfirmPassword.requestFocus();
                    return;
                }

                btnRegisterSubmit.setEnabled(false);

                mAuth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(RegisterActivity.this, new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()) {
                                    FirebaseUser currentUser = mAuth.getCurrentUser();
                                    String uid = currentUser != null ? currentUser.getUid() : usersRef.push().getKey();

                                    Map<String, Object> userRecord = new HashMap<>();
                                    userRecord.put("fullName", fullName);
                                    userRecord.put("email", email);
                                    userRecord.put("role", selectedRole);

                                    usersRef.child(uid).setValue(userRecord)
                                            .addOnCompleteListener(new OnCompleteListener<Void>() {
                                                @Override
                                                public void onComplete(@NonNull Task<Void> dbTask) {
                                                    btnRegisterSubmit.setEnabled(true);
                                                    if (dbTask.isSuccessful()) {
                                                        Toast.makeText(
                                                                RegisterActivity.this,
                                                                "Account created as " + selectedRole + " (" + fullName + ")",
                                                                Toast.LENGTH_SHORT
                                                        ).show();

                                                        Intent intent = new Intent(RegisterActivity.this, HomeActivity.class);
                                                        intent.putExtra(MainActivity.EXTRA_SELECTED_ROLE, selectedRole);
                                                        intent.putExtra(HomeActivity.EXTRA_USER_EMAIL, email);
                                                        startActivity(intent);
                                                        finish();
                                                    } else {
                                                        Toast.makeText(
                                                                RegisterActivity.this,
                                                                "Database error: " + dbTask.getException().getMessage(),
                                                                Toast.LENGTH_LONG
                                                        ).show();
                                                    }
                                                }
                                            });
                                } else {
                                    btnRegisterSubmit.setEnabled(true);
                                    String errorMsg = task.getException() != null
                                            ? task.getException().getMessage()
                                            : "Registration failed";
                                    Toast.makeText(
                                            RegisterActivity.this,
                                            "Registration failed: " + errorMsg,
                                            Toast.LENGTH_LONG
                                    ).show();
                                }
                            }
                        });
            }
        });
    }
}