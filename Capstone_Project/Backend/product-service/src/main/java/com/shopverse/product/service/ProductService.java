package com.shopverse.product.service;

import com.shopverse.product.dto.PageResponse;
import com.shopverse.product.dto.ProductRequest;
import com.shopverse.product.dto.ProductResponse;

import com.shopverse.product.entity.Category;
import com.shopverse.product.entity.Product;

import com.shopverse.product.repository.CategoryRepository;
import com.shopverse.product.repository.ProductRepository;
import com.shopverse.product.repository.ReviewRepository;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ReviewRepository reviewRepository;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "name", "price", "brand",
            "createdAt", "updatedAt");

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            ReviewRepository reviewRepository) {

        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.reviewRepository = reviewRepository;
    }

    public ProductResponse createProduct(ProductRequest request) {

        String sku = request.sku()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (productRepository.existsBySku(sku)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product SKU already exists");
        }

        Category category = findCategory(request.categoryId());

        Product product = new Product();

        applyRequest(product, request, category);

        product.setActive(true);

        return toResponse(
                productRepository.saveAndFlush(product));
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {

        Product product = productRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found"));

        return toResponse(product);
    }

    @Transactional(readOnly = true)
    public ProductResponse getAdminProductById(Long id) {

        return toResponse(findProduct(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getProducts(
            String keyword,
            Long categoryId,
            String brand,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            int page,
            int size,
            String sortBy,
            String direction) {

        return searchProducts(
                keyword,
                categoryId,
                brand,
                minPrice,
                maxPrice,
                page,
                size,
                sortBy,
                direction,
                true);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getAdminProducts(
            int page,
            int size,
            String sortBy,
            String direction) {

        return searchProducts(
                null,
                null,
                null,
                null,
                null,
                page,
                size,
                sortBy,
                direction,
                false);
    }

    private PageResponse<ProductResponse> searchProducts(
            String keyword,
            Long categoryId,
            String brand,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            int page,
            int size,
            String sortBy,
            String direction,
            boolean activeOnly) {

        validateSearch(
                minPrice, maxPrice, page, size,
                sortBy, direction);

        Sort.Direction sortDirection = Sort.Direction.fromString(direction);

        Sort sort = Sort.by(sortDirection, sortBy);

        if (!"id".equals(sortBy)) {
            sort = sort.and(Sort.by("id").ascending());
        }

        Pageable pageable = PageRequest.of(
                page, size, sort);

        Specification<Product> specification = (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (activeOnly) {

                predicates.add(
                        cb.isTrue(root.get("active")));
            }

            if (keyword != null
                    && !keyword.isBlank()) {

                String search = "%"
                        + escapeLike(keyword.trim()
                                .toLowerCase(Locale.ROOT))
                        + "%";

                predicates.add(cb.or(

                        cb.like(
                                cb.lower(root.get("name")),
                                search, '\\'),

                        cb.like(
                                cb.lower(root.get("description")),
                                search, '\\'),

                        cb.like(
                                cb.lower(root.get("brand")),
                                search, '\\'),

                        cb.like(
                                cb.lower(root.get("sku")),
                                search, '\\')));
            }

            if (categoryId != null) {

                predicates.add(cb.equal(
                        root.get("category").get("id"),
                        categoryId));
            }

            if (brand != null && !brand.isBlank()) {

                predicates.add(cb.equal(
                        cb.lower(root.get("brand")),
                        brand.trim()
                                .toLowerCase(Locale.ROOT)));
            }

            if (minPrice != null) {

                predicates.add(
                        cb.greaterThanOrEqualTo(
                                root.<BigDecimal>get("price"),
                                minPrice));
            }

            if (maxPrice != null) {

                predicates.add(
                        cb.lessThanOrEqualTo(
                                root.<BigDecimal>get("price"),
                                maxPrice));
            }

            return cb.and(
                    predicates.toArray(new Predicate[0]));
        };

        Page<ProductResponse> result = productRepository
                .findAll(specification, pageable)
                .map(this::toResponse);

        return PageResponse.from(result);
    }

    public ProductResponse updateProduct(
            Long id, ProductRequest request) {

        Product product = findProduct(id);

        String sku = request.sku()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (productRepository.existsBySkuAndIdNot(sku, id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product SKU already exists");
        }

        Category category = findCategory(request.categoryId());

        applyRequest(product, request, category);

        return toResponse(
                productRepository.saveAndFlush(product));
    }

    public void deleteProduct(Long id) {

        Product product = findProduct(id);

        product.setActive(false);

        productRepository.save(product);
    }

    public ProductResponse updateProductStatus(
            Long id, boolean active) {

        Product product = findProduct(id);

        product.setActive(active);

        return toResponse(
                productRepository.saveAndFlush(product));
    }

    private void applyRequest(
            Product product,
            ProductRequest request,
            Category category) {

        product.setSku(request.sku()
                .trim()
                .toUpperCase(Locale.ROOT));

        product.setName(request.name().trim());

        product.setDescription(request.description());

        product.setBrand(request.brand().trim());

        product.setPrice(request.price());

        product.setImageUrl(request.imageUrl());

        product.setCategory(category);
    }

    private Product findProduct(Long id) {

        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found"));
    }

    private Category findCategory(Long id) {

        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"));
    }

    private void validateSearch(
            BigDecimal minPrice,
            BigDecimal maxPrice,
            int page,
            int size,
            String sortBy,
            String direction) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters");
        }

        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting field");
        }

        if (!"asc".equalsIgnoreCase(direction)
                && !"desc".equalsIgnoreCase(direction)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sort direction must be asc or desc");
        }

        if ((minPrice != null && minPrice.signum() < 0)
                || (maxPrice != null && maxPrice.signum() < 0)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Price cannot be negative");
        }

        if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum price cannot exceed maximum price");
        }
    }

    private String escapeLike(String value) {

        return value.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

    private ProductResponse toResponse(Product product) {

        Double average = reviewRepository
                .findAverageRating(product.getId());

        long reviewCount = reviewRepository
                .countByProduct_Id(product.getId());

        double averageRating = average == null
                ? 0.0
                : Math.round(average * 100.0) / 100.0;

        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getBrand(),
                product.getPrice(),
                product.getImageUrl(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.isActive(),
                averageRating,
                reviewCount,
                product.getCreatedAt(),
                product.getUpdatedAt());
    }
}