package za.co.alps.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import za.co.alps.entity.Programme;
import za.co.alps.entity.enums.ApplicationStatus;
import za.co.alps.entity.enums.ProgrammeStatus;
import za.co.alps.entity.enums.ProgrammeType;
import za.co.alps.repository.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/dashboard")
public class DashboardController {

    private final ApplicationRepository    applicationRepository;
    private final ProgrammeRepository      programmeRepository;
    private final ProgrammeLearnerRepository programmeLearnerRepository;
    private final RegisterRepository       registerRepository;

    public DashboardController(ApplicationRepository applicationRepository,
                                ProgrammeRepository programmeRepository,
                                ProgrammeLearnerRepository programmeLearnerRepository,
                                RegisterRepository registerRepository) {
        this.applicationRepository     = applicationRepository;
        this.programmeRepository       = programmeRepository;
        this.programmeLearnerRepository = programmeLearnerRepository;
        this.registerRepository        = registerRepository;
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

        // ── Programme stats ───────────────────────────────────────────────────
        List<Programme> activeProgrammes   = programmeRepository.findByStatus(ProgrammeStatus.ACTIVE);
        List<Programme> activeInternships  = programmeRepository.findByTypeAndStatus(ProgrammeType.INTERNSHIP,  ProgrammeStatus.ACTIVE);
        List<Programme> activeLearnerships = programmeRepository.findByTypeAndStatus(ProgrammeType.LEARNERSHIP, ProgrammeStatus.ACTIVE);

        long totalActiveLearners = activeProgrammes.stream()
                .mapToLong(p -> programmeLearnerRepository.findByProgramme(p).size())
                .sum();

        long pendingVerifications = activeProgrammes.isEmpty() ? 0
                : registerRepository.countPendingVerificationByProgrammes(activeProgrammes);

        resp.put("activeProgrammes",      activeProgrammes.size());
        resp.put("totalActiveLearners",   totalActiveLearners);
        resp.put("totalInternships",      activeInternships.size());
        resp.put("totalLearnerships",     activeLearnerships.size());
        resp.put("pendingVerifications",  pendingVerifications);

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

        // ── Active programmes table ───────────────────────────────────────────
        List<Map<String, Object>> progRows = activeProgrammes.stream().map(p -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id",          p.getId());
            m.put("name",        p.getName());
            m.put("type",        p.getType() != null ? p.getType().name() : null);
            m.put("companyName", p.getCompanyName());
            m.put("currentLearners", p.getCurrentLearners() != null ? p.getCurrentLearners()
                    : programmeLearnerRepository.findByProgramme(p).size());
            m.put("startDate",   p.getStartDate() != null ? p.getStartDate().toString() : null);
            m.put("endDate",     p.getEndDate()   != null ? p.getEndDate().toString()   : null);
            long pending = registerRepository.findPendingVerificationByProgramme(p).size();
            m.put("pendingRegisters", pending);
            return m;
        }).collect(Collectors.toList());
        resp.put("activeProgrammesList", progRows);

        return ResponseEntity.ok(resp);
    }
}
