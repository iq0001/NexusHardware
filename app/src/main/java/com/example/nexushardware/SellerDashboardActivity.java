package com.example.nexushardware;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.Button;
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

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SellerDashboardActivity extends AppCompatActivity {

    private TextView btnBackFromSellerDashboard;
    private TextView tvSellerDashboardTitle;
    private TextView tvSellerDashboardSubtitle;
    private Button btnSellerSignOut;
    private TextView tvSellerListingsCount;
    private TextView tvSellerUnitsSold;
    private TextView tvSellerSalesTotal;
    private Button btnAddProduct;
    private Button btnMyProducts;
    private TextView tvSoldItemsHeader;
    private LinearLayout llSoldBreakdownContainer;
    private TextView tvRecentOrdersHeader;
    private LinearLayout llRecentOrdersContainer;

    private FirebaseAuth mAuth;
    private DatabaseReference productsRef;
    private DatabaseReference ordersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_dashboard);

        btnBackFromSellerDashboard = findViewById(R.id.btnBackFromSellerDashboard);
        tvSellerDashboardTitle = findViewById(R.id.tvSellerDashboardTitle);
        tvSellerDashboardSubtitle = findViewById(R.id.tvSellerDashboardSubtitle);
        btnSellerSignOut = findViewById(R.id.btnSellerSignOut);
        tvSellerListingsCount = findViewById(R.id.tvSellerListingsCount);
        tvSellerUnitsSold = findViewById(R.id.tvSellerUnitsSold);
        tvSellerSalesTotal = findViewById(R.id.tvSellerSalesTotal);
        btnAddProduct = findViewById(R.id.btnAddProduct);
        btnMyProducts = findViewById(R.id.btnMyProducts);
        tvSoldItemsHeader = findViewById(R.id.tvSoldItemsHeader);
        llSoldBreakdownContainer = findViewById(R.id.llSoldBreakdownContainer);
        tvRecentOrdersHeader = findViewById(R.id.tvRecentOrdersHeader);
        llRecentOrdersContainer = findViewById(R.id.llRecentOrdersContainer);

        mAuth = FirebaseAuth.getInstance();
        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://nexushardware-400b2-default-rtdb.firebaseio.com"
        );
        productsRef = database.getReference("products");
        ordersRef = database.getReference("orders");

        btnBackFromSellerDashboard.setOnClickListener(v -> finish());

        btnSellerSignOut.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(SellerDashboardActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        btnAddProduct.setOnClickListener(v ->
                startActivity(new Intent(SellerDashboardActivity.this, AddProductActivity.class)));

        btnMyProducts.setOnClickListener(v ->
                startActivity(new Intent(SellerDashboardActivity.this, MyProductsActivity.class)));

        loadDashboardMetrics();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardMetrics();
    }

    private void loadDashboardMetrics() {
        productsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                tvSellerListingsCount.setText(String.valueOf(snapshot.getChildrenCount()));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(
                        SellerDashboardActivity.this,
                        "Failed to load listings: " + error.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        ordersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                llSoldBreakdownContainer.removeAllViews();
                llRecentOrdersContainer.removeAllViews();

                int totalUnitsSold = 0;
                double totalSales = 0.0;
                Map<String, Integer> unitsByItem = new LinkedHashMap<>();
                Pattern itemPattern = Pattern.compile("(\\d+)x\\s+([^,(]+)");

                for (DataSnapshot child : snapshot.getChildren()) {
                    Order order = child.getValue(Order.class);
                    if (order == null) continue;

                    totalSales += order.getTotal();

                    String itemsSummary = order.getItemsSummary() != null ? order.getItemsSummary() : "";
                    String cleanSummary = itemsSummary.replaceAll("\\s*\\(Paid with card ending in \\d+\\)", "");
                    Matcher matcher = itemPattern.matcher(cleanSummary);

                    int orderUnits = 0;
                    while (matcher.find()) {
                        int qty = Integer.parseInt(matcher.group(1));
                        String title = matcher.group(2).trim();
                        orderUnits += qty;
                        int existing = unitsByItem.containsKey(title) ? unitsByItem.get(title) : 0;
                        unitsByItem.put(title, existing + qty);
                    }
                    totalUnitsSold += orderUnits;

                    addOrderCard(order);
                }

                tvSellerUnitsSold.setText(String.valueOf(totalUnitsSold));
                tvSellerSalesTotal.setText(String.format(Locale.CANADA, "$%.2f", totalSales));

                if (unitsByItem.isEmpty()) {
                    addEmptyText(llSoldBreakdownContainer, "No units sold yet.");
                } else {
                    for (Map.Entry<String, Integer> entry : unitsByItem.entrySet()) {
                        addBreakdownRow(entry.getKey(), entry.getValue());
                    }
                }

                if (llRecentOrdersContainer.getChildCount() == 0) {
                    addEmptyText(llRecentOrdersContainer, "No buyer orders yet.");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(
                        SellerDashboardActivity.this,
                        "Failed to load orders: " + error.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void addBreakdownRow(String title, int units) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setBackgroundColor(Color.parseColor("#11172A"));
        row.setPadding(32, 24, 32, 24);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 12);
        row.setLayoutParams(params);

        TextView tvTitle = new TextView(this);
        tvTitle.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        tvTitle.setText(title);
        tvTitle.setTextColor(Color.WHITE);
        tvTitle.setTextSize(14f);

        TextView tvUnits = new TextView(this);
        tvUnits.setText(units + " sold");
        tvUnits.setTextColor(Color.parseColor("#A78BFA"));
        tvUnits.setTextSize(14f);
        tvUnits.setTypeface(null, Typeface.BOLD);

        row.addView(tvTitle);
        row.addView(tvUnits);
        llSoldBreakdownContainer.addView(row);
    }

    private void addOrderCard(Order order) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(Color.parseColor("#11172A"));
        card.setPadding(32, 26, 32, 26);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 14);
        card.setLayoutParams(params);

        TextView tvBuyer = new TextView(this);
        String buyer = order.getBuyerEmail() != null ? order.getBuyerEmail() : "Buyer";
        String date = order.getDate() != null ? order.getDate() : "";
        tvBuyer.setText(date.isEmpty() ? buyer : buyer + "  •  " + date);
        tvBuyer.setTextColor(Color.parseColor("#94A3B8"));
        tvBuyer.setTextSize(12f);

        TextView tvItems = new TextView(this);
        tvItems.setText(order.getItemsSummary() != null ? order.getItemsSummary() : "Order");
        tvItems.setTextColor(Color.WHITE);
        tvItems.setTextSize(14f);
        tvItems.setTypeface(null, Typeface.BOLD);
        tvItems.setPadding(0, 6, 0, 6);

        TextView tvTotal = new TextView(this);
        tvTotal.setText(String.format(
                Locale.CANADA,
                "$%.2f  •  %s",
                order.getTotal(),
                order.getStatus() != null ? order.getStatus() : "Confirmed"
        ));
        tvTotal.setTextColor(Color.parseColor("#A78BFA"));
        tvTotal.setTextSize(13f);

        card.addView(tvBuyer);
        card.addView(tvItems);
        card.addView(tvTotal);
        llRecentOrdersContainer.addView(card);
    }

    private void addEmptyText(LinearLayout parent, String message) {
        TextView tv = new TextView(this);
        tv.setText(message);
        tv.setTextColor(Color.parseColor("#94A3B8"));
        tv.setTextSize(13f);
        tv.setPadding(8, 8, 8, 12);
        parent.addView(tv);
    }
}