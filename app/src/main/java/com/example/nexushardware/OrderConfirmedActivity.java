package com.example.nexushardware;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class OrderConfirmedActivity extends AppCompatActivity {

    public static final String EXTRA_ORDER_ID = "extra_order_id";
    public static final String EXTRA_ORDER_TOTAL = "extra_order_total";
    public static final String EXTRA_LAST4 = "extra_last4";
    public static final String EXTRA_SHIPPING = "extra_shipping";

    private TextView tvGreenCheckBadge;
    private TextView tvOrderConfirmedTitle;
    private TextView tvPaymentSuccessSubtitle;
    private TextView tvConfirmedOrderId;
    private TextView tvConfirmedCard;
    private TextView tvConfirmedShipping;
    private TextView tvConfirmedTotal;
    private Button btnViewMyOrders;
    private Button btnBackToStore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_confirmed);

        tvGreenCheckBadge = findViewById(R.id.tvGreenCheckBadge);
        tvOrderConfirmedTitle = findViewById(R.id.tvOrderConfirmedTitle);
        tvPaymentSuccessSubtitle = findViewById(R.id.tvPaymentSuccessSubtitle);
        tvConfirmedOrderId = findViewById(R.id.tvConfirmedOrderId);
        tvConfirmedCard = findViewById(R.id.tvConfirmedCard);
        tvConfirmedShipping = findViewById(R.id.tvConfirmedShipping);
        tvConfirmedTotal = findViewById(R.id.tvConfirmedTotal);
        btnViewMyOrders = findViewById(R.id.btnViewMyOrders);
        btnBackToStore = findViewById(R.id.btnBackToStore);

        String orderId = getIntent().getStringExtra(EXTRA_ORDER_ID);
        double total = getIntent().getDoubleExtra(EXTRA_ORDER_TOTAL, 0.0);
        String last4 = getIntent().getStringExtra(EXTRA_LAST4);
        String shipping = getIntent().getStringExtra(EXTRA_SHIPPING);

        tvConfirmedOrderId.setText("Order ID: " + (orderId != null ? orderId : "—"));
        tvConfirmedCard.setText("Card: •••• " + (last4 != null ? last4 : "0000"));
        tvConfirmedShipping.setText("Shipping to: " + (shipping != null ? shipping : "—"));
        tvConfirmedTotal.setText(String.format(Locale.CANADA, "Paid: $%.2f", total));

        btnViewMyOrders.setOnClickListener(v -> {
            startActivity(new Intent(OrderConfirmedActivity.this, MyOrdersActivity.class));
            finish();
        });

        btnBackToStore.setOnClickListener(v -> {
            Intent intent = new Intent(OrderConfirmedActivity.this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }
}