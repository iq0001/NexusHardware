package com.example.nexushardware;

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

import androidx.appcompat.app.AppCompatActivity;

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
    private TextView tvBuyerHomeTitle;
    private TextView tvBuyerWelcomeSubtitle;
    private EditText etSearchProducts;
    private LinearLayout llCategoryRow;
    private Button btnCatAll;
    private Button btnCatGpu;
    private Button btnCatCpu;
    private Button btnCatLaptops;
    private TextView tvFeaturedProductsHeader;
    private TextView tvStoreStatus;
    private LinearLayout llStoreProductsContainer;

    private DatabaseReference productsRef;
    private final List<Product> allProducts = new ArrayList<>();
    private String activeCategory = "ALL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        btnBackFromHome = findViewById(R.id.btnBackFromHome);
        tvBuyerHomeTitle = findViewById(R.id.tvBuyerHomeTitle);
        tvBuyerWelcomeSubtitle = findViewById(R.id.tvBuyerWelcomeSubtitle);
        etSearchProducts = findViewById(R.id.etSearchProducts);
        llCategoryRow = findViewById(R.id.llCategoryRow);
        btnCatAll = findViewById(R.id.btnCatAll);
        btnCatGpu = findViewById(R.id.btnCatGpu);
        btnCatCpu = findViewById(R.id.btnCatCpu);
        btnCatLaptops = findViewById(R.id.btnCatLaptops);
        tvFeaturedProductsHeader = findViewById(R.id.tvFeaturedProductsHeader);
        tvStoreStatus = findViewById(R.id.tvStoreStatus);
        llStoreProductsContainer = findViewById(R.id.llStoreProductsContainer);

        FirebaseDatabase database = FirebaseDatabase.getInstance("https://nexushardware-400b2-default-rtdb.firebaseio.com");
        productsRef = database.getReference("products");

        btnBackFromHome.setOnClickListener(v -> finish());

        btnCatAll.setOnClickListener(v -> selectCategory("ALL"));
        btnCatGpu.setOnClickListener(v -> selectCategory("GPU"));
        btnCatCpu.setOnClickListener(v -> selectCategory("CPU"));
        btnCatLaptops.setOnClickListener(v -> selectCategory("LAPTOPS"));

        etSearchProducts.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                renderFilteredProducts();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStorefrontProducts();
    }

    private void selectCategory(String category) {
        activeCategory = category;
        highlightCategoryButtons();
        renderFilteredProducts();
    }

    private void highlightCategoryButtons() {
        int activeBg = Color.parseColor("#8B5CF6");
        int inactiveBg = Color.parseColor("#11172A");

        btnCatAll.setBackgroundTintList(ColorStateList.valueOf("ALL".equals(activeCategory) ? activeBg : inactiveBg));
        btnCatGpu.setBackgroundTintList(ColorStateList.valueOf("GPU".equals(activeCategory) ? activeBg : inactiveBg));
        btnCatCpu.setBackgroundTintList(ColorStateList.valueOf("CPU".equals(activeCategory) ? activeBg : inactiveBg));
        btnCatLaptops.setBackgroundTintList(ColorStateList.valueOf("LAPTOPS".equals(activeCategory) ? activeBg : inactiveBg));
    }

    private void loadStorefrontProducts() {
        tvStoreStatus.setText("Loading listings...");
        productsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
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
            public void onCancelled(DatabaseError error) {
                tvStoreStatus.setText("Could not load storefront items.");
                Toast.makeText(HomeActivity.this, error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void renderFilteredProducts() {
        llStoreProductsContainer.removeAllViews();
        String query = etSearchProducts.getText().toString().trim().toLowerCase(Locale.ROOT);
        int shown = 0;

        for (Product product : allProducts) {
            String cat = product.getCategory() != null ? product.getCategory().trim().toUpperCase(Locale.ROOT) : "";
            boolean matchesCategory = "ALL".equals(activeCategory)
                    || cat.equals(activeCategory)
                    || cat.contains(activeCategory);

            String title = product.getTitle() != null ? product.getTitle().toLowerCase(Locale.ROOT) : "";
            String desc = product.getDescription() != null ? product.getDescription().toLowerCase(Locale.ROOT) : "";
            boolean matchesSearch = query.isEmpty() || title.contains(query) || desc.contains(query) || cat.toLowerCase(Locale.ROOT).contains(query);

            if (matchesCategory && matchesSearch) {
                addStoreProductCard(product);
                shown++;
            }
        }

        if (shown == 0) {
            tvStoreStatus.setText("No matching hardware products found.");
        } else {
            tvStoreStatus.setText(shown + " product(s) available");
        }
    }

    private void addStoreProductCard(Product product) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(Color.parseColor("#11172A"));
        card.setClickable(true);
        card.setFocusable(true);
        card.setPadding(36, 36, 36, 36);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 24);
        card.setLayoutParams(params);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(product.getTitle());
        tvTitle.setTextColor(Color.WHITE);
        tvTitle.setTextSize(17f);
        tvTitle.setTypeface(null, Typeface.BOLD);

        TextView tvCategory = new TextView(this);
        tvCategory.setText(product.getCategory());
        tvCategory.setTextColor(Color.parseColor("#94A3B8"));
        tvCategory.setTextSize(13f);
        tvCategory.setPadding(0, 4, 0, 8);

        TextView tvPrice = new TextView(this);
        tvPrice.setText(String.format(Locale.CANADA, "$%.2f  •  Stock: %d", product.getPrice(), product.getStock()));
        tvPrice.setTextColor(Color.parseColor("#A78BFA"));
        tvPrice.setTextSize(15f);
        tvPrice.setTypeface(null, Typeface.BOLD);

        card.addView(tvTitle);
        card.addView(tvCategory);
        card.addView(tvPrice);

        card.setOnClickListener(v -> Toast.makeText(
                HomeActivity.this,
                product.getTitle() + " — $" + String.format(Locale.CANADA, "%.2f", product.getPrice()),
                Toast.LENGTH_SHORT
        ).show());

        llStoreProductsContainer.addView(card);
    }
}