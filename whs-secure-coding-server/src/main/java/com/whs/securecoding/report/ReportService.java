package com.whs.securecoding.report;

import com.whs.securecoding.product.Product;
import com.whs.securecoding.product.ProductRepository;
import com.whs.securecoding.product.ProductStatus;
import com.whs.securecoding.report.dto.CreateReportRequest;
import com.whs.securecoding.user.UserRepository;
import com.whs.securecoding.user.UserStatus;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReportService {

    private static final int AUTO_ACTION_THRESHOLD = 5;

    private final ReportRepository reportRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ReportService(ReportRepository reportRepository,
                          ProductRepository productRepository,
                          UserRepository userRepository) {
        this.reportRepository = reportRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Report createReport(Long reporterId, CreateReportRequest request) {
        validateTarget(reporterId, request.targetType(), request.targetId());

        if (reportRepository.existsByReporterIdAndTargetTypeAndTargetId(
                reporterId, request.targetType(), request.targetId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 신고한 대상입니다");
        }

        Report report = reportRepository.save(Report.builder()
                .reporterId(reporterId)
                .targetType(request.targetType())
                .targetId(request.targetId())
                .reason(request.reason())
                .handled(false)
                .build());

        applyAutoActionIfThresholdReached(request.targetType(), request.targetId());
        return report;
    }

    private void validateTarget(Long reporterId, ReportTargetType type, Long targetId) {
        if (type == ReportTargetType.PRODUCT) {
            Product product = productRepository.findById(targetId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "상품을 찾을 수 없습니다"));
            if (product.getSellerId().equals(reporterId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "본인 상품은 신고할 수 없습니다");
            }
        } else {
            if (targetId.equals(reporterId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "자기 자신은 신고할 수 없습니다");
            }
            if (!userRepository.existsById(targetId)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다");
            }
        }
    }

    private void applyAutoActionIfThresholdReached(ReportTargetType type, Long targetId) {
        if (type == ReportTargetType.PRODUCT) {
            productRepository.findById(targetId).ifPresent(product -> {
                product.setReportCount(product.getReportCount() + 1);
                if (product.getReportCount() >= AUTO_ACTION_THRESHOLD && product.getStatus() != ProductStatus.BLOCKED) {
                    product.setStatus(ProductStatus.BLOCKED);
                }
            });
        } else {
            long count = reportRepository.countByTargetTypeAndTargetId(ReportTargetType.USER, targetId);
            if (count >= AUTO_ACTION_THRESHOLD) {
                userRepository.findById(targetId).ifPresent(user -> {
                    if (user.getStatus() == UserStatus.ACTIVE) {
                        user.setStatus(UserStatus.DORMANT);
                    }
                });
            }
        }
    }
}
