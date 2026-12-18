package com.example.nexushardware;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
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
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.Locale;

public class MyProductsActivity extends AppCompatActivity {

    private Button btnBackFromMyProducts;
    private Button btnGoToAddProduct;
    private TextView tvMyProductsHeader;
    private TextView tvMyProductsStatus;
    private LinearLayout llMyProductsContainer;

    private FirebaseAuth mAuth;
    private DatabaseReference productsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_products);

        btnBackFromMyProducts = findViewById(R.id.btnBackFromMyProducts);
        btnGoToAddProduct = findViewById(R.id.btnGoToAddProduct);
        tvMyProductsHeader = findViewById(R.id.tvMyProductsHeader);
        tvMyProductsStatus = findViewById(R.id.tvMyProductsStatus);
        llMyProductsContainer = findViewById(R.id.llMyProductsContainer);

        mAuth = FirebaseAuth.getInstance();
        productsRef = FirebaseDatabase.getInstance().getReference("products");

        btnBackFromMyProducts.setOnClickListener(v -> finish());
        btnGoToAddProduct.setOnClickListener(v ->
                startActivity(new Intent(MyProductsActivity.this, AddProductActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSellerProducts();
    }

    private void loadSellerProducts() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            tvMyProductsStatus.setText("Not signed in.");
            return;
        }

        llMyProductsContainer.removeAllViews();
        tvMyProductsStatus.setText("Loading your listings...");

        Query sellerQuery = productsRef.orderByChild("sellerId").equalTo(currentUser.getUid());
        sellerQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                llMyProductsContainer.removeAllViews();
                int count = 0;

                for (DataSnapshot child : snapshot.getChildren()) {
                    Product product = child.getValue(Product.class);
                    if (product != null) {
                        if (product.getProductId() == null) {
                            product.setProductId(child.getKey());
                        }
                        addProductCard(product);
                        count++;
                    }
                }

                if (count == 0) {
                    tvMyProductsStatus.setText("No listings yet. Tap '+ Add Product' to post hardware.");
                } else {
                    tvMyProductsStatus.setText(count + " active listing(s)");
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                tvMyProductsStatus.setText("Failed to load listings.");
                Toast.makeText(MyProductsActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addProductCard(Product product) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(Color.parseColor("#1E293B"));
        card.setPadding(36, 36, 36, 36);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, 28);
        card.setLayoutParams(cardParams);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(product.getTitle());
        tvTitle.setTextColor(Color.WHITE);
        tvTitle.setTextSize(18f);
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView tvMeta = new TextView(this);
        tvMeta.setText(String.format(Locale.CANADA, "%s  •  $%.2f CAD  •  Stock: %d",
                product.getCategory(), product.getPrice(), product.getStock()));
        tvMeta.setTextColor(Color.parseColor("#C4B5FD"));
        tvMeta.setTextSize(14f);
        tvMeta.setPadding(0, 8, 0, 8);

        TextView tvDesc = new TextView(this);
        tvDesc.setText(product.getDescription());
        tvDesc.setTextColor(Color.parseColor("#CBD5E1"));
        tvDesc.setTextSize(14f);
        tvDesc.setPadding(0, 0, 0, 20);

        LinearLayout actionsRow = new LinearLayout(this);
        actionsRow.setOrientation(LinearLayout.HORIZONTAL);

        Button btnEdit = new Button(this);
        btnEdit.setText("Edit");
        btnEdit.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#7C3AED")));
        btnEdit.setTextColor(Color.WHITE);
        LinearLayout.LayoutParams editParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        );
        editParams.setMargins(0, 0, 12, 0);
        btnEdit.setLayoutParams(editParams);

        Button btnDelete = new Button(this);
        btnDelete.setText("Delete");
        btnDelete.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#334155")));
        btnDelete.setTextColor(Color.parseColor("#FCA5A5"));
        LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        );
        deleteParams.setMargins(12, 0, 0, 0);
        btnDelete.setLayoutParams(deleteParams);

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(MyProductsActivity.this, EditProductActivity.class);
            intent.putExtra("productId", product.getProductId());
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> {
            if (product.getProductId() != null) {
                productsRef.child(product.getProductId()).removeValue().addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(MyProductsActivity.this, "Listing deleted", Toast.LENGTH_SHORT).show();
                        loadSellerProducts();
                    } else {
                        Toast.makeText(MyProductsActivity.this, "Could not delete listing", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        actionsRow.addView(btnEdit);
        actionsRow.addView(btnDelete);

        card.addView(tvTitle);
        card.addView(tvMeta);
        card.addView(tvDesc);
        card.addView(actionsRow);

        llMyProductsContainer.addView(card);
    }
}