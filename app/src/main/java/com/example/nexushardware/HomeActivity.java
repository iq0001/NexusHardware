package com.example.nexushardware;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private TextView btnBackFromHome;
    private TextView tvHomeTitle;
    private TextView tvHomeSubtitle;
    private Button btnHomeSignOut;
    private EditText etSearchProducts;
    private Button btnCatAll;
    private Button btnCatGpu;
    private Button btnCatCpu;
    private Button btnCatGear;
    private Button btnOpenCart;
    private TextView tvFeaturedProductsHeader;
    private LinearLayout llStoreProductsContainer;

    private FirebaseAuth mAuth;
    private DatabaseReference productsRef;
    private final List<Product> allProducts = new ArrayList<>();
    private String selectedCategory = "ALL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        btnBackFromHome = findViewById(R.id.btnBackFromHome);
        tvHomeTitle = findViewById(R.id.tvHomeTitle);
        tvHomeSubtitle = findViewById(R.id.tvHomeSubtitle);
        btnHomeSignOut = findViewById(R.id.btnHomeSignOut);
        etSearchProducts = findViewById(R.id.etSearchProducts);
        btnCatAll = findViewById(R.id.btnCatAll);
        btnCatGpu = findViewById(R.id.btnCatGpu);
        btnCatCpu = findViewById(R.id.btnCatCpu);
        btnCatGear = findViewById(R.id.btnCatGear);
        btnOpenCart = findViewById(R.id.btnOpenCart);
        tvFeaturedProductsHeader = findViewById(R.id.tvFeaturedProductsHeader);
        llStoreProductsContainer = findViewById(R.id.llStoreProductsContainer);

        mAuth = FirebaseAuth.getInstance();
        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://nexushardware-400b2-default-rtdb.firebaseio.com"
        );
        productsRef = database.getReference("products");

        btnBackFromHome.setOnClickListener(v -> finish());

        btnHomeSignOut.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(HomeActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        btnOpenCart.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, CardActivity.class)));

        btnCatAll.setOnClickListener(v -> setCategoryFilter("ALL"));
        btnCatGpu.setOnClickListener(v -> setCategoryFilter("GPU"));
        btnCatCpu.setOnClickListener(v -> setCategoryFilter("CPU"));
        btnCatGear.setOnClickListener(v -> setCategoryFilter("GEAR"));

        etSearchProducts.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                renderFilteredProducts();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        loadProductsFromFirebase();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartButtonLabel();
        loadProductsFromFirebase();
    }

    private void updateCartButtonLabel() {
        int count = 0;
        for (CartManager.CartItem item : CartManager.getItems()) {
            count += item.quantity;
        }
        btnOpenCart.setText("View Cart (" + count + ")");
    }

    private void setCategoryFilter(String category) {
        selectedCategory = category;

        int activeColor = Color.parseColor("#8B5CF6");
        int idleColor = Color.parseColor("#11172A");
        int activeText = Color.WHITE;
        int idleText = Color.parseColor("#CBD5E1");

        btnCatAll.setBackgroundTintList(ColorStateList.valueOf("ALL".equals(category) ? activeColor : idleColor));
        btnCatGpu.setBackgroundTintList(ColorStateList.valueOf("GPU".equals(category) ? activeColor : idleColor));
        btnCatCpu.setBackgroundTintList(ColorStateList.valueOf("CPU".equals(category) ? activeColor : idleColor));
        btnCatGear.setBackgroundTintList(ColorStateList.valueOf("GEAR".equals(category) ? activeColor : idleColor));

        btnCatAll.setTextColor("ALL".equals(category) ? activeText : idleText);
        btnCatGpu.setTextColor("GPU".equals(category) ? activeText : idleText);
        btnCatCpu.setTextColor("CPU".equals(category) ? activeText : idleText);
        btnCatGear.setTextColor("GEAR".equals(category) ? activeText : idleText);

        renderFilteredProducts();
    }

    private void loadProductsFromFirebase() {
        productsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allProducts.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Product product = child.getValue(Product.class);
                    if (product != null) {
                        if (product.getProductId() == null || product.getProductId().isEmpty()) {
                            product.setProductId(child.getKey());
                        }
                        allProducts.add(product);
                    }
                }
                renderFilteredProducts();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(
                        HomeActivity.this,
                        "Failed to load products: " + error.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void renderFilteredProducts() {
        llStoreProductsContainer.removeAllViews();
        String query = etSearchProducts.getText().toString().trim().toLowerCase(Locale.ROOT);
        int shown = 0;

        for (Product product : allProducts) {
            String title = product.getTitle() != null ? product.getTitle() : "";
            String category = product.getCategory() != null ? product.getCategory() : "";

            boolean matchesCategory = "ALL".equals(selectedCategory)
                    || category.toUpperCase(Locale.ROOT).contains(selectedCategory);
            boolean matchesQuery = query.isEmpty()
                    || title.toLowerCase(Locale.ROOT).contains(query)
                    || category.toLowerCase(Locale.ROOT).contains(query);

            if (matchesCategory && matchesQuery) {
                addStoreProductCard(product);
                shown++;
            }
        }

        if (shown == 0) {
            TextView emptyView = new TextView(this);
            emptyView.setText("No hardware listings match your filter.");
            emptyView.setTextColor(Color.parseColor("#94A3B8"));
            emptyView.setTextSize(14f);
            emptyView.setPadding(12, 24, 12, 24);
            llStoreProductsContainer.addView(emptyView);
        }
    }

    private void addStoreProductCard(Product product) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(Color.parseColor("#11172A"));
        card.setClickable(true);
        card.setFocusable(true);
        card.setPadding(36, 32, 36, 32);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 20);
        card.setLayoutParams(params);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(product.getTitle());
        tvTitle.setTextColor(Color.WHITE);
        tvTitle.setTextSize(17f);
        tvTitle.setTypeface(null, Typeface.BOLD);

        TextView tvMeta = new TextView(this);
        String cat = product.getCategory() != null ? product.getCategory() : "Hardware";
        tvMeta.setText(String.format(Locale.CANADA, "%s  •  Stock: %d", cat, product.getStock()));
        tvMeta.setTextColor(Color.parseColor("#94A3B8"));
        tvMeta.setTextSize(13f);
        tvMeta.setPadding(0, 6, 0, 8);

        TextView tvPrice = new TextView(this);
        tvPrice.setText(String.format(Locale.CANADA, "$%.2f  •  Tap to add to cart", product.getPrice()));
        tvPrice.setTextColor(Color.parseColor("#A78BFA"));
        tvPrice.setTextSize(15f);
        tvPrice.setTypeface(null, Typeface.BOLD);

        card.setOnClickListener(v -> {
            CartManager.addProduct(product);
            updateCartButtonLabel();
            Toast.makeText(
                    HomeActivity.this,
                    "Added to cart: " + product.getTitle(),
                    Toast.LENGTH_SHORT
            ).show();
        });

        card.addView(tvTitle);
        card.addView(tvMeta);
        card.addView(tvPrice);
        llStoreProductsContainer.addView(card);
    }
}