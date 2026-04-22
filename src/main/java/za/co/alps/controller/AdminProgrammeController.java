package za.co.alps.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import za.co.alps.entity.*;
import za.co.alps.entity.enums.ApplicationStatus;
import za.co.alps.entity.enums.ProgrammeStatus;
import za.co.alps.entity.enums.ProgrammeType;
import za.co.alps.entity.enums.Role;
import za.co.alps.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/programmes")
public class AdminProgrammeController {

    private final ProgrammeRepository programmeRepository;
    private final ProgrammeLearnerRepository programmeLearnerRepository;
    private final ProgrammeSupervisorRepository programmeSupervisorRepository;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminProgrammeController(ProgrammeRepository programmeRepository,
                                     ProgrammeLearnerRepository programmeLearnerRepository,
                                     ProgrammeSupervisorRepository programmeSupervisorRepository,
                                     UserRepository userRepository,
                                     ApplicationRepository applicationRepository,
                                     PasswordEncoder passwordEncoder) {
        this.programmeRepository = programmeRepository;
        this.programmeLearnerRepository = programmeLearnerRepository;
        this.programmeSupervisorRepository = programmeSupervisorRepository;
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ── List all programmes ───────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> listProgrammes(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type) {

        List<Programme> programmes;
        if (status != null && type != null) {
            programmes = programmeRepository.findByTypeAndStatus(
                    ProgrammeType.valueOf(type), ProgrammeStatus.valueOf(status));
        } else if (status != null) {
            programmes = programmeRepository.findByStatus(ProgrammeStatus.valueOf(status));
        } else if (type != null) {
            programmes = programmeRepository.findByType(ProgrammeType.valueOf(type));
        } else {
            programmes = programmeRepository.findAll();
        }
        return ResponseEntity.ok(programmes.stream().map(this::toSummaryMap).collect(Collectors.toList()));
    }

    // ── Get single programme ──────────────────────────────────────────────────

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getProgramme(@PathVariable Long id) {
        Programme p = programmeRepository.findById(id).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(toDetailMap(p));
    }

    // ── Create programme ──────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<Map<String, Object>> createProgramme(@RequestBody Map<String, Object> body) {
        Programme p = new Programme();
        applyFields(p, body);
        programmeRepository.save(p);
        return ResponseEntity.ok(Map.of("id", p.getId(), "message", "Programme created."));
    }

    // ── Update programme ──────────────────────────────────────────────────────

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateProgramme(
            @PathVariable Long id, @RequestBody Map<String, Object> body) {
        Programme p = programmeRepository.findById(id).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();
        applyFields(p, body);
        programmeRepository.save(p);
        return ResponseEntity.ok(Map.of("message", "Programme updated."));
    }

