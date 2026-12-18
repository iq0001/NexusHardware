package com.example.nexushardware;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvBrandMark;
    private TextView tvBrandName;
    private TextView tvChooseRoleTitle;
    private TextView tvChooseRoleSubtitle;
    private LinearLayout llSelectBuyer;
    private TextView tvBuyerRoleTitle;
    private TextView tvBuyerRoleDesc;
    private LinearLayout llSelectSeller;
    private TextView tvSellerRoleTitle;
    private TextView tvSellerRoleDesc;
    private TextView tvRoleFooterNote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvBrandMark = findViewById(R.id.tvBrandMark);
        tvBrandName = findViewById(R.id.tvBrandName);
        tvChooseRoleTitle = findViewById(R.id.tvChooseRoleTitle);
        tvChooseRoleSubtitle = findViewById(R.id.tvChooseRoleSubtitle);
        llSelectBuyer = findViewById(R.id.llSelectBuyer);
        tvBuyerRoleTitle = findViewById(R.id.tvBuyerRoleTitle);
        tvBuyerRoleDesc = findViewById(R.id.tvBuyerRoleDesc);
        llSelectSeller = findViewById(R.id.llSelectSeller);
        tvSellerRoleTitle = findViewById(R.id.tvSellerRoleTitle);
        tvSellerRoleDesc = findViewById(R.id.tvSellerRoleDesc);
        tvRoleFooterNote = findViewById(R.id.tvRoleFooterNote);

        llSelectBuyer.setOnClickListener(v -> openLoginWithRole("BUYER"));
        llSelectSeller.setOnClickListener(v -> openLoginWithRole("SELLER"));
    }

    private void openLoginWithRole(String role) {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.putExtra("role", role);
        startActivity(intent);
    }
}