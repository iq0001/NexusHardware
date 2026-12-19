package com.example.nexushardware;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class CheckoutActivity extends AppCompatActivity {

    public static final String EXTRA_SHIPPING_NAME = "extra_shipping_name";
    public static final String EXTRA_SHIPPING_ADDRESS = "extra_shipping_address";
    public static final String EXTRA_ORDER_TOTAL = "extra_order_total";

    private TextView btnBackFromCheckout;
    private TextView tvCheckoutTitle;
    private TextView tvCheckoutSubtitle;
    private TextView tvShippingSectionHeader;
    private TextView tvShippingNameLabel;
    private EditText etShippingName;
    private TextView tvShippingAddressLabel;
    private EditText etShippingAddress;
    private TextView tvCheckoutTotalSummary;
    private Button btnContinueToPayment;

    private double orderTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        btnBackFromCheckout = findViewById(R.id.btnBackFromCheckout);
        tvCheckoutTitle = findViewById(R.id.tvCheckoutTitle);
        tvCheckoutSubtitle = findViewById(R.id.tvCheckoutSubtitle);
        tvShippingSectionHeader = findViewById(R.id.tvShippingSectionHeader);
        tvShippingNameLabel = findViewById(R.id.tvShippingNameLabel);
        etShippingName = findViewById(R.id.etShippingName);
        tvShippingAddressLabel = findViewById(R.id.tvShippingAddressLabel);
        etShippingAddress = findViewById(R.id.etShippingAddress);
        tvCheckoutTotalSummary = findViewById(R.id.tvCheckoutTotalSummary);
        btnContinueToPayment = findViewById(R.id.btnContinueToPayment);

        orderTotal = CartManager.getSubtotal() * 1.15;
        tvCheckoutTotalSummary.setText(
                String.format(Locale.CANADA, "Order Total (incl. tax): $%.2f", orderTotal)
        );

        btnBackFromCheckout.setOnClickListener(v -> finish());

        btnContinueToPayment.setOnClickListener(v -> {
            String recipient = etShippingName.getText().toString().trim();
            String address = etShippingAddress.getText().toString().trim();

            if (TextUtils.isEmpty(recipient)) {
                etShippingName.setError("Enter recipient full name");
                etShippingName.requestFocus();
                return;
            }
            if (TextUtils.isEmpty(address)) {
                etShippingAddress.setError("Enter shipping address");
                etShippingAddress.requestFocus();
                return;
            }
            if (CartManager.getItems().isEmpty()) {
                Toast.makeText(this, "Cart is empty.", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(CheckoutActivity.this, PaymentActivity.class);
            intent.putExtra(EXTRA_SHIPPING_NAME, recipient);
            intent.putExtra(EXTRA_SHIPPING_ADDRESS, address);
            intent.putExtra(EXTRA_ORDER_TOTAL, orderTotal);
            startActivity(intent);
        });
    }
}