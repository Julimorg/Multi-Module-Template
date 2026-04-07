package com.ecommerce.module.product.controller;

import com.ecommerce.common.dto.request.product.CreateProductRequest;
import com.ecommerce.common.dto.request.product.SearchProductRequest;
import com.ecommerce.common.dto.request.product.UpdateProductRequest;
import com.ecommerce.common.dto.response.ApiResponse;
import com.ecommerce.common.dto.response.PageResponse;
import com.ecommerce.common.dto.response.product.ProductDetailResponse;
import com.ecommerce.common.dto.response.product.ProductResponse;
import com.ecommerce.module.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // ─── PUBLIC endpoints (không cần đăng nhập) ──────

    /**
     * GET /api/v1/products?page=0&size=20
     * Lấy danh sách sản phẩm
     */
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> getAllProducts(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {

        return ResponseEntity.ok(
                ApiResponse.success(productService.getAllProducts(page, size))
        );
    }

    /**
     * GET /api/v1/products/search?keyword=áo&categoryId=...&minPrice=...
     * Tìm kiếm sản phẩm
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> searchProducts(
            @ModelAttribute SearchProductRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success(productService.searchProducts(request))
        );
    }

    /**
     * GET /api/v1/products/{id}
     * Lấy chi tiết sản phẩm
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDetailResponse>> getProductById(
            @PathVariable String id) {

        return ResponseEntity.ok(
                ApiResponse.success(productService.getProductById(id))
        );
    }

    // ─── ADMIN endpoints (cần role ADMIN) ────────────

    /**
     * POST /api/v1/products
     * Tạo sản phẩm mới
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductDetailResponse>> createProduct(
            @Valid @RequestBody CreateProductRequest request) {

        return ResponseEntity.status(201).body(
                ApiResponse.created(productService.createProduct(request))
        );
    }

    /**
     * PUT /api/v1/products/{id}
     * Cập nhật sản phẩm
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductDetailResponse>> updateProduct(
            @PathVariable String id,
            @Valid @RequestBody UpdateProductRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success(productService.updateProduct(id, request))
        );
    }

    /**
     * DELETE /api/v1/products/{id}
     * Xóa sản phẩm (soft delete)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable String id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success("Product deleted successfully", null));
    }

    /**
     * PATCH /api/v1/products/{id}/stock
     * Cập nhật tồn kho
     */
    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> updateStock(
            @PathVariable String id,
            @RequestParam int quantity) {

        productService.updateStock(id, quantity);
        return ResponseEntity.ok(ApiResponse.success("Stock updated", null));
    }
}
