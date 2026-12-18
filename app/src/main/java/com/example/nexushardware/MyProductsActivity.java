package com.example.nexushardware;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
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

    private TextView btnBackFromMyProducts;
    private TextView tvMyProductsHeader;
    private TextView tvMyProductsStatus;
    private LinearLayout llMyProductsContainer;
    private Button btnGoToAddProduct;

    private FirebaseAuth mAuth;
    private DatabaseReference productsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_products);

        btnBackFromMyProducts = findViewById(R.id.btnBackFromMyProducts);
        tvMyProductsHeader = findViewById(R.id.tvMyProductsHeader);
        tvMyProductsStatus = findViewById(R.id.tvMyProductsStatus);
        llMyProductsContainer = findViewById(R.id.llMyProductsContainer);
        btnGoToAddProduct = findViewById(R.id.btnGoToAddProduct);

        mAuth = FirebaseAuth.getInstance();
        FirebaseDatabase database = FirebaseDatabase.getInstance("https://nexushardware-400b2-default-rtdb.firebaseio.com");
        productsRef = database.getReference("products");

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
        tvMyProductsStatus.setText("Loading your product inventory...");

        Query sellerQuery = productsRef.orderByChild("sellerId").equalTo(currentUser.getUid());
        sellerQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                llMyProductsContainer.removeAllViews();
                int count = 0;

                for (DataSnapshot child : snapshot.getChildren()) {
                    Product product = child.getValue(Product.class);
                    if (product != null) {
                        if (product.getProductId() == null || product.getProductId().isEmpty()) {
                            product.setProductId(child.getKey());
                        }
                        addProductCard(product);
                        count++;
                    }
                }

                if (count == 0) {
                    tvMyProductsStatus.setText("No products yet. Tap '+ New product' to add one.");
                } else {
                    tvMyProductsStatus.setText("Manage your product inventory (" + count + ")");
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                tvMyProductsStatus.setText("Failed to load products.");
                Toast.makeText(MyProductsActivity.this, error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void addProductCard(Product product) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(Color.parseColor("#11172A"));
        card.setPadding(36, 36, 36, 36);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, 24);
        card.setLayoutParams(cardParams);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(product.getTitle());
        tvTitle.setTextColor(Color.WHITE);
        tvTitle.setTextSize(17f);
        tvTitle.setTypeface(null, Typeface.BOLD);

        TextView tvCategory = new TextView(this);
        tvCategory.setText(product.getCategory());
        tvCategory.setTextColor(Color.parseColor("#94A3B8"));
        tvCategory.setTextSize(13f);
        tvCategory.setPadding(0, 4, 0, 6);

        TextView tvPriceAndStock = new TextView(this);
        tvPriceAndStock.setText(String.format(Locale.CANADA, "$%.2f  •  Stock: %d",
                product.getPrice(), product.getStock()));
        tvPriceAndStock.setTextColor(Color.parseColor("#A78BFA"));
        tvPriceAndStock.setTextSize(15f);
        tvPriceAndStock.setTypeface(null, Typeface.BOLD);
        tvPriceAndStock.setPadding(0, 0, 0, 14);

        LinearLayout actionsRow = new LinearLayout(this);
        actionsRow.setOrientation(LinearLayout.HORIZONTAL);

        Button btnEdit = new Button(this);
        btnEdit.setText("Edit");
        btnEdit.setAllCaps(false);
        btnEdit.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1E293B")));
        btnEdit.setTextColor(Color.parseColor("#A78BFA"));
        LinearLayout.LayoutParams editParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        );
        editParams.setMargins(0, 0, 12, 0);
        btnEdit.setLayoutParams(editParams);

        Button btnDelete = new Button(this);
        btnDelete.setText("Delete");
        btnDelete.setAllCaps(false);
        btnDelete.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1E293B")));
        btnDelete.setTextColor(Color.parseColor("#94A3B8"));
        LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        );
        deleteParams.setMargins(12, 0, 0, 0);
        btnDelete.setLayoutParams(deleteParams);

        btnEdit.setOnClickListener(v -> {
            String id = product.getProductId();
            if (id == null || id.isEmpty()) {
                Toast.makeText(MyProductsActivity.this, "Missing product ID", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(MyProductsActivity.this, EditProductActivity.class);
            intent.putExtra("productId", id);
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> {
            String id = product.getProductId();
            if (id == null || id.isEmpty()) {
                Toast.makeText(MyProductsActivity.this, "Missing product ID", Toast.LENGTH_SHORT).show();
                return;
            }
            productsRef.child(id).removeValue().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(MyProductsActivity.this, "Product deleted", Toast.LENGTH_SHORT).show();
                    loadSellerProducts();
                } else {
                    String err = task.getException() != null ? task.getException().getMessage() : "Delete failed";
                    Toast.makeText(MyProductsActivity.this, err, Toast.LENGTH_LONG).show();
                }
            });
        });

        actionsRow.addView(btnEdit);
        actionsRow.addView(btnDelete);

        card.addView(tvTitle);
        card.addView(tvCategory);
        card.addView(tvPriceAndStock);
        card.addView(actionsRow);

        llMyProductsContainer.addView(card);
    }
}