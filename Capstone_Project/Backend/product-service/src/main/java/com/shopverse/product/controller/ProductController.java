package com.shopverse.product.controller;

import com.shopverse.product.dto.PageResponse;
import com.shopverse.product.dto.ProductRequest;
import com.shopverse.product.dto.ProductResponse;
import com.shopverse.product.service.ProductService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(
            ProductService productService) {

        this.productService = productService;
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, String>> getStatus() {

        return ResponseEntity.ok(
                Map.of(
                        "service", "product-service",
                        "status", "UP",
                        "message", "Product Service is running"));
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody ProductRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(productService.createProduct(request));
    }

    @GetMapping
    public ResponseEntity<PageResponse<ProductResponse>> getProducts(

            @RequestParam(required = false) String keyword,

            @RequestParam(required = false) Long categoryId,

            @RequestParam(required = false) String brand,

            @RequestParam(required = false) BigDecimal minPrice,

            @RequestParam(required = false) BigDecimal maxPrice,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(defaultValue = "id") String sortBy,

            @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                productService.getProducts(
                        keyword,
                        categoryId,
                        brand,
                        minPrice,
                        maxPrice,
                        page,
                        size,
                        sortBy,
                        direction));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                productService.getProductById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {

        return ResponseEntity.ok(
                productService.updateProduct(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id) {

        productService.deleteProduct(id);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ProductResponse> updateProductStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {

        return ResponseEntity.ok(
                productService.updateProductStatus(id, active));
    }

    @GetMapping("/admin")
    public ResponseEntity<PageResponse<ProductResponse>> getAdminProducts(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(defaultValue = "id") String sortBy,

            @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                productService.getAdminProducts(
                        page,
                        size,
                        sortBy,
                        direction));
    }

    @GetMapping("/admin/{id}")
    public ResponseEntity<ProductResponse> getAdminProductById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                productService.getAdminProductById(id));
    }
}