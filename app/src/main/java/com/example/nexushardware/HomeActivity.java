package com.example.nexushardware;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

public class HomeActivity extends AppCompatActivity {

    public static final String EXTRA_USER_EMAIL = "USER_EMAIL";

    private Button btnBackFromHome;
    private TextView tvHomeHeader;
    private TextView tvHomeWelcome;
    private TextView tvHomeRoleBadge;
    private LinearLayout layoutHardwareList;
    private LinearLayout layoutItemGpu;
    private TextView tvItemGpuTitle;
    private TextView tvItemGpuPrice;
    private TextView tvItemGpuDesc;
    private LinearLayout layoutItemController;
    private TextView tvItemControllerTitle;
    private TextView tvItemControllerPrice;
    private TextView tvItemControllerDesc;
    private LinearLayout layoutItemSsd;
    private TextView tvItemSsdTitle;
    private TextView tvItemSsdPrice;
    private TextView tvItemSsdDesc;
    private Button btnHomeAction;

    private String selectedRole;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_home);

        btnBackFromHome = findViewById(R.id.btnBackFromHome);
        tvHomeHeader = findViewById(R.id.tvHomeHeader);
        tvHomeWelcome = findViewById(R.id.tvHomeWelcome);
        tvHomeRoleBadge = findViewById(R.id.tvHomeRoleBadge);
        layoutHardwareList = findViewById(R.id.layoutHardwareList);
        layoutItemGpu = findViewById(R.id.layoutItemGpu);
        tvItemGpuTitle = findViewById(R.id.tvItemGpuTitle);
        tvItemGpuPrice = findViewById(R.id.tvItemGpuPrice);
        tvItemGpuDesc = findViewById(R.id.tvItemGpuDesc);
        layoutItemController = findViewById(R.id.layoutItemController);
        tvItemControllerTitle = findViewById(R.id.tvItemControllerTitle);
        tvItemControllerPrice = findViewById(R.id.tvItemControllerPrice);
        tvItemControllerDesc = findViewById(R.id.tvItemControllerDesc);
        layoutItemSsd = findViewById(R.id.layoutItemSsd);
        tvItemSsdTitle = findViewById(R.id.tvItemSsdTitle);
        tvItemSsdPrice = findViewById(R.id.tvItemSsdPrice);
        tvItemSsdDesc = findViewById(R.id.tvItemSsdDesc);
        btnHomeAction = findViewById(R.id.btnHomeAction);

        selectedRole = getIntent().getStringExtra(MainActivity.EXTRA_SELECTED_ROLE);
        if (selectedRole == null || selectedRole.isEmpty()) {
            selectedRole = "BUYER";
        }

        userEmail = getIntent().getStringExtra(EXTRA_USER_EMAIL);
        if (userEmail != null && !userEmail.isEmpty()) {
            tvHomeWelcome.setText("Welcome, " + userEmail);
        }

        tvHomeRoleBadge.setText("Role: " + selectedRole);

        if ("SELLER".equals(selectedRole)) {
            btnHomeAction.setText("+ Add Hardware Listing");
        } else {
            btnHomeAction.setText("View Cart");
        }

        btnBackFromHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        layoutItemGpu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(
                        HomeActivity.this,
                        tvItemGpuTitle.getText().toString() + " (" + tvItemGpuPrice.getText().toString() + ")",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        layoutItemController.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(
                        HomeActivity.this,
                        tvItemControllerTitle.getText().toString() + " (" + tvItemControllerPrice.getText().toString() + ")",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        layoutItemSsd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(
                        HomeActivity.this,
                        tvItemSsdTitle.getText().toString() + " (" + tvItemSsdPrice.getText().toString() + ")",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        btnHomeAction.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if ("SELLER".equals(selectedRole)) {
                    Toast.makeText(
                            HomeActivity.this,
                            "Seller listing action (" + selectedRole + ")",
                            Toast.LENGTH_SHORT
                    ).show();
                } else {
                    Toast.makeText(
                            HomeActivity.this,
                            "Cart action (" + selectedRole + ")",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }
        });
    }
}