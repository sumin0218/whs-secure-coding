package com.whs.securecoding.point;

import com.whs.securecoding.point.dto.PointMeResponse;
import com.whs.securecoding.point.dto.PointTransactionResponse;
import com.whs.securecoding.point.dto.TransferRequest;
import com.whs.securecoding.user.User;
import com.whs.securecoding.user.UserRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/points")
public class PointController {

    private final PointService pointService;
    private final UserRepository userRepository;
    private final PointTransactionRepository pointTransactionRepository;

    public PointController(PointService pointService,
                            UserRepository userRepository,
                            PointTransactionRepository pointTransactionRepository) {
        this.pointService = pointService;
        this.userRepository = userRepository;
        this.pointTransactionRepository = pointTransactionRepository;
    }

    @GetMapping("/me")
    public PointMeResponse me(@AuthenticationPrincipal Long userId, @PageableDefault(size = 20) Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Page<PointTransactionResponse> transactions = pointTransactionRepository.findAllForUser(userId, pageable)
                .map(this::toResponse);
        return new PointMeResponse(user.getPoints(), transactions);
    }

    @PostMapping("/transfer")
    public PointTransactionResponse transfer(@AuthenticationPrincipal Long userId,
                                              @Valid @RequestBody TransferRequest request) {
        return toResponse(pointService.transfer(userId, request));
    }

    private PointTransactionResponse toResponse(PointTransaction t) {
        return new PointTransactionResponse(t.getId(), t.getType(), t.getFromUserId(), t.getToUserId(),
                t.getAmount(), t.getBalanceAfter(), t.getCreatedAt());
    }
}
