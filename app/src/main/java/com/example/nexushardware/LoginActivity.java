package com.example.nexushardware;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LoginActivity extends AppCompatActivity {

    private TextView btnBackFromLogin;
    private TextView tvLoginTitle;
    private TextView tvLoginSubtitle;
    private LinearLayout llRoleBanner;
    private TextView tvSelectedRoleLabel;
    private TextView tvChangeRole;
    private TextView tvLoginEmailLabel;
    private EditText etLoginEmail;
    private TextView tvLoginPasswordLabel;
    private EditText etLoginPassword;
    private TextView tvForgotPassword;
    private Button btnLoginSubmit;
    private TextView tvNewToNexusLabel;
    private TextView tvGoToRegister;

    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;
    private String selectedRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        btnBackFromLogin = findViewById(R.id.btnBackFromLogin);
        tvLoginTitle = findViewById(R.id.tvLoginTitle);
        tvLoginSubtitle = findViewById(R.id.tvLoginSubtitle);
        llRoleBanner = findViewById(R.id.llRoleBanner);
        tvSelectedRoleLabel = findViewById(R.id.tvSelectedRoleLabel);
        tvChangeRole = findViewById(R.id.tvChangeRole);
        tvLoginEmailLabel = findViewById(R.id.tvLoginEmailLabel);
        etLoginEmail = findViewById(R.id.etLoginEmail);
        tvLoginPasswordLabel = findViewById(R.id.tvLoginPasswordLabel);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        btnLoginSubmit = findViewById(R.id.btnLoginSubmit);
        tvNewToNexusLabel = findViewById(R.id.tvNewToNexusLabel);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);

        mAuth = FirebaseAuth.getInstance();
        FirebaseDatabase database = FirebaseDatabase.getInstance("https://nexushardware-400b2-default-rtdb.firebaseio.com");
        usersRef = database.getReference("users");

        String passedRole = getIntent().getStringExtra("role");
        if (TextUtils.isEmpty(passedRole)) {
            passedRole = getIntent().getStringExtra("expectedRole");
        }
        selectedRole = TextUtils.isEmpty(passedRole) ? "BUYER" : passedRole.trim().toUpperCase();
        updateRoleDisplay();

        btnBackFromLogin.setOnClickListener(v -> finish());

        tvChangeRole.setOnClickListener(v -> {
            selectedRole = "SELLER".equals(selectedRole) ? "BUYER" : "SELLER";
            updateRoleDisplay();
        });

        tvForgotPassword.setOnClickListener(v -> {
            String email = etLoginEmail.getText().toString().trim();
            if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etLoginEmail.setError("Enter your email first to reset password");
                etLoginEmail.requestFocus();
                return;
            }
            mAuth.sendPasswordResetEmail(email).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(LoginActivity.this, "Password reset email sent.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(LoginActivity.this, "Could not send reset email.", Toast.LENGTH_SHORT).show();
                }
            });
        });

        tvGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            intent.putExtra("role", selectedRole);
            startActivity(intent);
        });

        btnLoginSubmit.setOnClickListener(v -> performLogin());
    }

    private void updateRoleDisplay() {
        String label = "SELLER".equals(selectedRole) ? "Seller" : "Buyer";
        tvSelectedRoleLabel.setText("Role: " + label);
    }

    private void performLogin() {
        String email = etLoginEmail.getText().toString().trim();
        String password = etLoginPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etLoginEmail.setError("Enter a valid email address");
            etLoginEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password) || password.length() < 6) {
            etLoginPassword.setError("Password must be at least 6 characters");
            etLoginPassword.requestFocus();
            return;
        }

        btnLoginSubmit.setEnabled(false);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, authTask -> {
                    if (!authTask.isSuccessful()) {
                        btnLoginSubmit.setEnabled(true);
                        String msg = authTask.getException() != null
                                ? authTask.getException().getMessage()
                                : "Login failed";
                        Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_LONG).show();
                        return;
                    }

                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user == null) {
                        btnLoginSubmit.setEnabled(true);
                        Toast.makeText(LoginActivity.this, "Unable to load signed-in user", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    verifyRoleAndOpenPortal(user.getUid());
                });
    }

    private void verifyRoleAndOpenPortal(String uid) {
        usersRef.child(uid).child("role").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                btnLoginSubmit.setEnabled(true);

                Object rawRole = snapshot.getValue();
                if (rawRole == null) {
                    mAuth.signOut();
                    Toast.makeText(
                            LoginActivity.this,
                            "Account role not found in database.",
                            Toast.LENGTH_LONG
                    ).show();
                    return;
                }

                String actualRole = String.valueOf(rawRole).trim().toUpperCase();

                if (!actualRole.equals(selectedRole)) {
                    mAuth.signOut();
                    Toast.makeText(
                            LoginActivity.this,
                            "Access denied: this email is registered as " + actualRole
                                    + ", not " + selectedRole + ".",
                            Toast.LENGTH_LONG
                    ).show();
                    return;
                }

                if ("SELLER".equals(actualRole)) {
                    startActivity(new Intent(LoginActivity.this, SellerDashboardActivity.class));
                    finish();
                } else if ("BUYER".equals(actualRole)) {
                    startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                    finish();
                } else {
                    mAuth.signOut();
                    Toast.makeText(
                            LoginActivity.this,
                            "Unknown role: " + actualRole,
                            Toast.LENGTH_LONG
                    ).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                btnLoginSubmit.setEnabled(true);
                mAuth.signOut();
                Toast.makeText(
                        LoginActivity.this,
                        "Database error: " + error.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }
}