package com.whs.securecoding.admin;

import com.whs.securecoding.admin.dto.AdminActionLogResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/logs")
public class AdminLogController {

    private final AdminActionLogRepository adminActionLogRepository;

    public AdminLogController(AdminActionLogRepository adminActionLogRepository) {
        this.adminActionLogRepository = adminActionLogRepository;
    }

    @GetMapping
    public Page<AdminActionLogResponse> list(@PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
                                              Pageable pageable) {
        return adminActionLogRepository.findAll(pageable).map(log -> new AdminActionLogResponse(
                log.getId(), log.getAdminId(), log.getActionType(), log.getTargetType(),
                log.getTargetId(), log.getDetail(), log.getCreatedAt()));
    }
}
