package com.whs.securecoding.admin;

import com.whs.securecoding.report.Report;
import com.whs.securecoding.report.ReportRepository;
import com.whs.securecoding.report.dto.ReportResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin/reports")
public class AdminReportController {

    private final ReportRepository reportRepository;
    private final AdminActionLogRepository adminActionLogRepository;

    public AdminReportController(ReportRepository reportRepository,
                                  AdminActionLogRepository adminActionLogRepository) {
        this.reportRepository = reportRepository;
        this.adminActionLogRepository = adminActionLogRepository;
    }

    @GetMapping
    public Page<ReportResponse> list(@PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
                                      Pageable pageable) {
        return reportRepository.findAll(pageable).map(this::toResponse);
    }

    @PatchMapping("/{id}")
    @Transactional
    public ReportResponse markHandled(@AuthenticationPrincipal Long adminId, @PathVariable Long id) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        report.setHandled(true);

        adminActionLogRepository.save(AdminActionLog.builder()
                .adminId(adminId)
                .actionType("REPORT_HANDLED")
                .targetType(report.getTargetType().name())
                .targetId(report.getTargetId())
                .detail("reportId=" + report.getId())
                .build());

        return toResponse(report);
    }

    private ReportResponse toResponse(Report report) {
        return new ReportResponse(report.getId(), report.getReporterId(), report.getTargetType(),
                report.getTargetId(), report.getReason(), report.isHandled(), report.getCreatedAt());
    }
}
