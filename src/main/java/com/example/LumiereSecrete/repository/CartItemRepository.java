package com.example.LumiereSecrete.repository;

        import com.example.LumiereSecrete.model.CartItem;
        import com.example.LumiereSecrete.model.ProductVariant;
        import com.example.LumiereSecrete.model.User;
        import org.springframework.data.jpa.repository.JpaRepository;
        import org.springframework.data.jpa.repository.Query;
        import org.springframework.data.repository.query.Param;
        import org.springframework.stereotype.Repository;

        import java.util.List;
        import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    @Query("SELECT ci FROM CartItem ci " +
            "LEFT JOIN FETCH ci.productVariant pv " +
            "LEFT JOIN FETCH pv.product " +
            "WHERE ci.user = :user")
    List<CartItem> findByUserWithFullDetails(@Param("user") User user);

    // Простой метод для поиска по пользователю
    List<CartItem> findByUser(User user);

    // ДОБАВЬТЕ ЭТОТ МЕТОД
    @Query("SELECT ci FROM CartItem ci WHERE ci.user = :user AND ci.productVariant = :productVariant")
    Optional<CartItem> findByUserAndProductVariant(@Param("user") User user,
                                                   @Param("productVariant") ProductVariant productVariant);

    // ДЛЯ ДИАГНОСТИКИ - поиск по ID пользователя
    @Query("SELECT ci FROM CartItem ci WHERE ci.user.id = :userId")
    List<CartItem> findByUserId(@Param("userId") Long userId);
}