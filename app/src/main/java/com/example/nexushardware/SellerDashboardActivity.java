package com.example.nexushardware;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class SellerDashboardActivity extends AppCompatActivity {

    private TextView btnBackFromSellerDashboard;
    private TextView tvSellerDashboardTitle;
    private TextView tvSellerWelcome;
    private LinearLayout llStatTotalProducts;
    private TextView tvSellerActiveListingsCount;
    private TextView tvSellerTotalProductsLabel;
    private LinearLayout llStatTotalOrders;
    private TextView tvSellerTotalStockCount;
    private TextView tvSellerStockLabel;
    private LinearLayout llNavAddProduct;
    private TextView tvCardAddTitle;
    private TextView tvCardAddSubtitle;
    private LinearLayout llNavInventory;
    private TextView tvCardInventoryTitle;
    private TextView tvCardInventorySubtitle;
    private Button btnSellerLogout;

    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;
    private DatabaseReference productsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_dashboard);

        btnBackFromSellerDashboard = findViewById(R.id.btnBackFromSellerDashboard);
        tvSellerDashboardTitle = findViewById(R.id.tvSellerDashboardTitle);
        tvSellerWelcome = findViewById(R.id.tvSellerWelcome);
        llStatTotalProducts = findViewById(R.id.llStatTotalProducts);
        tvSellerActiveListingsCount = findViewById(R.id.tvSellerActiveListingsCount);
        tvSellerTotalProductsLabel = findViewById(R.id.tvSellerTotalProductsLabel);
        llStatTotalOrders = findViewById(R.id.llStatTotalOrders);
        tvSellerTotalStockCount = findViewById(R.id.tvSellerTotalStockCount);
        tvSellerStockLabel = findViewById(R.id.tvSellerStockLabel);
        llNavAddProduct = findViewById(R.id.llNavAddProduct);
        tvCardAddTitle = findViewById(R.id.tvCardAddTitle);
        tvCardAddSubtitle = findViewById(R.id.tvCardAddSubtitle);
        llNavInventory = findViewById(R.id.llNavInventory);
        tvCardInventoryTitle = findViewById(R.id.tvCardInventoryTitle);
        tvCardInventorySubtitle = findViewById(R.id.tvCardInventorySubtitle);
        btnSellerLogout = findViewById(R.id.btnSellerLogout);

        mAuth = FirebaseAuth.getInstance();
        FirebaseDatabase database = FirebaseDatabase.getInstance("https://nexushardware-400b2-default-rtdb.firebaseio.com");
        usersRef = database.getReference("users");
        productsRef = database.getReference("products");

        btnBackFromSellerDashboard.setOnClickListener(v -> finish());

        llNavAddProduct.setOnClickListener(v ->
                startActivity(new Intent(SellerDashboardActivity.this, AddProductActivity.class)));

        llNavInventory.setOnClickListener(v ->
                startActivity(new Intent(SellerDashboardActivity.this, MyProductsActivity.class)));

        btnSellerLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(SellerDashboardActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSellerStats();
    }

    private void loadSellerStats() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            return;
        }

        String uid = currentUser.getUid();

        usersRef.child(uid).child("fullName").get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().getValue() != null) {
                tvSellerWelcome.setText("Hello, " + task.getResult().getValue());
            }
        });

        Query sellerProducts = productsRef.orderByChild("sellerId").equalTo(uid);
        sellerProducts.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                int listingsCount = 0;
                int totalStock = 0;

                for (DataSnapshot child : snapshot.getChildren()) {
                    Product product = child.getValue(Product.class);
                    if (product != null) {
                        listingsCount++;
                        totalStock += product.getStock();
                    }
                }

                tvSellerActiveListingsCount.setText(String.valueOf(listingsCount));
                tvSellerTotalStockCount.setText(String.valueOf(totalStock));
            }

            @Override
            public void onCancelled(DatabaseError error) {
            }
        });
    }
}