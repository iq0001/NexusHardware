package com.example.nexushardware;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class EditProductActivity extends AppCompatActivity {

    private Button btnBackFromEditProduct;
    private TextView tvEditProductHeader;
    private TextView tvEditTitleLabel;
    private EditText etEditProductTitle;
    private TextView tvEditCategoryLabel;
    private EditText etEditProductCategory;
    private TextView tvEditPriceLabel;
    private EditText etEditProductPrice;
    private TextView tvEditStockLabel;
    private EditText etEditProductStock;
    private TextView tvEditDescLabel;
    private EditText etEditProductDescription;
    private Button btnUpdateProduct;

    private DatabaseReference productRef;
    private String productId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_product);

        btnBackFromEditProduct = findViewById(R.id.btnBackFromEditProduct);
        tvEditProductHeader = findViewById(R.id.tvEditProductHeader);
        tvEditTitleLabel = findViewById(R.id.tvEditTitleLabel);
        etEditProductTitle = findViewById(R.id.etEditProductTitle);
        tvEditCategoryLabel = findViewById(R.id.tvEditCategoryLabel);
        etEditProductCategory = findViewById(R.id.etEditProductCategory);
        tvEditPriceLabel = findViewById(R.id.tvEditPriceLabel);
        etEditProductPrice = findViewById(R.id.etEditProductPrice);
        tvEditStockLabel = findViewById(R.id.tvEditStockLabel);
        etEditProductStock = findViewById(R.id.etEditProductStock);
        tvEditDescLabel = findViewById(R.id.tvEditDescLabel);
        etEditProductDescription = findViewById(R.id.etEditProductDescription);
        btnUpdateProduct = findViewById(R.id.btnUpdateProduct);

        productId = getIntent().getStringExtra("productId");
        if (productId == null) {
            Toast.makeText(this, "Missing product ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        productRef = FirebaseDatabase.getInstance().getReference("products").child(productId);

        btnBackFromEditProduct.setOnClickListener(v -> finish());
        btnUpdateProduct.setOnClickListener(v -> updateProduct());

        loadExistingProduct();
    }

    private void loadExistingProduct() {
        productRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().exists()) {
                Product product = task.getResult().getValue(Product.class);
                if (product != null) {
                    etEditProductTitle.setText(product.getTitle());
                    etEditProductCategory.setText(product.getCategory());
                    etEditProductPrice.setText(String.valueOf(product.getPrice()));
                    etEditProductStock.setText(String.valueOf(product.getStock()));
                    etEditProductDescription.setText(product.getDescription());
                }
            } else {
                Toast.makeText(this, "Could not load product details", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void updateProduct() {
        String title = etEditProductTitle.getText().toString().trim();
        String category = etEditProductCategory.getText().toString().trim();
        String priceStr = etEditProductPrice.getText().toString().trim();
        String stockStr = etEditProductStock.getText().toString().trim();
        String description = etEditProductDescription.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            etEditProductTitle.setError("Enter product title");
            return;
        }
        if (TextUtils.isEmpty(category)) {
            etEditProductCategory.setError("Enter category");
            return;
        }
        if (TextUtils.isEmpty(priceStr)) {
            etEditProductPrice.setError("Enter price");
            return;
        }
        if (TextUtils.isEmpty(stockStr)) {
            etEditProductStock.setError("Enter stock quantity");
            return;
        }
        if (TextUtils.isEmpty(description)) {
            etEditProductDescription.setError("Enter description");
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

        btnUpdateProduct.setEnabled(false);

        Map<String, Object> updates = new HashMap<>();
        updates.put("title", title);
        updates.put("category", category);
        updates.put("price", price);
        updates.put("stock", stock);
        updates.put("description", description);

        productRef.updateChildren(updates).addOnCompleteListener(task -> {
            btnUpdateProduct.setEnabled(true);
            if (task.isSuccessful()) {
                Toast.makeText(this, "Listing updated!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update listing", Toast.LENGTH_SHORT).show();
            }
        });
    }
}