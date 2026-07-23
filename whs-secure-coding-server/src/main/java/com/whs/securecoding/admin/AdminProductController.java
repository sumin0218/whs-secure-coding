package com.whs.securecoding.admin;

import com.whs.securecoding.admin.dto.UpdateProductStatusRequest;
import com.whs.securecoding.product.Product;
import com.whs.securecoding.product.ProductRepository;
import com.whs.securecoding.product.dto.ProductDetailResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {

    private final ProductRepository productRepository;
    private final AdminActionLogRepository adminActionLogRepository;

    public AdminProductController(ProductRepository productRepository,
                                   AdminActionLogRepository adminActionLogRepository) {
        this.productRepository = productRepository;
        this.adminActionLogRepository = adminActionLogRepository;
    }

    @GetMapping
    public Page<ProductDetailResponse> list(@RequestParam(required = false) String keyword,
                                             @PageableDefault(size = 20) Pageable pageable) {
        return productRepository.searchAnyStatus(keyword, pageable).map(this::toResponse);
    }

    @PatchMapping("/{id}/status")
    @Transactional
    public ProductDetailResponse updateStatus(@AuthenticationPrincipal Long adminId,
                                               @PathVariable Long id,
                                               @Valid @RequestBody UpdateProductStatusRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        product.setStatus(request.status());

        adminActionLogRepository.save(AdminActionLog.builder()
                .adminId(adminId)
                .actionType("PRODUCT_STATUS_CHANGE")
                .targetType("PRODUCT")
                .targetId(id)
                .detail("status=" + request.status())
                .build());

        return toResponse(product);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public void delete(@AuthenticationPrincipal Long adminId, @PathVariable Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        productRepository.delete(product);

        adminActionLogRepository.save(AdminActionLog.builder()
                .adminId(adminId)
                .actionType("PRODUCT_DELETE")
                .targetType("PRODUCT")
                .targetId(id)
                .detail("name=" + product.getName())
                .build());
    }

    private ProductDetailResponse toResponse(Product product) {
        return new ProductDetailResponse(product.getId(), product.getName(), product.getPrice(),
                product.getDescription(), product.getImageUrl(), product.getSellerId(),
                product.getStatus(), product.getCreatedAt());
    }
}
