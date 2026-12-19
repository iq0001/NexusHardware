package com.example.nexushardware;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class MyOrdersActivity extends AppCompatActivity {

    private TextView btnBackFromMyOrders;
    private TextView tvMyOrdersTitle;
    private TextView tvMyOrdersSubtitle;
    private LinearLayout llMyOrdersContainer;

    private FirebaseAuth mAuth;
    private DatabaseReference ordersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_orders);

        btnBackFromMyOrders = findViewById(R.id.btnBackFromMyOrders);
        tvMyOrdersTitle = findViewById(R.id.tvMyOrdersTitle);
        tvMyOrdersSubtitle = findViewById(R.id.tvMyOrdersSubtitle);
        llMyOrdersContainer = findViewById(R.id.llMyOrdersContainer);

        mAuth = FirebaseAuth.getInstance();
        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://nexushardware-400b2-default-rtdb.firebaseio.com"
        );
        ordersRef = database.getReference("orders");

        btnBackFromMyOrders.setOnClickListener(v -> finish());
        loadBuyerOrders();
    }

    private void loadBuyerOrders() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        final String currentUid = currentUser != null ? currentUser.getUid() : "guest";

        ordersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                llMyOrdersContainer.removeAllViews();
                List<Order> buyerOrders = new ArrayList<>();

                for (DataSnapshot child : snapshot.getChildren()) {
                    Order order = child.getValue(Order.class);
                    if (order == null) continue;
                    if (currentUid.equals(order.getBuyerId()) || "guest".equals(currentUid)) {
                        buyerOrders.add(order);
                    }
                }

                Collections.reverse(buyerOrders);

                if (buyerOrders.isEmpty()) {
                    TextView empty = new TextView(MyOrdersActivity.this);
                    empty.setText("No orders found yet.");
                    empty.setTextColor(Color.parseColor("#94A3B8"));
                    empty.setTextSize(14f);
                    empty.setPadding(8, 16, 8, 16);
                    llMyOrdersContainer.addView(empty);
                    return;
                }

                for (Order order : buyerOrders) {
                    addOrderCard(order);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(
                        MyOrdersActivity.this,
                        "Failed to load orders: " + error.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void addOrderCard(Order order) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(Color.parseColor("#11172A"));
        card.setClickable(true);
        card.setFocusable(true);
        card.setPadding(36, 30, 36, 30);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 16);
        card.setLayoutParams(params);

        TextView tvHeader = new TextView(this);
        String date = order.getDate() != null ? order.getDate() : "";
        String status = order.getStatus() != null ? order.getStatus() : "Confirmed";
        tvHeader.setText(status + (date.isEmpty() ? "" : "  •  " + date));
        tvHeader.setTextColor(Color.parseColor("#4ADE80"));
        tvHeader.setTextSize(12f);
        tvHeader.setTypeface(null, Typeface.BOLD);

        TextView tvItems = new TextView(this);
        tvItems.setText(order.getItemsSummary() != null ? order.getItemsSummary() : "Hardware Order");
        tvItems.setTextColor(Color.WHITE);
        tvItems.setTextSize(15f);
        tvItems.setTypeface(null, Typeface.BOLD);
        tvItems.setPadding(0, 6, 0, 6);

        TextView tvTotal = new TextView(this);
        tvTotal.setText(String.format(Locale.CANADA, "Total: $%.2f  •  Tap for details", order.getTotal()));
        tvTotal.setTextColor(Color.parseColor("#A78BFA"));
        tvTotal.setTextSize(13f);

        card.setOnClickListener(v -> showOrderDetailsDialog(order));

        card.addView(tvHeader);
        card.addView(tvItems);
        card.addView(tvTotal);
        llMyOrdersContainer.addView(card);
    }

    private void showOrderDetailsDialog(Order order) {
        String details = "Order ID: " + (order.getOrderId() != null ? order.getOrderId() : "—")
                + "\nDate: " + (order.getDate() != null ? order.getDate() : "—")
                + "\nStatus: " + (order.getStatus() != null ? order.getStatus() : "Confirmed")
                + "\nBuyer: " + (order.getBuyerEmail() != null ? order.getBuyerEmail() : "—")
                + "\nShipping: " + (order.getShippingAddress() != null ? order.getShippingAddress() : "—")
                + "\nItems & Payment: " + (order.getItemsSummary() != null ? order.getItemsSummary() : "—")
                + "\nTotal: " + String.format(Locale.CANADA, "$%.2f", order.getTotal());

        new AlertDialog.Builder(this)
                .setTitle("Order Details")
                .setMessage(details)
                .setPositiveButton("Close", null)
                .show();
    }
}