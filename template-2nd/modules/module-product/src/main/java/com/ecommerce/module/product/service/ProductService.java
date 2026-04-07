package com.ecommerce.module.product.service;

import com.ecommerce.common.dto.request.product.CreateProductRequest;
import com.ecommerce.common.dto.request.product.SearchProductRequest;
import com.ecommerce.common.dto.request.product.UpdateProductRequest;
import com.ecommerce.common.dto.response.PageResponse;
import com.ecommerce.common.dto.response.product.ProductDetailResponse;
import com.ecommerce.common.dto.response.product.ProductResponse;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.infrastructure.database.entity.product.CategoryEntity;
import com.ecommerce.infrastructure.database.entity.product.ProductEntity;
import com.ecommerce.infrastructure.database.repository.product.CategoryRepository;
import com.ecommerce.infrastructure.database.repository.product.ProductRepository;
import com.ecommerce.module.product.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository  productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper      productMapper;

    // ─── Lấy danh sách sản phẩm ──────────────────────
    public PageResponse<ProductResponse> getAllProducts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<ProductEntity> products = productRepository.findByActiveTrue(pageable);
        return PageResponse.of(products.map(productMapper::toResponse));
    }

    // ─── Tìm kiếm sản phẩm ───────────────────────────
    public PageResponse<ProductResponse> searchProducts(SearchProductRequest request) {
        Sort sort = request.getSortDir().equalsIgnoreCase("asc")
                ? Sort.by(request.getSortBy()).ascending()
                : Sort.by(request.getSortBy()).descending();

        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), sort);

        Page<ProductEntity> products = productRepository.searchProducts(
                request.getKeyword(),
                request.getCategoryId(),
                request.getMinPrice(),
                request.getMaxPrice(),
                pageable
        );

        return PageResponse.of(products.map(productMapper::toResponse));
    }

    // ─── Lấy chi tiết sản phẩm ───────────────────────
    public ProductDetailResponse getProductById(String id) {
        ProductEntity product = findProductOrThrow(id);
        return productMapper.toDetailResponse(product);
    }

    // ─── Tạo sản phẩm mới ────────────────────────────
    @Transactional
    public ProductDetailResponse createProduct(CreateProductRequest request) {
        // Validate SKU không trùng
        if (request.getSku() != null &&
            productRepository.existsBySkuAndIdNot(request.getSku(), "")) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "SKU already exists");
        }

        CategoryEntity category = null;
        if (request.getCategoryId() != null) {
            category = findCategoryOrThrow(request.getCategoryId());
        }

        ProductEntity product = ProductEntity.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .sku(request.getSku())
                .category(category)
                .active(true)
                .build();

        ProductEntity saved = productRepository.save(product);
        log.info("Created product: id={}, name={}", saved.getId(), saved.getName());

        return productMapper.toDetailResponse(saved);
    }

    // ─── Cập nhật sản phẩm ───────────────────────────
    @Transactional
    public ProductDetailResponse updateProduct(String id, UpdateProductRequest request) {
        ProductEntity product = findProductOrThrow(id);

        // Validate SKU không trùng với sản phẩm khác
        if (request.getSku() != null &&
            productRepository.existsBySkuAndIdNot(request.getSku(), id)) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "SKU already exists");
        }

        // Cập nhật category nếu có
        if (request.getCategoryId() != null) {
            CategoryEntity category = findCategoryOrThrow(request.getCategoryId());
            product.setCategory(category);
        }

        // MapStruct chỉ update field không null
        productMapper.updateEntityFromRequest(request, product);

        ProductEntity updated = productRepository.save(product);
        log.info("Updated product: id={}", updated.getId());

        return productMapper.toDetailResponse(updated);
    }

    // ─── Xóa sản phẩm (soft delete) ──────────────────
    @Transactional
    public void deleteProduct(String id) {
        ProductEntity product = findProductOrThrow(id);
        product.setActive(false);
        productRepository.save(product);
        log.info("Soft deleted product: id={}", id);
    }

    // ─── Cập nhật tồn kho ────────────────────────────
    @Transactional
    public void updateStock(String id, int quantity) {
        ProductEntity product = findProductOrThrow(id);
        int newStock = product.getStock() + quantity;

        if (newStock < 0) {
            throw new BusinessException(ErrorCode.PRODUCT_OUT_OF_STOCK);
        }

        product.setStock(newStock);
        productRepository.save(product);
    }

    // ─── Private helpers ─────────────────────────────

    private ProductEntity findProductOrThrow(String id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
    }

    private CategoryEntity findCategoryOrThrow(String id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));
    }
}
