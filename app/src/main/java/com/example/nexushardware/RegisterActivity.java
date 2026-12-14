package com.example.nexushardware;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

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
                String fullName = etRegisterFullName.getText().toString().trim();
                String email = etRegisterEmail.getText().toString().trim();
                String password = etRegisterPassword.getText().toString().trim();
                String confirmPassword = etRegisterConfirmPassword.getText().toString().trim();

                if (TextUtils.isEmpty(fullName)) {
                    etRegisterFullName.setError("Full name is required");
                    return;
                }
                if (TextUtils.isEmpty(email)) {
                    etRegisterEmail.setError("Email is required");
                    return;
                }
                if (TextUtils.isEmpty(password)) {
                    etRegisterPassword.setError("Password is required");
                    return;
                }
                if (!password.equals(confirmPassword)) {
                    etRegisterConfirmPassword.setError("Passwords do not match");
                    return;
                }

                Toast.makeText(
                        RegisterActivity.this,
                        "Account created as " + selectedRole + " (" + fullName + ")",
                        Toast.LENGTH_SHORT
                ).show();
                finish();
            }
        });
    }
}