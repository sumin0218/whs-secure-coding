package com.whs.securecoding.product;

import com.whs.securecoding.product.dto.CreateProductRequest;
import com.whs.securecoding.product.dto.ImageUploadResponse;
import com.whs.securecoding.product.dto.ProductDetailResponse;
import com.whs.securecoding.product.dto.ProductSummaryResponse;
import com.whs.securecoding.product.dto.UpdateProductRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ProductController {

    private final ProductRepository productRepository;
    private final ImageStorageService imageStorageService;

    public ProductController(ProductRepository productRepository, ImageStorageService imageStorageService) {
        this.productRepository = productRepository;
        this.imageStorageService = imageStorageService;
    }

    @PostMapping("/api/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDetailResponse create(@AuthenticationPrincipal Long userId,
                                         @Valid @RequestBody CreateProductRequest request) {
        Product product = Product.builder()
                .sellerId(userId)
                .name(request.name())
                .price(request.price())
                .description(request.description())
                .imageUrl(request.imageUrl())
                .status(ProductStatus.ON_SALE)
                .reportCount(0)
                .build();
        return toDetail(productRepository.save(product));
    }

    @GetMapping("/api/products")
    public Page<ProductSummaryResponse> list(@RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) Integer minPrice,
                                              @RequestParam(required = false) Integer maxPrice,
                                              @PageableDefault(size = 20) Pageable pageable) {
        return productRepository.search(ProductStatus.ON_SALE, keyword, minPrice, maxPrice, pageable)
                .map(p -> new ProductSummaryResponse(p.getId(), p.getName()));
    }

    @GetMapping("/api/products/{id}")
    public ProductDetailResponse getDetail(@PathVariable Long id,
                                            @AuthenticationPrincipal Long userId) {
        Product product = findViewable(id, userId);
        return toDetail(product);
    }

    @PatchMapping("/api/products/{id}")
    @Transactional
    public ProductDetailResponse update(@PathVariable Long id,
                                         @AuthenticationPrincipal Long userId,
                                         @Valid @RequestBody UpdateProductRequest request) {
        Product product = findOwned(id, userId);
        product.setName(request.name());
        product.setPrice(request.price());
        product.setDescription(request.description());
        product.setImageUrl(request.imageUrl());
        return toDetail(product);
    }

    @DeleteMapping("/api/products/{id}")
    @Transactional
    public void delete(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        Product product = findOwned(id, userId);
        productRepository.delete(product);
    }

    @GetMapping("/api/users/me/products")
    public Page<ProductDetailResponse> myProducts(@AuthenticationPrincipal Long userId,
                                                   @PageableDefault(size = 20) Pageable pageable) {
        return productRepository.findBySellerId(userId, pageable).map(this::toDetail);
    }

    @PostMapping("/api/products/images")
    public ImageUploadResponse uploadImage(@AuthenticationPrincipal Long userId,
                                            @RequestParam("file") MultipartFile file) {
        return new ImageUploadResponse(imageStorageService.store(file));
    }

    private Product findViewable(Long id, Long viewerId) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        boolean isOwner = viewerId != null && viewerId.equals(product.getSellerId());
        if (product.getStatus() == ProductStatus.BLOCKED && !isOwner) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return product;
    }

    private Product findOwned(Long id, Long userId) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!product.getSellerId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인 상품만 수정/삭제할 수 있습니다");
        }
        return product;
    }

    private ProductDetailResponse toDetail(Product product) {
        return new ProductDetailResponse(product.getId(), product.getName(), product.getPrice(),
                product.getDescription(), product.getImageUrl(), product.getSellerId(),
                product.getStatus(), product.getCreatedAt());
    }
}
