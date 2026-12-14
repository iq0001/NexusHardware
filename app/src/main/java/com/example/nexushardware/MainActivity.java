package com.example.nexushardware;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_SELECTED_ROLE = "SELECTED_ROLE";

    private TextView tvAppHeader;
    private TextView tvChooseRoleTitle;
    private TextView tvChooseRoleSubtitle;
    private LinearLayout layoutBuyerRole;
    private TextView tvBuyerTitle;
    private TextView tvBuyerDesc;
    private LinearLayout layoutSellerRole;
    private TextView tvSellerTitle;
    private TextView tvSellerDesc;
    private TextView tvRoleFooterNote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        tvAppHeader = findViewById(R.id.tvAppHeader);
        tvChooseRoleTitle = findViewById(R.id.tvChooseRoleTitle);
        tvChooseRoleSubtitle = findViewById(R.id.tvChooseRoleSubtitle);
        layoutBuyerRole = findViewById(R.id.layoutBuyerRole);
        tvBuyerTitle = findViewById(R.id.tvBuyerTitle);
        tvBuyerDesc = findViewById(R.id.tvBuyerDesc);
        layoutSellerRole = findViewById(R.id.layoutSellerRole);
        tvSellerTitle = findViewById(R.id.tvSellerTitle);
        tvSellerDesc = findViewById(R.id.tvSellerDesc);
        tvRoleFooterNote = findViewById(R.id.tvRoleFooterNote);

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
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.putExtra(EXTRA_SELECTED_ROLE, role);
        startActivity(intent);
    }
}