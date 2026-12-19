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

public class PaymentActivity extends AppCompatActivity {

    private TextView btnBackFromPayment;
    private TextView tvPaymentTitle;
    private TextView tvPaymentSubtitle;
    private TextView tvPaymentShippingPreview;
    private TextView tvCardHolderLabel;
    private EditText etCardHolderName;
    private TextView tvCardNumberLabel;
    private EditText etCardNumber;
    private TextView tvCardExpiryLabel;
    private EditText etCardExpiry;
    private TextView tvCardCvvLabel;
    private EditText etCardCvv;
    private TextView tvPaymentTotal;
    private Button btnPayAndPlaceOrder;

    private FirebaseAuth mAuth;
    private DatabaseReference ordersRef;

    private String shippingName;
    private String shippingAddress;
    private double orderTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        btnBackFromPayment = findViewById(R.id.btnBackFromPayment);
        tvPaymentTitle = findViewById(R.id.tvPaymentTitle);
        tvPaymentSubtitle = findViewById(R.id.tvPaymentSubtitle);
        tvPaymentShippingPreview = findViewById(R.id.tvPaymentShippingPreview);
        tvCardHolderLabel = findViewById(R.id.tvCardHolderLabel);
        etCardHolderName = findViewById(R.id.etCardHolderName);
        tvCardNumberLabel = findViewById(R.id.tvCardNumberLabel);
        etCardNumber = findViewById(R.id.etCardNumber);
        tvCardExpiryLabel = findViewById(R.id.tvCardExpiryLabel);
        etCardExpiry = findViewById(R.id.etCardExpiry);
        tvCardCvvLabel = findViewById(R.id.tvCardCvvLabel);
        etCardCvv = findViewById(R.id.etCardCvv);
        tvPaymentTotal = findViewById(R.id.tvPaymentTotal);
        btnPayAndPlaceOrder = findViewById(R.id.btnPayAndPlaceOrder);

        shippingName = getIntent().getStringExtra(CheckoutActivity.EXTRA_SHIPPING_NAME);
        shippingAddress = getIntent().getStringExtra(CheckoutActivity.EXTRA_SHIPPING_ADDRESS);
        orderTotal = getIntent().getDoubleExtra(CheckoutActivity.EXTRA_ORDER_TOTAL, CartManager.getSubtotal() * 1.15);

        tvPaymentShippingPreview.setText("Shipping to: " + shippingName + " — " + shippingAddress);
        tvPaymentTotal.setText(String.format(Locale.CANADA, "Total due: $%.2f", orderTotal));

        mAuth = FirebaseAuth.getInstance();
        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://nexushardware-400b2-default-rtdb.firebaseio.com"
        );
        ordersRef = database.getReference("orders");

        btnBackFromPayment.setOnClickListener(v -> finish());
        btnPayAndPlaceOrder.setOnClickListener(v -> submitPaymentAndOrder());
    }

    private void submitPaymentAndOrder() {
        String cardHolder = etCardHolderName.getText().toString().trim();
        String rawCardNumber = etCardNumber.getText().toString().replaceAll("\\s+", "");
        String expiry = etCardExpiry.getText().toString().trim();
        String cvv = etCardCvv.getText().toString().trim();

        if (TextUtils.isEmpty(cardHolder)) {
            etCardHolderName.setError("Enter name on card");
            etCardHolderName.requestFocus();
            return;
        }
        if (rawCardNumber.length() < 13 || rawCardNumber.length() > 19) {
            etCardNumber.setError("Enter a valid card number");
            etCardNumber.requestFocus();
            return;
        }
        if (!expiry.matches("^(0[1-9]|1[0-2])/\\d{2}$")) {
            etCardExpiry.setError("Use MM/YY format");
            etCardExpiry.requestFocus();
            return;
        }
        if (cvv.length() < 3 || cvv.length() > 4) {
            etCardCvv.setError("Enter 3 or 4 digit CVV");
            etCardCvv.requestFocus();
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
        String buyerEmail = (user != null && user.getEmail() != null)
                ? user.getEmail()
                : "buyer@nexushardware.local";

        String last4 = rawCardNumber.substring(rawCardNumber.length() - 4);
        StringBuilder summary = new StringBuilder();
        for (int i = 0; i < CartManager.getItems().size(); i++) {
            CartManager.CartItem item = CartManager.getItems().get(i);
            if (i > 0) summary.append(", ");
            summary.append(item.quantity).append("x ").append(item.product.getTitle());
        }
        summary.append(" (Paid with card ending in ").append(last4).append(")");

        String fullShipping = (shippingName != null ? shippingName : "")
                + (shippingAddress != null ? " — " + shippingAddress : "");
        String dateStr = new SimpleDateFormat("yyyy-MM-dd", Locale.CANADA).format(new Date());

        Order order = new Order(
                orderId,
                buyerId,
                buyerEmail,
                fullShipping,
                summary.toString(),
                orderTotal,
                "Confirmed",
                dateStr
        );

        btnPayAndPlaceOrder.setEnabled(false);

        ordersRef.child(orderId).setValue(order).addOnCompleteListener(task -> {
            btnPayAndPlaceOrder.setEnabled(true);
            if (task.isSuccessful()) {
                CartManager.clear();
                Intent intent = new Intent(PaymentActivity.this, OrderConfirmedActivity.class);
                intent.putExtra(OrderConfirmedActivity.EXTRA_ORDER_ID, orderId);
                intent.putExtra(OrderConfirmedActivity.EXTRA_ORDER_TOTAL, orderTotal);
                intent.putExtra(OrderConfirmedActivity.EXTRA_LAST4, last4);
                intent.putExtra(OrderConfirmedActivity.EXTRA_SHIPPING, fullShipping);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            } else {
                String err = task.getException() != null ? task.getException().getMessage() : "Payment failed";
                Toast.makeText(this, err, Toast.LENGTH_LONG).show();
            }
        });
    }
}