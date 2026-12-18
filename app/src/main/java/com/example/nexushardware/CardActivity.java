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

import java.util.Locale;

public class CardActivity extends AppCompatActivity {

    private TextView btnBackFromCart;
    private TextView tvCartTitle;
    private TextView tvCartCountSubtitle;
    private LinearLayout llCartItemsContainer;
    private LinearLayout llCartSummaryCard;
    private TextView tvCartSubtotal;
    private TextView tvCartTax;
    private TextView tvCartTotal;
    private Button btnProceedToCheckout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_card);

        btnBackFromCart = findViewById(R.id.btnBackFromCart);
        tvCartTitle = findViewById(R.id.tvCartTitle);
        tvCartCountSubtitle = findViewById(R.id.tvCartCountSubtitle);
        llCartItemsContainer = findViewById(R.id.llCartItemsContainer);
        llCartSummaryCard = findViewById(R.id.llCartSummaryCard);
        tvCartSubtotal = findViewById(R.id.tvCartSubtotal);
        tvCartTax = findViewById(R.id.tvCartTax);
        tvCartTotal = findViewById(R.id.tvCartTotal);
        btnProceedToCheckout = findViewById(R.id.btnProceedToCheckout);

        btnBackFromCart.setOnClickListener(v -> finish());

        btnProceedToCheckout.setOnClickListener(v -> {
            if (CartManager.getItems().isEmpty()) {
                Toast.makeText(this, "Your cart is empty.", Toast.LENGTH_SHORT).show();
                return;
            }
            startActivity(new Intent(CardActivity.this, CheckoutActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshCart();
    }

    private void refreshCart() {
        llCartItemsContainer.removeAllViews();
        int totalQty = 0;

        for (CartManager.CartItem item : CartManager.getItems()) {
            totalQty += item.quantity;
            addCartRow(item);
        }

        tvCartCountSubtitle.setText(totalQty + " item(s) in your cart");

        double subtotal = CartManager.getSubtotal();
        double tax = subtotal * 0.15;
        double total = subtotal + tax;

        tvCartSubtotal.setText(String.format(Locale.CANADA, "Subtotal: $%.2f", subtotal));
        tvCartTax.setText(String.format(Locale.CANADA, "Estimated Tax (15%%): $%.2f", tax));
        tvCartTotal.setText(String.format(Locale.CANADA, "Total: $%.2f", total));
    }

    private void addCartRow(CartManager.CartItem item) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(Color.parseColor("#11172A"));
        card.setPadding(36, 32, 36, 32);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 20);
        card.setLayoutParams(params);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(item.product.getTitle());
        tvTitle.setTextColor(Color.WHITE);
        tvTitle.setTextSize(16f);
        tvTitle.setTypeface(null, Typeface.BOLD);

        TextView tvLine = new TextView(this);
        tvLine.setText(String.format(Locale.CANADA, "$%.2f  x %d", item.product.getPrice(), item.quantity));
        tvLine.setTextColor(Color.parseColor("#A78BFA"));
        tvLine.setTextSize(14f);
        tvLine.setPadding(0, 6, 0, 12);

        Button btnRemove = new Button(this);
        btnRemove.setText("Remove");
        btnRemove.setAllCaps(false);
        btnRemove.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1E293B")));
        btnRemove.setTextColor(Color.parseColor("#94A3B8"));
        btnRemove.setOnClickListener(v -> {
            CartManager.removeProduct(item.product.getProductId());
            refreshCart();
        });

        card.addView(tvTitle);
        card.addView(tvLine);
        card.addView(btnRemove);
        llCartItemsContainer.addView(card);
    }
}