package com.example.LumiereSecrete.service;

import com.example.LumiereSecrete.model.ProductVariant;

import java.util.List;

public interface ProductVariantCatalogService {
    List<ProductVariant> getAll();
    ProductVariant getById(Long id);
    List<ProductVariant> search(String name);
}