    // ── Deactivate programme (soft delete → COMPLETED status) ─────────────────

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deactivateProgramme(@PathVariable Long id) {
        Programme p = programmeRepository.findById(id).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();
        p.setStatus(ProgrammeStatus.COMPLETED);
        programmeRepository.save(p);
        return ResponseEntity.ok(Map.of("message", "Programme deactivated (status set to COMPLETED)."));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // LEARNERS
    // ═══════════════════════════════════════════════════════════════════════════

    /** GET /api/admin/programmes/{id}/learners */
    @GetMapping("/{id}/learners")
    public ResponseEntity<List<Map<String, Object>>> getLearners(@PathVariable Long id) {
        Programme p = programmeRepository.findById(id).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();

        List<Map<String, Object>> result = programmeLearnerRepository.findByProgramme(p)
                .stream().map(pl -> {
                    User u = pl.getUser();
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("programmelearnerId", pl.getId());   // for DELETE
                    m.put("userId",      u.getId());
                    m.put("firstName",   u.getFirstName());
                    m.put("lastName",    u.getLastName());
                    m.put("email",       u.getEmail());
                    m.put("joinedDate",  pl.getJoinedDate() != null ? pl.getJoinedDate().toString() : null);
                    m.put("stipendAmount", pl.getStipendAmount());
                    return m;
                }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    /**
     * POST /api/admin/programmes/{id}/learners
     * Body options:
     *  A) { "applicationId": 5, "stipendAmount": 3500.00, "joinedDate": "2025-04-01" }
     *  B) { "userId": 12,        "stipendAmount": 3500.00, "joinedDate": "2025-04-01" }
     *
     * If applicationId is given and no user account exists yet, one is auto-created:
     *   email = application.email, password = BCrypt(idNumber), role = INTERN
     */
    @PostMapping("/{id}/learners")
    public ResponseEntity<Map<String, Object>> addLearner(
            @PathVariable Long id, @RequestBody Map<String, Object> body) {

        Programme programme = programmeRepository.findById(id).orElse(null);
        if (programme == null) return ResponseEntity.notFound().build();

        User learner;
        String createdNote = "";

        if (body.containsKey("applicationId")) {
            Long appId = asLong(body.get("applicationId"));
            Application app = applicationRepository.findById(appId).orElse(null);
            if (app == null)
                return ResponseEntity.badRequest().body(Map.of("error", "Application not found."));

            // Find or create user account
            Optional<User> existing = userRepository.findByEmail(app.getEmail());
            if (existing.isPresent()) {
                learner = existing.get();
            } else {
                learner = new User();
                learner.setFirstName(app.getFirstName());
                learner.setLastName(app.getLastName());
                learner.setEmail(app.getEmail());
                learner.setPassword(passwordEncoder.encode(app.getIdNumber()));
                learner.setRole(Role.INTERN);
                userRepository.save(learner);
                createdNote = " New user account created (temp password = ID number).";
            }
        } else if (body.containsKey("userId")) {
            Long userId = asLong(body.get("userId"));
            learner = userRepository.findById(userId).orElse(null);
            if (learner == null)
                return ResponseEntity.badRequest().body(Map.of("error", "User not found."));
        } else {
            return ResponseEntity.badRequest().body(Map.of("error", "Provide applicationId or userId."));
        }

        // Prevent duplicates
        if (programmeLearnerRepository.findByProgrammeAndUser(programme, learner).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Learner is already enrolled in this programme."));
        }

        ProgrammeLearner pl = new ProgrammeLearner();
        pl.setProgramme(programme);
        pl.setUser(learner);
        pl.setStipendAmount(asBigDecimal(body.get("stipendAmount")));
        pl.setJoinedDate(parseDate(body.get("joinedDate")));
        programmeLearnerRepository.save(pl);

        return ResponseEntity.ok(Map.of(
                "message", "Learner added to programme." + createdNote,
                "programmelearnerId", pl.getId(),
                "userId", learner.getId()));
    }

    /**
     * PUT /api/admin/programmes/{id}/learners/{programmelearnerId}
     * Body: { "stipendAmount": 4000.00 }
     */
    @PutMapping("/{id}/learners/{programmelearnerId}")
    public ResponseEntity<Map<String, Object>> updateLearnerStipend(
            @PathVariable Long id,
            @PathVariable Long programmelearnerId,
            @RequestBody Map<String, Object> body) {

        ProgrammeLearner pl = programmeLearnerRepository.findById(programmelearnerId).orElse(null);
        if (pl == null || !pl.getProgramme().getId().equals(id))
            return ResponseEntity.notFound().build();

        if (body.containsKey("stipendAmount")) pl.setStipendAmount(asBigDecimal(body.get("stipendAmount")));
        if (body.containsKey("joinedDate"))    pl.setJoinedDate(parseDate(body.get("joinedDate")));
        programmeLearnerRepository.save(pl);
        return ResponseEntity.ok(Map.of("message", "Stipend updated."));
    }

    /**
     * DELETE /api/admin/programmes/{id}/learners/{programmelearnerId}
     */
    @DeleteMapping("/{id}/learners/{programmelearnerId}")
    public ResponseEntity<Map<String, Object>> removeLearner(
            @PathVariable Long id, @PathVariable Long programmelearnerId) {

        ProgrammeLearner pl = programmeLearnerRepository.findById(programmelearnerId).orElse(null);
        if (pl == null || !pl.getProgramme().getId().equals(id))
            return ResponseEntity.notFound().build();

        programmeLearnerRepository.delete(pl);
        return ResponseEntity.ok(Map.of("message", "Learner removed from programme."));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // SUPERVISORS
    // ═══════════════════════════════════════════════════════════════════════════

    /** GET /api/admin/programmes/{id}/supervisors */
    @GetMapping("/{id}/supervisors")
    public ResponseEntity<List<Map<String, Object>>> getSupervisors(@PathVariable Long id) {
        Programme p = programmeRepository.findById(id).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();

        List<Map<String, Object>> result = programmeSupervisorRepository.findByProgramme(p)
                .stream().map(ps -> {
                    User u = ps.getUser();
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("programmeSupervisorId", ps.getId());
                    m.put("userId",    u.getId());
                    m.put("firstName", u.getFirstName());
                    m.put("lastName",  u.getLastName());
                    m.put("email",     u.getEmail());
                    return m;
                }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    /**
     * POST /api/admin/programmes/{id}/supervisors
     * Body: { "userId": 8 }
     */
    @PostMapping("/{id}/supervisors")
    public ResponseEntity<Map<String, Object>> addSupervisor(
            @PathVariable Long id, @RequestBody Map<String, Object> body) {

        Programme programme = programmeRepository.findById(id).orElse(null);
        if (programme == null) return ResponseEntity.notFound().build();

        Long userId = asLong(body.get("userId"));
        if (userId == null) return ResponseEntity.badRequest().body(Map.of("error", "userId is required."));

        User supervisor = userRepository.findById(userId).orElse(null);
        if (supervisor == null) return ResponseEntity.notFound().build();

        if (supervisor.getRole() != Role.SUPERVISOR)
            return ResponseEntity.badRequest().body(Map.of("error", "User does not have SUPERVISOR role."));

        if (programmeSupervisorRepository.findByProgrammeAndUser(programme, supervisor).isPresent())
            return ResponseEntity.badRequest().body(Map.of("error", "Supervisor already assigned to this programme."));

        ProgrammeSupervisor ps = new ProgrammeSupervisor();
        ps.setProgramme(programme);
        ps.setUser(supervisor);
        programmeSupervisorRepository.save(ps);

        return ResponseEntity.ok(Map.of(
                "message", "Supervisor assigned.",
                "programmeSupervisorId", ps.getId()));
    }

    /**
     * DELETE /api/admin/programmes/{id}/supervisors/{programmeSupervisorId}
     */
    @DeleteMapping("/{id}/supervisors/{programmeSupervisorId}")
    public ResponseEntity<Map<String, Object>> removeSupervisor(
            @PathVariable Long id, @PathVariable Long programmeSupervisorId) {

        ProgrammeSupervisor ps = programmeSupervisorRepository.findById(programmeSupervisorId).orElse(null);
        if (ps == null || !ps.getProgramme().getId().equals(id))
            return ResponseEntity.notFound().build();

        programmeSupervisorRepository.delete(ps);
        return ResponseEntity.ok(Map.of("message", "Supervisor removed."));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // SEARCH helpers (for modal search)
    // ═══════════════════════════════════════════════════════════════════════════

    /** GET /api/admin/programmes/search/applications?q=john */
    @GetMapping("/search/applications")
    public ResponseEntity<List<Map<String, Object>>> searchApplications(@RequestParam String q) {
        List<Application> apps = applicationRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(q, q, q)
                .stream()
                .filter(a -> a.getStatus() == ApplicationStatus.APPROVED)
                .collect(Collectors.toList());

        List<Map<String, Object>> result = apps.stream().map(a -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("applicationId", a.getId());
            m.put("firstName", a.getFirstName());
            m.put("lastName",  a.getLastName());
            m.put("email",     a.getEmail());
            m.put("idNumber",  a.getIdNumber());
            m.put("hasAccount", userRepository.findByEmail(a.getEmail()).isPresent());
            return m;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    /** GET /api/admin/programmes/search/supervisors?q=john */
    @GetMapping("/search/supervisors")
    public ResponseEntity<List<Map<String, Object>>> searchSupervisors(@RequestParam String q) {
        List<User> users = userRepository.findByRoleAndFirstNameContainingIgnoreCaseOrRoleAndLastNameContainingIgnoreCaseOrRoleAndEmailContainingIgnoreCase(
                Role.SUPERVISOR, q, Role.SUPERVISOR, q, Role.SUPERVISOR, q);

        List<Map<String, Object>> result = users.stream().map(u -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("userId",    u.getId());
            m.put("firstName", u.getFirstName());
            m.put("lastName",  u.getLastName());
            m.put("email",     u.getEmail());
            return m;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    // ── Private helpers ────────────────────────────────────────────────────────

    private void applyFields(Programme p, Map<String, Object> body) {
        if (body.containsKey("name"))                  p.setName(str(body.get("name")));
        if (body.containsKey("type"))                  p.setType(ProgrammeType.valueOf(str(body.get("type"))));
        if (body.containsKey("status"))                p.setStatus(ProgrammeStatus.valueOf(str(body.get("status"))));
        if (body.containsKey("companyName"))           p.setCompanyName(str(body.get("companyName")));
        if (body.containsKey("hostEmployer"))          p.setHostEmployer(str(body.get("hostEmployer")));
        if (body.containsKey("contractNo"))            p.setContractNo(str(body.get("contractNo")));
        if (body.containsKey("trainingProvider"))      p.setTrainingProvider(str(body.get("trainingProvider")));
        if (body.containsKey("qualificationId"))       p.setQualificationId(str(body.get("qualificationId")));
        if (body.containsKey("qualificationTitle"))    p.setQualificationTitle(str(body.get("qualificationTitle")));
        if (body.containsKey("nqfLevel"))              p.setNqfLevel(str(body.get("nqfLevel")));
        if (body.containsKey("programmeDescription"))  p.setProgrammeDescription(str(body.get("programmeDescription")));
        if (body.containsKey("startDate"))             p.setStartDate(parseDate(body.get("startDate")));
        if (body.containsKey("endDate"))               p.setEndDate(parseDate(body.get("endDate")));
        if (body.containsKey("totalLearnersApproved")) p.setTotalLearnersApproved(asInt(body.get("totalLearnersApproved")));
        if (body.containsKey("numberOfTerminations"))  p.setNumberOfTerminations(asInt(body.get("numberOfTerminations")));
        if (body.containsKey("currentLearners"))       p.setCurrentLearners(asInt(body.get("currentLearners")));
    }

    private Map<String, Object> toSummaryMap(Programme p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId()); m.put("name", p.getName());
        m.put("type",   p.getType()   != null ? p.getType().name()   : null);
        m.put("status", p.getStatus() != null ? p.getStatus().name() : null);
        m.put("companyName",  p.getCompanyName());
        m.put("contractNo",   p.getContractNo());
        m.put("nqfLevel",     p.getNqfLevel());
        m.put("currentLearners", p.getCurrentLearners());
        m.put("startDate", p.getStartDate() != null ? p.getStartDate().toString() : null);
        m.put("endDate",   p.getEndDate()   != null ? p.getEndDate().toString()   : null);
        return m;
    }

    private Map<String, Object> toDetailMap(Programme p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId()); m.put("name", p.getName());
        m.put("type",   p.getType()   != null ? p.getType().name()   : null);
        m.put("status", p.getStatus() != null ? p.getStatus().name() : null);
        m.put("companyName", p.getCompanyName()); m.put("hostEmployer", p.getHostEmployer());
        m.put("contractNo", p.getContractNo()); m.put("trainingProvider", p.getTrainingProvider());
        m.put("qualificationId", p.getQualificationId()); m.put("qualificationTitle", p.getQualificationTitle());
        m.put("nqfLevel", p.getNqfLevel()); m.put("programmeDescription", p.getProgrammeDescription());
        m.put("startDate", p.getStartDate() != null ? p.getStartDate().toString() : null);
        m.put("endDate",   p.getEndDate()   != null ? p.getEndDate().toString()   : null);
        m.put("totalLearnersApproved", p.getTotalLearnersApproved());
        m.put("numberOfTerminations", p.getNumberOfTerminations());
        m.put("currentLearners", p.getCurrentLearners());
        return m;
    }

    private String str(Object v)          { return v != null ? v.toString() : null; }
    private Long asLong(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.longValue();
        try { return Long.parseLong(v.toString()); } catch (Exception e) { return null; }
    }
    private Integer asInt(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.intValue();
        try { return Integer.parseInt(v.toString()); } catch (Exception e) { return null; }
    }
    private BigDecimal asBigDecimal(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return BigDecimal.valueOf(n.doubleValue());
        try { return new BigDecimal(v.toString()); } catch (Exception e) { return null; }
    }
    private LocalDate parseDate(Object v) {
        if (v == null) return null;
        try { return LocalDate.parse(v.toString()); } catch (Exception e) { return null; }
    }
}
