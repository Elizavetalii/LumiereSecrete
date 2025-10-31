package com.example.LumiereSecrete.service.impl;

import com.example.LumiereSecrete.model.CartItem;
import com.example.LumiereSecrete.model.ProductVariant;
import com.example.LumiereSecrete.model.User;
import com.example.LumiereSecrete.repository.CartItemRepository;
import com.example.LumiereSecrete.service.CartService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional // Важно, что сервис транзакционный
public class CartServiceImpl implements CartService {

    private final CartItemRepository cartRepo;

    public CartServiceImpl(CartItemRepository cartRepo) {
        this.cartRepo = cartRepo;
    }

    @Override
    public List<CartItem> getCartItems(User user) {
        if (user == null) {
            return List.of();
        }
        return cartRepo.findByUserWithFullDetails(user);
    }

    @Override
    public void addToCart(User user, ProductVariant variant, int quantity) {
        // ... (Ваш код здесь корректен и использует findByUserAndProductVariant)
        CartItem item = cartRepo.findByUserAndProductVariant(user, variant)
                .orElseGet(() -> {
                    CartItem newItem = new CartItem();
                    newItem.setUser(user);
                    newItem.setProductVariant(variant);
                    newItem.setQuantity(0);
                    newItem.setPrice(variant.getPrice());
                    return newItem;
                });

        item.setQuantity(item.getQuantity() + quantity);
        cartRepo.save(item);
    }


    // Методы updateQuantity, removeItem, clearCart остаются без изменений,
    // так как они работают с одним элементом по ID.

    @Override
    public void updateQuantity(User user, Long cartItemId, int quantity) {
        CartItem item = cartRepo.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Товар не найден в корзине"));

        if (!item.getUser().getId().equals(user.getId())) { // Сравнение по ID более надежно
            throw new SecurityException("Вы не можете изменять чужую корзину");
        }

        item.setQuantity(quantity);
        cartRepo.save(item);
    }

    @Override
    public void removeItem(User user, Long cartItemId) {
        CartItem item = cartRepo.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Элемент корзины не найден"));

        if (!item.getUser().getId().equals(user.getId())) { // Сравнение по ID
            throw new SecurityException("Вы не можете удалять чужие элементы корзины");
        }

        cartRepo.delete(item);
    }

    @Override
    public void clearCart(User user) {
        List<CartItem> items = cartRepo.findByUser(user);
        cartRepo.deleteAll(items);
    }

    @Override
    public BigDecimal getTotalPrice(User user) {
        // Используем getCartItems, который теперь оптимизирован
        return getCartItems(user).stream()
                .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}