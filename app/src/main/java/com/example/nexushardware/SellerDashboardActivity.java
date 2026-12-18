package com.example.nexushardware;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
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

    private TextView tvSellerDashboardTitle;
    private Button btnSellerLogout;
    private TextView tvSellerWelcome;
    private TextView tvSellerStatsLabel;
    private TextView tvSellerActiveListingsCount;
    private TextView tvSellerTotalStockCount;
    private Button btnDashboardAddProduct;
    private Button btnDashboardMyProducts;
    private Button btnDashboardPreviewStore;

    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;
    private DatabaseReference productsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_dashboard);

        tvSellerDashboardTitle = findViewById(R.id.tvSellerDashboardTitle);
        btnSellerLogout = findViewById(R.id.btnSellerLogout);
        tvSellerWelcome = findViewById(R.id.tvSellerWelcome);
        tvSellerStatsLabel = findViewById(R.id.tvSellerStatsLabel);
        tvSellerActiveListingsCount = findViewById(R.id.tvSellerActiveListingsCount);
        tvSellerTotalStockCount = findViewById(R.id.tvSellerTotalStockCount);
        btnDashboardAddProduct = findViewById(R.id.btnDashboardAddProduct);
        btnDashboardMyProducts = findViewById(R.id.btnDashboardMyProducts);
        btnDashboardPreviewStore = findViewById(R.id.btnDashboardPreviewStore);

        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("users");
        productsRef = FirebaseDatabase.getInstance().getReference("products");

        btnDashboardAddProduct.setOnClickListener(v ->
                startActivity(new Intent(SellerDashboardActivity.this, AddProductActivity.class)));

        btnDashboardMyProducts.setOnClickListener(v ->
                startActivity(new Intent(SellerDashboardActivity.this, MyProductsActivity.class)));

        btnDashboardPreviewStore.setOnClickListener(v ->
                startActivity(new Intent(SellerDashboardActivity.this, HomeActivity.class)));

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
        if (currentUser == null) return;

        String uid = currentUser.getUid();

        usersRef.child(uid).child("fullName").get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().getValue() != null) {
                tvSellerWelcome.setText("Welcome back, " + task.getResult().getValue());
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

                tvSellerActiveListingsCount.setText("Active Listings: " + listingsCount);
                tvSellerTotalStockCount.setText("Total Units in Stock: " + totalStock);
            }

            @Override
            public void onCancelled(DatabaseError error) {
            }
        });
    }
}