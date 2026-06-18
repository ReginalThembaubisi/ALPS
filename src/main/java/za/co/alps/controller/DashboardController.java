package za.co.alps.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import za.co.alps.entity.enums.ApplicationStatus;
import za.co.alps.repository.ApplicationRepository;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/dashboard")
public class DashboardController {

    private final ApplicationRepository applicationRepository;

    public DashboardController(ApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    /**
     * GET /api/admin/dashboard/stats
     * Returns all data needed to render the admin dashboard in a single call.
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> resp = new LinkedHashMap<>();

        // ── Application stats ────────────────────────────────────────────────
        long totalApps    = applicationRepository.count();
        long pendingApps  = applicationRepository.findByStatus(ApplicationStatus.PENDING).size();
        long approvedApps = applicationRepository.findByStatus(ApplicationStatus.APPROVED).size();
        long rejectedApps = applicationRepository.findByStatus(ApplicationStatus.REJECTED).size();

        resp.put("totalApplications",    totalApps);
        resp.put("pendingApplications",  pendingApps);
        resp.put("approvedApplications", approvedApps);
        resp.put("rejectedApplications", rejectedApps);

        // ── Recent applications (last 10) ─────────────────────────────────────
        List<Map<String, Object>> recentApps = applicationRepository
                .findAll(PageRequest.of(0, 10, Sort.by("createdAt").descending()))
                .getContent()
                .stream()
                .map(a -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id",            a.getId());
                    m.put("firstName",     a.getFirstName());
                    m.put("lastName",      a.getLastName());
                    m.put("email",         a.getEmail());
                    m.put("programmeType", a.getProgrammeType() != null ? a.getProgrammeType().name() : null);
                    m.put("status",        a.getStatus() != null ? a.getStatus().name() : null);
                    m.put("createdAt",     a.getCreatedAt() != null ? a.getCreatedAt().toLocalDate().toString() : null);
                    return m;
                })
                .collect(Collectors.toList());
        resp.put("recentApplications", recentApps);

        return ResponseEntity.ok(resp);
    }
}
