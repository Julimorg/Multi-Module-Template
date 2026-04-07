package com.ecommerce.product.service;

import com.ecommerce.product.dto.ProductDtos.*;
import com.ecommerce.product.entity.Category;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.repository.CategoryRepository;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.shared.exception.AppException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Category category = resolveCategory(request.getCategoryId());

        Product product = Product.builder()
                .name(request.getName())
                .slug(toSlug(request.getName()))
                .description(request.getDescription())
                .price(request.getPrice())
                .salePrice(request.getSalePrice())
                .stock(request.getStock())
                .sku(request.getSku())
                .imageUrl(request.getImageUrl())
                .images(request.getImages())
                .category(category)
                .build();

        return toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findById(id);

        product.setName(request.getName());
        product.setSlug(toSlug(request.getName()));
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setSalePrice(request.getSalePrice());
        product.setStock(request.getStock());
        product.setImageUrl(request.getImageUrl());
        product.setImages(request.getImages());
        product.setCategory(resolveCategory(request.getCategoryId()));

        return toResponse(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        Product product = findById(id);
        product.setStatus(Product.Status.INACTIVE);
        productRepository.save(product);
    }

    public ProductResponse getById(Long id) {
        return toResponse(findById(id));
    }

    public Page<ProductResponse> search(ProductSearchRequest request) {
        Sort sort = request.getSortDir().equalsIgnoreCase("asc")
                ? Sort.by(request.getSortBy()).ascending()
                : Sort.by(request.getSortBy()).descending();
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), sort);

        Product.Status status = request.getStatus() != null
                ? Product.Status.valueOf(request.getStatus().toUpperCase()) : null;

        return productRepository.search(
                request.getKeyword(), request.getCategoryId(),
                request.getMinPrice(), request.getMaxPrice(),
                status, pageable
        ).map(this::toResponse);
    }

    @Transactional
    public void decreaseStock(Long productId, int quantity) {
        int updated = productRepository.decreaseStock(productId, quantity);
        if (updated == 0) {
            throw AppException.badRequest("Sản phẩm #" + productId + " không đủ hàng");
        }
    }

    @Transactional
    public void increaseStock(Long productId, int quantity) {
        productRepository.increaseStock(productId, quantity);
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Product", id));
    }

    private Category resolveCategory(Long categoryId) {
        if (categoryId == null) return null;
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> AppException.notFound("Category", categoryId));
    }

    private ProductResponse toResponse(Product p) {
        ProductResponse r = new ProductResponse();
        r.setId(p.getId());
        r.setName(p.getName());
        r.setSlug(p.getSlug());
        r.setDescription(p.getDescription());
        r.setPrice(p.getPrice());
        r.setSalePrice(p.getSalePrice());
        r.setEffectivePrice(p.getEffectivePrice());
        r.setStock(p.getStock());
        r.setSku(p.getSku());
        r.setImageUrl(p.getImageUrl());
        r.setImages(p.getImages());
        r.setStatus(p.getStatus().name());
        if (p.getCategory() != null) {
            CategoryResponse cr = new CategoryResponse();
            cr.setId(p.getCategory().getId());
            cr.setName(p.getCategory().getName());
            cr.setSlug(p.getCategory().getSlug());
            r.setCategory(cr);
        }
        return r;
    }

    private static final Pattern NON_ASCII = Pattern.compile("[^\\w\\s-]");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    public static String toSlug(String input) {
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
        return NON_ASCII.matcher(normalized).replaceAll("")
                .toLowerCase(Locale.ROOT)
                .trim()
                .replaceAll(WHITESPACE.pattern(), "-");
    }
}
