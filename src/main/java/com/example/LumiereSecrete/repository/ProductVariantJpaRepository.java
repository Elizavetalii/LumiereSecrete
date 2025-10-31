package com.example.LumiereSecrete.repository;

import com.example.LumiereSecrete.model.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductVariantJpaRepository extends JpaRepository<ProductVariant, Long> {

    // Поиск по названию товара (через связь Product)
    List<ProductVariant> findByProduct_NameContainingIgnoreCase(String name);
}
