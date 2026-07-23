package com.whs.securecoding.admin;

import com.whs.securecoding.point.PointService;
import com.whs.securecoding.point.PointTransaction;
import com.whs.securecoding.point.dto.AdjustPointsRequest;
import com.whs.securecoding.point.dto.PointTransactionResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/points")
public class AdminPointController {

    private final PointService pointService;
    private final AdminActionLogRepository adminActionLogRepository;

    public AdminPointController(PointService pointService, AdminActionLogRepository adminActionLogRepository) {
        this.pointService = pointService;
        this.adminActionLogRepository = adminActionLogRepository;
    }

    @PostMapping("/{userId}/charge")
    public PointTransactionResponse charge(@AuthenticationPrincipal Long adminId,
                                            @PathVariable Long userId,
                                            @Valid @RequestBody AdjustPointsRequest request) {
        PointTransaction transaction = pointService.adminCharge(userId, request.amount());
        logAction(adminId, "POINT_CHARGE", userId, request.amount());
        return toResponse(transaction);
    }

    @PostMapping("/{userId}/deduct")
    public PointTransactionResponse deduct(@AuthenticationPrincipal Long adminId,
                                            @PathVariable Long userId,
                                            @Valid @RequestBody AdjustPointsRequest request) {
        PointTransaction transaction = pointService.adminDeduct(userId, request.amount());
        logAction(adminId, "POINT_DEDUCT", userId, request.amount());
        return toResponse(transaction);
    }

    private void logAction(Long adminId, String actionType, Long targetUserId, int amount) {
        adminActionLogRepository.save(AdminActionLog.builder()
                .adminId(adminId)
                .actionType(actionType)
                .targetType("USER")
                .targetId(targetUserId)
                .detail("amount=" + amount)
                .build());
    }

    private PointTransactionResponse toResponse(PointTransaction t) {
        return new PointTransactionResponse(t.getId(), t.getType(), t.getFromUserId(), t.getToUserId(),
                t.getAmount(), t.getBalanceAfter(), t.getCreatedAt());
    }
}
