package com.example.nexushardware;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddProductActivity extends AppCompatActivity {

    private TextView btnBackFromAddProduct;
    private TextView tvAddProductHeader;
    private TextView tvAddProductSubheader;
    private LinearLayout llImagePlaceholderBox;
    private TextView tvUploadImagePrompt;
    private TextView tvProductTitleLabel;
    private EditText etProductTitle;
    private TextView tvProductCategoryLabel;
    private EditText etProductCategory;
    private TextView tvProductDescLabel;
    private EditText etProductDescription;
    private TextView tvProductPriceLabel;
    private EditText etProductPrice;
    private TextView tvProductStockLabel;
    private EditText etProductStock;
    private Button btnSaveProduct;

    private FirebaseAuth mAuth;
    private DatabaseReference productsRef;
    private DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        btnBackFromAddProduct = findViewById(R.id.btnBackFromAddProduct);
        tvAddProductHeader = findViewById(R.id.tvAddProductHeader);
        tvAddProductSubheader = findViewById(R.id.tvAddProductSubheader);
        llImagePlaceholderBox = findViewById(R.id.llImagePlaceholderBox);
        tvUploadImagePrompt = findViewById(R.id.tvUploadImagePrompt);
        tvProductTitleLabel = findViewById(R.id.tvProductTitleLabel);
        etProductTitle = findViewById(R.id.etProductTitle);
        tvProductCategoryLabel = findViewById(R.id.tvProductCategoryLabel);
        etProductCategory = findViewById(R.id.etProductCategory);
        tvProductDescLabel = findViewById(R.id.tvProductDescLabel);
        etProductDescription = findViewById(R.id.etProductDescription);
        tvProductPriceLabel = findViewById(R.id.tvProductPriceLabel);
        etProductPrice = findViewById(R.id.etProductPrice);
        tvProductStockLabel = findViewById(R.id.tvProductStockLabel);
        etProductStock = findViewById(R.id.etProductStock);
        btnSaveProduct = findViewById(R.id.btnSaveProduct);

        mAuth = FirebaseAuth.getInstance();
        FirebaseDatabase database = FirebaseDatabase.getInstance("https://nexushardware-400b2-default-rtdb.firebaseio.com");
        productsRef = database.getReference("products");
        usersRef = database.getReference("users");

        btnBackFromAddProduct.setOnClickListener(v -> finish());
        btnSaveProduct.setOnClickListener(v -> saveProduct());
    }

    private void saveProduct() {
        String title = etProductTitle.getText().toString().trim();
        String category = etProductCategory.getText().toString().trim();
        String description = etProductDescription.getText().toString().trim();
        String priceStr = etProductPrice.getText().toString().trim();
        String stockStr = etProductStock.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            etProductTitle.setError("Enter product name");
            etProductTitle.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(category)) {
            etProductCategory.setError("Enter category");
            etProductCategory.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(description)) {
            etProductDescription.setError("Enter description");
            etProductDescription.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(priceStr)) {
            etProductPrice.setError("Enter price");
            etProductPrice.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(stockStr)) {
            etProductStock.setError("Enter stock");
            etProductStock.requestFocus();
            return;
        }

        double price;
        int stock;
        try {
            price = Double.parseDouble(priceStr);
            stock = Integer.parseInt(stockStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers for price and stock", Toast.LENGTH_SHORT).show();
            return;
        }

        if (price <= 0 || stock < 0) {
            Toast.makeText(this, "Price must be > 0 and stock >= 0", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please sign in again", Toast.LENGTH_SHORT).show();
            return;
        }

        String sellerId = currentUser.getUid();
        String productId = productsRef.push().getKey();
        if (productId == null) {
            Toast.makeText(this, "Could not generate product ID", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSaveProduct.setEnabled(false);

        usersRef.child(sellerId).child("fullName").get().addOnCompleteListener(task -> {
            String sellerName = "Seller";
            if (task.isSuccessful() && task.getResult().getValue() != null) {
                sellerName = String.valueOf(task.getResult().getValue());
            }

            Product product = new Product(
                    productId,
                    sellerId,
                    sellerName,
                    title,
                    category,
                    description,
                    price,
                    stock
            );

            productsRef.child(productId).setValue(product).addOnCompleteListener(saveTask -> {
                btnSaveProduct.setEnabled(true);
                if (saveTask.isSuccessful()) {
                    Toast.makeText(this, "Product published!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    String err = saveTask.getException() != null ? saveTask.getException().getMessage() : "Save failed";
                    Toast.makeText(this, err, Toast.LENGTH_LONG).show();
                }
            });
        });
    }
}