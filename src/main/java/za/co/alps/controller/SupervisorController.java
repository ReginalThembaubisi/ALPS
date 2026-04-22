package za.co.alps.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import za.co.alps.entity.*;
import za.co.alps.repository.*;
import za.co.alps.service.SupervisorService;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/supervisor")
public class SupervisorController {

    private final SupervisorService supervisorService;
    private final UserRepository userRepository;
    private final RegisterRepository registerRepository;

    public SupervisorController(SupervisorService supervisorService,
                                 UserRepository userRepository,
                                 RegisterRepository registerRepository) {
        this.supervisorService = supervisorService;
        this.userRepository = userRepository;
        this.registerRepository = registerRepository;
    }

    // ─── Helper ──────────────────────────────────────────────────────────────

    private User resolveUser(UserDetails principal) {
        return userRepository.findByEmail(principal.getUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }

    // ─── Dashboard data ───────────────────────────────────────────────────────

    /**
     * GET /api/supervisor/dashboard
     * Returns: programmes, their pending registers, and total badge count.
     */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard(
            @AuthenticationPrincipal UserDetails principal) {

        User supervisor = resolveUser(principal);
        List<Programme> programmes = supervisorService.getProgrammesForSupervisor(supervisor);

        List<Map<String, Object>> programmeData = new ArrayList<>();
        long totalPending = 0;

        for (Programme prog : programmes) {
            List<Register> pending = supervisorService.getPendingRegisters(prog);
            totalPending += pending.size();

            List<Map<String, Object>> pendingList = pending.stream().map(r -> {
                Map<String, Object> rm = new LinkedHashMap<>();
                rm.put("id", r.getId());
                rm.put("weekStartDate", r.getWeekStartDate() != null ? r.getWeekStartDate().toString() : null);
                rm.put("weekEndDate", r.getWeekEndDate() != null ? r.getWeekEndDate().toString() : null);
                rm.put("month", r.getMonth());
                rm.put("year", r.getYear());
                return rm;
            }).collect(Collectors.toList());

            Map<String, Object> pm = new LinkedHashMap<>();
            pm.put("id", prog.getId());
            pm.put("name", prog.getName());
            pm.put("pendingRegisters", pendingList);
            pm.put("pendingCount", pending.size());
            programmeData.add(pm);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("supervisorName", supervisor.getFirstName() + " " + supervisor.getLastName());
        response.put("supervisorEmail", supervisor.getEmail());
        response.put("totalPending", totalPending);
        response.put("programmes", programmeData);

        return ResponseEntity.ok(response);
    }

    // ─── Register detail for verification ────────────────────────────────────

    /**
     * GET /api/supervisor/registers/{registerId}
     * Returns full register with all learner rows, statuses, and signature URLs.
     */
    @GetMapping("/registers/{registerId}")
    public ResponseEntity<Map<String, Object>> getRegisterDetail(
            @PathVariable Long registerId,
            @AuthenticationPrincipal UserDetails principal) {

        Register register = registerRepository.findById(registerId)
                .orElse(null);
        if (register == null) return ResponseEntity.notFound().build();

        List<RegisterEntry> entries = supervisorService.getRegisterEntries(register);

        List<Map<String, Object>> entryRows = entries.stream().map(e -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", e.getId());
            row.put("learnerName", e.getLearner().getFirstName() + " " + e.getLearner().getLastName());
            row.put("mondayStatus", e.getMondayStatus() != null ? e.getMondayStatus().name() : null);
            row.put("tuesdayStatus", e.getTuesdayStatus() != null ? e.getTuesdayStatus().name() : null);
            row.put("wednesdayStatus", e.getWednesdayStatus() != null ? e.getWednesdayStatus().name() : null);
            row.put("thursdayStatus", e.getThursdayStatus() != null ? e.getThursdayStatus().name() : null);
            row.put("fridayStatus", e.getFridayStatus() != null ? e.getFridayStatus().name() : null);
            // Convert file path → web URL for signature images
            row.put("mondaySigUrl", pathToUrl(e.getMondaySignaturePath()));
            row.put("tuesdaySigUrl", pathToUrl(e.getTuesdaySignaturePath()));
            row.put("wednesdaySigUrl", pathToUrl(e.getWednesdaySignaturePath()));
            row.put("thursdaySigUrl", pathToUrl(e.getThursdaySignaturePath()));
            row.put("fridaySigUrl", pathToUrl(e.getFridaySignaturePath()));
            row.put("totalDaysAttended", e.getTotalDaysAttended());
            row.put("totalDaysAbsent", e.getTotalDaysAbsent());
            row.put("stipendToReceive", e.getStipendToReceive());
            return row;
        }).collect(Collectors.toList());

        Programme prog = register.getProgramme();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", register.getId());
        response.put("programmeName", prog.getName());
        response.put("programmeId", prog.getId());
        response.put("weekStartDate", register.getWeekStartDate() != null ? register.getWeekStartDate().toString() : null);
        response.put("weekEndDate", register.getWeekEndDate() != null ? register.getWeekEndDate().toString() : null);
        response.put("month", register.getMonth());
        response.put("year", register.getYear());
        response.put("isVerified", register.getIsVerified());
        response.put("entries", entryRows);

        return ResponseEntity.ok(response);
    }

    // ─── Verify register ──────────────────────────────────────────────────────

    /**
     * POST /api/supervisor/registers/{registerId}/verify
     * Body: { "signatureData": "data:image/png;base64,..." }
     */
    @PostMapping("/registers/{registerId}/verify")
    public ResponseEntity<Map<String, Object>> verifyRegister(
            @PathVariable Long registerId,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserDetails principal) {

        Register register = registerRepository.findById(registerId).orElse(null);
        if (register == null) return ResponseEntity.notFound().build();

        if (Boolean.TRUE.equals(register.getIsVerified())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Register has already been verified."));
        }

        String signatureData = body.get("signatureData");
        if (signatureData == null || !signatureData.startsWith("data:image/png;base64,")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid or missing signatureData field."));
        }

        // Strip the data URL prefix and decode
        String base64 = signatureData.substring("data:image/png;base64,".length());
        byte[] pngBytes = Base64.getDecoder().decode(base64);

        User supervisor = resolveUser(principal);

        try {
            supervisorService.verifyRegister(register, supervisor, pngBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to save signature: " + e.getMessage()));
        }

        return ResponseEntity.ok(Map.of("message", "Register verified successfully."));
    }

    // ─── Internal helpers ─────────────────────────────────────────────────────

    /** Converts an on-disk path like uploads/signatures/... to a served URL. */
    private String pathToUrl(String filePath) {
        if (filePath == null) return null;
        // Normalise Windows backslashes and build a URL path
        return "/uploads/" + filePath.replace("\\", "/").replaceFirst("^uploads/", "");
    }
}
