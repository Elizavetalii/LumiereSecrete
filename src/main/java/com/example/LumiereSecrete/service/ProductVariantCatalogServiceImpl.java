package com.example.LumiereSecrete.service.impl;

import com.example.LumiereSecrete.model.ProductVariant;
import com.example.LumiereSecrete.repository.ProductVariantJpaRepository;
import com.example.LumiereSecrete.service.ProductVariantCatalogService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductVariantCatalogServiceImpl implements ProductVariantCatalogService {

    private final ProductVariantJpaRepository repo;

    public ProductVariantCatalogServiceImpl(ProductVariantJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<ProductVariant> getAll() {
        return repo.findAll();
    }

    @Override
    public ProductVariant getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("ProductVariant not found: " + id));
    }

    @Override
    public List<ProductVariant> search(String name) {
        return repo.findByProduct_NameContainingIgnoreCase(name);
    }
}
