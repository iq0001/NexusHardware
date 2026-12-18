package com.example.nexushardware;

import java.util.ArrayList;
import java.util.List;

public class CartManager {

    public static class CartItem {
        public final Product product;
        public int quantity;

        public CartItem(Product product, int quantity) {
            this.product = product;
            this.quantity = quantity;
        }
    }

    private static final List<CartItem> items = new ArrayList<>();

    public static void addProduct(Product product) {
        if (product == null) return;
        for (CartItem item : items) {
            if (item.product.getProductId() != null
                    && item.product.getProductId().equals(product.getProductId())) {
                item.quantity++;
                return;
            }
        }
        items.add(new CartItem(product, 1));
    }

    public static void removeProduct(String productId) {
        if (productId == null) return;
        for (int i = items.size() - 1; i >= 0; i--) {
            if (productId.equals(items.get(i).product.getProductId())) {
                items.remove(i);
            }
        }
    }

    public static List<CartItem> getItems() {
        return items;
    }

    public static double getSubtotal() {
        double total = 0.0;
        for (CartItem item : items) {
            total += item.product.getPrice() * item.quantity;
        }
        return total;
    }

    public static void clear() {
        items.clear();
    }
}