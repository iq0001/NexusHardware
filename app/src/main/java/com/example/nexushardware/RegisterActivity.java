package com.example.nexushardware;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private TextView btnBackFromRegister;
    private TextView tvRegisterTitle;
    private TextView tvRegisterRoleSubtitle;
    private TextView tvRegisterChangeRole;
    private TextView tvFullNameLabel;
    private EditText etRegisterFullName;
    private TextView tvRegisterEmailLabel;
    private EditText etRegisterEmail;
    private TextView tvRegisterPasswordLabel;
    private EditText etRegisterPassword;
    private TextView tvPasswordHint;
    private TextView tvConfirmPasswordLabel;
    private EditText etRegisterConfirmPassword;
    private TextView tvTermsNotice;
    private Button btnRegisterSubmit;
    private TextView tvGoToLogin;

    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;
    private String selectedRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        btnBackFromRegister = findViewById(R.id.btnBackFromRegister);
        tvRegisterTitle = findViewById(R.id.tvRegisterTitle);
        tvRegisterRoleSubtitle = findViewById(R.id.tvRegisterRoleSubtitle);
        tvRegisterChangeRole = findViewById(R.id.tvRegisterChangeRole);
        tvFullNameLabel = findViewById(R.id.tvFullNameLabel);
        etRegisterFullName = findViewById(R.id.etRegisterFullName);
        tvRegisterEmailLabel = findViewById(R.id.tvRegisterEmailLabel);
        etRegisterEmail = findViewById(R.id.etRegisterEmail);
        tvRegisterPasswordLabel = findViewById(R.id.tvRegisterPasswordLabel);
        etRegisterPassword = findViewById(R.id.etRegisterPassword);
        tvPasswordHint = findViewById(R.id.tvPasswordHint);
        tvConfirmPasswordLabel = findViewById(R.id.tvConfirmPasswordLabel);
        etRegisterConfirmPassword = findViewById(R.id.etRegisterConfirmPassword);
        tvTermsNotice = findViewById(R.id.tvTermsNotice);
        btnRegisterSubmit = findViewById(R.id.btnRegisterSubmit);
        tvGoToLogin = findViewById(R.id.tvGoToLogin);

        mAuth = FirebaseAuth.getInstance();
        FirebaseDatabase database = FirebaseDatabase.getInstance("https://nexushardware-400b2-default-rtdb.firebaseio.com");
        usersRef = database.getReference("users");

        String passedRole = getIntent().getStringExtra("role");
        if (TextUtils.isEmpty(passedRole)) {
            passedRole = getIntent().getStringExtra("expectedRole");
        }
        selectedRole = TextUtils.isEmpty(passedRole) ? "BUYER" : passedRole.trim().toUpperCase();
        updateRoleLabel();

        btnBackFromRegister.setOnClickListener(v -> finish());

        tvRegisterChangeRole.setOnClickListener(v -> {
            selectedRole = "SELLER".equals(selectedRole) ? "BUYER" : "SELLER";
            updateRoleLabel();
        });

        tvGoToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            intent.putExtra("role", selectedRole);
            startActivity(intent);
            finish();
        });

        btnRegisterSubmit.setOnClickListener(v -> registerUser());
    }

    private void updateRoleLabel() {
        String label = "SELLER".equals(selectedRole) ? "Seller" : "Buyer";
        tvRegisterRoleSubtitle.setText("Your selected role: " + label);
    }

    private void registerUser() {
        String fullName = etRegisterFullName.getText().toString().trim();
        String email = etRegisterEmail.getText().toString().trim();
        String password = etRegisterPassword.getText().toString().trim();
        String confirmPassword = etRegisterConfirmPassword.getText().toString().trim();

        if (TextUtils.isEmpty(fullName)) {
            etRegisterFullName.setError("Enter your full name");
            etRegisterFullName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etRegisterEmail.setError("Enter a valid email address");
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
                .addOnCompleteListener(this, authTask -> {
                    if (!authTask.isSuccessful()) {
                        btnRegisterSubmit.setEnabled(true);
                        String err = authTask.getException() != null
                                ? authTask.getException().getMessage()
                                : "Registration failed";
                        Toast.makeText(RegisterActivity.this, err, Toast.LENGTH_LONG).show();
                        return;
                    }

                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user == null) {
                        btnRegisterSubmit.setEnabled(true);
                        Toast.makeText(RegisterActivity.this, "Account created, please sign in", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Map<String, Object> profile = new HashMap<>();
                    profile.put("uid", user.getUid());
                    profile.put("fullName", fullName);
                    profile.put("email", email);
                    profile.put("role", selectedRole);

                    usersRef.child(user.getUid()).setValue(profile).addOnCompleteListener(dbTask -> {
                        btnRegisterSubmit.setEnabled(true);
                        if (!dbTask.isSuccessful()) {
                            String err = dbTask.getException() != null
                                    ? dbTask.getException().getMessage()
                                    : "Could not save profile";
                            Toast.makeText(RegisterActivity.this, err, Toast.LENGTH_LONG).show();
                            return;
                        }

                        Toast.makeText(RegisterActivity.this, "Account created as " + selectedRole, Toast.LENGTH_SHORT).show();
                        if ("SELLER".equals(selectedRole)) {
                            startActivity(new Intent(RegisterActivity.this, SellerDashboardActivity.class));
                        } else {
                            startActivity(new Intent(RegisterActivity.this, HomeActivity.class));
                        }
                        finish();
                    });
                });
    }
}