package com.streetwear.backend.mapper;

import com.streetwear.backend.dto.productvariant.ProductVariantRequestDTO;
import com.streetwear.backend.dto.productvariant.ProductVariantResponseDTO;
import com.streetwear.backend.entity.ProductVariant;

public class ProductVariantMapper {

    public static ProductVariantResponseDTO toResponseDTO (ProductVariant productVariant){
        return new ProductVariantResponseDTO(
                productVariant.getId(),
                productVariant.getProduct().getId(),
                productVariant.getSize(),
                productVariant.getColor(),
                productVariant.getStock()
        );
    }

    public static ProductVariant toEntity(ProductVariantRequestDTO dto){
        ProductVariant productVariant = new ProductVariant();
        productVariant.setSize(dto.size());
        productVariant.setColor(dto.color());
        productVariant.setStock(dto.stock());

        return productVariant;
    }

}
