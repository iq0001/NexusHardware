package com.example.nexushardware;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CheckoutActivity extends AppCompatActivity {

    private TextView btnBackFromCheckout;
    private TextView tvCheckoutTitle;
    private TextView tvCheckoutSubtitle;
    private TextView tvShippingNameLabel;
    private EditText etShippingName;
    private TextView tvShippingAddressLabel;
    private EditText etShippingAddress;
    private TextView tvCheckoutTotalSummary;
    private Button btnPlaceOrder;

    private FirebaseAuth mAuth;
    private DatabaseReference ordersRef;
    private double orderTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        btnBackFromCheckout = findViewById(R.id.btnBackFromCheckout);
        tvCheckoutTitle = findViewById(R.id.tvCheckoutTitle);
        tvCheckoutSubtitle = findViewById(R.id.tvCheckoutSubtitle);
        tvShippingNameLabel = findViewById(R.id.tvShippingNameLabel);
        etShippingName = findViewById(R.id.etShippingName);
        tvShippingAddressLabel = findViewById(R.id.tvShippingAddressLabel);
        etShippingAddress = findViewById(R.id.etShippingAddress);
        tvCheckoutTotalSummary = findViewById(R.id.tvCheckoutTotalSummary);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);

        mAuth = FirebaseAuth.getInstance();
        FirebaseDatabase database = FirebaseDatabase.getInstance("https://nexushardware-400b2-default-rtdb.firebaseio.com");
        ordersRef = database.getReference("orders");

        double subtotal = CartManager.getSubtotal();
        orderTotal = subtotal * 1.15;
        tvCheckoutTotalSummary.setText(String.format(Locale.CANADA, "Order Total (incl. tax): $%.2f", orderTotal));

        btnBackFromCheckout.setOnClickListener(v -> finish());
        btnPlaceOrder.setOnClickListener(v -> submitOrder());
    }

    private void submitOrder() {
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

        String orderId = ordersRef.push().getKey();
        if (orderId == null) {
            Toast.makeText(this, "Could not generate order ID.", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = mAuth.getCurrentUser();
        String buyerId = user != null ? user.getUid() : "guest";
        String buyerEmail = (user != null && user.getEmail() != null) ? user.getEmail() : "buyer@nexushardware.local";

        StringBuilder summary = new StringBuilder();
        for (int i = 0; i < CartManager.getItems().size(); i++) {
            CartManager.CartItem item = CartManager.getItems().get(i);
            if (i > 0) summary.append(", ");
            summary.append(item.quantity).append("x ").append(item.product.getTitle());
        }

        String dateStr = new SimpleDateFormat("yyyy-MM-dd", Locale.CANADA).format(new Date());
        Order order = new Order(
                orderId,
                buyerId,
                buyerEmail,
                recipient + " — " + address,
                summary.toString(),
                orderTotal,
                "Confirmed",
                dateStr
        );

        btnPlaceOrder.setEnabled(false);

        ordersRef.child(orderId).setValue(order).addOnCompleteListener(task -> {
            btnPlaceOrder.setEnabled(true);
            if (task.isSuccessful()) {
                CartManager.clear();
                Toast.makeText(this, "Order confirmed!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(CheckoutActivity.this, HomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            } else {
                String err = task.getException() != null ? task.getException().getMessage() : "Order failed";
                Toast.makeText(this, err, Toast.LENGTH_LONG).show();
            }
        });
    }
}