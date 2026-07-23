package com.whs.securecoding.admin;

import com.whs.securecoding.admin.dto.AdminUserResponse;
import com.whs.securecoding.admin.dto.UpdateUserStatusRequest;
import com.whs.securecoding.user.User;
import com.whs.securecoding.user.UserRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserRepository userRepository;
    private final AdminActionLogRepository adminActionLogRepository;

    public AdminUserController(UserRepository userRepository, AdminActionLogRepository adminActionLogRepository) {
        this.userRepository = userRepository;
        this.adminActionLogRepository = adminActionLogRepository;
    }

    @GetMapping
    public Page<AdminUserResponse> list(@RequestParam(required = false) String q,
                                         @PageableDefault(size = 20) Pageable pageable) {
        Page<User> page = StringUtils.hasText(q)
                ? userRepository.findByUsernameContainingIgnoreCase(q, pageable)
                : userRepository.findAll(pageable);
        return page.map(this::toResponse);
    }

    @PatchMapping("/{id}/status")
    @Transactional
    public AdminUserResponse updateStatus(@AuthenticationPrincipal Long adminId,
                                           @PathVariable Long id,
                                           @Valid @RequestBody UpdateUserStatusRequest request) {
        if (adminId.equals(id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "본인 계정 상태는 변경할 수 없습니다");
        }
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        user.setStatus(request.status());

        adminActionLogRepository.save(AdminActionLog.builder()
                .adminId(adminId)
                .actionType("USER_STATUS_CHANGE")
                .targetType("USER")
                .targetId(id)
                .detail("status=" + request.status())
                .build());

        return toResponse(user);
    }

    private AdminUserResponse toResponse(User user) {
        return new AdminUserResponse(user.getId(), user.getUsername(), user.getNickname(), user.getPoints(),
                user.getRole(), user.getStatus(), user.getCreatedAt());
    }
}
