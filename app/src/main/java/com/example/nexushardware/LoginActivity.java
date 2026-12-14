package com.example.nexushardware;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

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
                String email = etLoginEmail.getText().toString().trim();
                String password = etLoginPassword.getText().toString().trim();

                if (TextUtils.isEmpty(email)) {
                    etLoginEmail.setError("Email is required");
                    return;
                }
                if (TextUtils.isEmpty(password)) {
                    etLoginPassword.setError("Password is required");
                    return;
                }

                Toast.makeText(
                        LoginActivity.this,
                        "Logging in as " + selectedRole + " (" + email + ")",
                        Toast.LENGTH_SHORT
                ).show();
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