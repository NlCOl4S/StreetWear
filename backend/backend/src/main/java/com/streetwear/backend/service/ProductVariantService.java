package com.streetwear.backend.service;

import com.streetwear.backend.entity.Product;
import com.streetwear.backend.entity.ProductVariant;
import com.streetwear.backend.exception.ProductNotFoundException;
import com.streetwear.backend.exception.ProductVariantAlreadyExistsException;
import com.streetwear.backend.exception.ProductVariantNotFoundException;
import com.streetwear.backend.repository.ProductRepository;
import com.streetwear.backend.repository.ProductVariantRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@AllArgsConstructor

public class ProductVariantService {

    private final ProductVariantRepository productVariantRepository;
    private final ProductRepository productRepository;

    @Transactional
    public ProductVariant addVariant(ProductVariant productVariant, Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        if (productVariantRepository.existsByProduct_IdAndSizeAndColor(product.getId(), productVariant.getSize(), productVariant.getColor())) {
            throw new ProductVariantAlreadyExistsException(product.getId(), productVariant.getSize(), productVariant.getColor());
        }

        product.addVariant(productVariant);
        return productVariantRepository.save(productVariant);
    }

    public ProductVariant getVariantById(Long id) {

        return productVariantRepository.findById(id)
                .orElseThrow(() -> new ProductVariantNotFoundException(id));
    }

    public List<ProductVariant> getVariantsByProductId(Long id) {
        return productVariantRepository.findByProduct_Id(id);
    }

    @Transactional
    public ProductVariant increaseStock(Long id, int stock) {
        ProductVariant variant = productVariantRepository.findByIdWithLock(id)
                .orElseThrow(() -> new ProductVariantNotFoundException(id));

        if (stock <= 0) {
            throw new IllegalArgumentException("Number cannot be negative or zero");
        }

        int increasedStock = variant.getStock() + stock;
        variant.setStock(increasedStock);

        return variant;
    }

    @Transactional
    public ProductVariant updateStock(Long id, int newStock) {
        ProductVariant variant = productVariantRepository.findByIdWithLock(id)
                .orElseThrow(() -> new ProductVariantNotFoundException(id));

        if (newStock < 0) {
            throw new IllegalArgumentException("Number cannot be negative");
        }
        variant.setStock(newStock);

        return variant;
    }

}



