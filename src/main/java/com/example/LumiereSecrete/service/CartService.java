package com.example.LumiereSecrete.service;

import com.example.LumiereSecrete.model.CartItem;
import com.example.LumiereSecrete.model.ProductVariant;
import com.example.LumiereSecrete.model.User;

import java.math.BigDecimal;
import java.util.List;

public interface CartService {
    List<CartItem> getCartItems(User user);
    void addToCart(User user, ProductVariant variant, int quantity);
    void updateQuantity(User user, Long cartItemId, int quantity);
    void removeItem(User user, Long cartItemId);
    void clearCart(User user);
    BigDecimal getTotalPrice(User user);
}
