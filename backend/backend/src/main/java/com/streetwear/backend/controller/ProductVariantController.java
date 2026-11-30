package com.streetwear.backend.controller;

import com.streetwear.backend.dto.productvariant.ProductVariantIncreaseStockDTO;
import com.streetwear.backend.dto.productvariant.ProductVariantRequestDTO;
import com.streetwear.backend.dto.productvariant.ProductVariantResponseDTO;
import com.streetwear.backend.dto.productvariant.ProductVariantUpdateStockDTO;
import com.streetwear.backend.entity.ProductVariant;
import com.streetwear.backend.mapper.ProductVariantMapper;
import com.streetwear.backend.service.ProductVariantService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/productvariants")
@AllArgsConstructor
public class ProductVariantController {

    private final ProductVariantService productVariantService;

    @PostMapping
    public ResponseEntity<ProductVariantResponseDTO> addProductVariant(@Valid @RequestBody ProductVariantRequestDTO productVariantRequestDTO, @RequestParam Long productId) {
        ProductVariant productVariant = ProductVariantMapper.toEntity(productVariantRequestDTO);
        ProductVariant savedProductVariant = productVariantService.addVariant(productVariant, productId);
        ProductVariantResponseDTO productVariantResponseDTO = ProductVariantMapper.toResponseDTO(savedProductVariant);

        return new ResponseEntity<>(productVariantResponseDTO, HttpStatus.CREATED);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<ProductVariantResponseDTO>> getVariantsByProductId(@PathVariable Long productId) {
        List<ProductVariantResponseDTO> productVariants = productVariantService.getVariantsByProductId(productId)
                .stream()
                .map(ProductVariantMapper::toResponseDTO)
                .toList();

        return ResponseEntity.ok(productVariants);

    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductVariantResponseDTO> getVariantById(@PathVariable Long id) {
        ProductVariant productVariant = productVariantService.getVariantById(id);

        return ResponseEntity.ok(ProductVariantMapper.toResponseDTO(productVariant));
    }

    @PatchMapping("/{id}/stock/increase")
    public ResponseEntity<ProductVariantResponseDTO> increaseStock(@PathVariable Long id, @Valid @RequestBody ProductVariantIncreaseStockDTO productVariantIncreaseStockDTO) {
        ProductVariant productVariantIncreased = productVariantService.increaseStock(id, productVariantIncreaseStockDTO.quantityToAdd());

        return ResponseEntity.ok(ProductVariantMapper.toResponseDTO(productVariantIncreased));
    }

    @PutMapping("/{id}/stock")
    public ResponseEntity<ProductVariantResponseDTO> updateStock(@PathVariable Long id, @Valid @RequestBody ProductVariantUpdateStockDTO productVariantUpdateStockDTO) {
        ProductVariant productVariantUpdated = productVariantService.updateStock(id, productVariantUpdateStockDTO.newStock());

        return ResponseEntity.ok(ProductVariantMapper.toResponseDTO(productVariantUpdated));
    }

}
