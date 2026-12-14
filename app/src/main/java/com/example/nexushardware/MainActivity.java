package com.example.nexushardware;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        LinearLayout layoutBuyerRole = findViewById(R.id.layoutBuyerRole);
        LinearLayout layoutSellerRole = findViewById(R.id.layoutSellerRole);

        layoutBuyerRole.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openLoginWithRole("BUYER");
            }
        });

        layoutSellerRole.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openLoginWithRole("SELLER");
            }
        });
    }

    private void openLoginWithRole(String role) {
        Toast.makeText(this, "Selected role: " + role, Toast.LENGTH_SHORT).show();




    }
}