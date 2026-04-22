package za.co.alps.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import za.co.alps.entity.*;
import za.co.alps.entity.enums.AttendanceStatus;
import za.co.alps.repository.*;
import za.co.alps.service.InternService;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/intern")
public class InternController {

    private final InternService internService;
    private final UserRepository userRepository;
    private final RegisterRepository registerRepository;

    public InternController(InternService internService,
                            UserRepository userRepository,
                            RegisterRepository registerRepository) {
        this.internService = internService;
        this.userRepository = userRepository;
        this.registerRepository = registerRepository;
    }

    // ─── Helper ──────────────────────────────────────────────────────────────

    private User resolveUser(UserDetails principal) {
        return userRepository.findByEmail(principal.getUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }

    // ─── Dashboard ───────────────────────────────────────────────────────────

    /**
     * GET /api/intern/dashboard
     * Returns programmes, their registers, and the intern's own entry per register.
     */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard(
            @AuthenticationPrincipal UserDetails principal) {

        User intern = resolveUser(principal);
        List<Programme> programmes = internService.getProgrammesForIntern(intern);

        List<Map<String, Object>> programmeData = new ArrayList<>();

        for (Programme prog : programmes) {
            List<Register> registers = internService.getRegistersForProgramme(prog);

            List<Map<String, Object>> registerRows = new ArrayList<>();
            for (Register reg : registers) {
                Optional<RegisterEntry> entryOpt = internService.getEntryForIntern(reg, intern);
                if (entryOpt.isEmpty()) continue;
                RegisterEntry entry = entryOpt.get();

                // Build per-day signing status
                List<Map<String, Object>> days = buildDayList(reg, entry);
                boolean hasUnsigned = days.stream().anyMatch(d -> (Boolean) d.get("needsSignature"));

                Map<String, Object> regMap = new LinkedHashMap<>();
                regMap.put("id", reg.getId());
                regMap.put("weekStartDate", reg.getWeekStartDate() != null ? reg.getWeekStartDate().toString() : null);
                regMap.put("weekEndDate", reg.getWeekEndDate() != null ? reg.getWeekEndDate().toString() : null);
                regMap.put("month", reg.getMonth());
                regMap.put("year", reg.getYear());
                regMap.put("isVerified", reg.getIsVerified());
                regMap.put("hasUnsigned", hasUnsigned);
                regMap.put("days", days);
                registerRows.add(regMap);
            }

            Map<String, Object> pm = new LinkedHashMap<>();
            pm.put("id", prog.getId());
            pm.put("name", prog.getName());
            pm.put("registers", registerRows);
            programmeData.add(pm);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("internName", intern.getFirstName() + " " + intern.getLastName());
        response.put("internEmail", intern.getEmail());
        response.put("programmes", programmeData);
        return ResponseEntity.ok(response);
    }

    // ─── Register detail for signing ─────────────────────────────────────────

    /**
     * GET /api/intern/registers/{registerId}
     * Returns only this intern's row — used by the sign page.
     */
    @GetMapping("/registers/{registerId}")
    public ResponseEntity<Map<String, Object>> getRegisterForSigning(
            @PathVariable Long registerId,
            @AuthenticationPrincipal UserDetails principal) {

        Register register = registerRepository.findById(registerId).orElse(null);
        if (register == null) return ResponseEntity.notFound().build();

        User intern = resolveUser(principal);
        Optional<RegisterEntry> entryOpt = internService.getEntryForIntern(register, intern);
        if (entryOpt.isEmpty()) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", "You are not enrolled in this register."));
        }

        RegisterEntry entry = entryOpt.get();
        List<Map<String, Object>> days = buildDayList(register, entry);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("registerId", register.getId());
        response.put("programmeName", register.getProgramme().getName());
        response.put("weekStartDate", register.getWeekStartDate() != null ? register.getWeekStartDate().toString() : null);
        response.put("weekEndDate", register.getWeekEndDate() != null ? register.getWeekEndDate().toString() : null);
        response.put("month", register.getMonth());
        response.put("year", register.getYear());
        response.put("isVerified", register.getIsVerified());
        response.put("internName", intern.getFirstName() + " " + intern.getLastName());
        response.put("days", days);
        return ResponseEntity.ok(response);
    }

    // ─── Sign ─────────────────────────────────────────────────────────────────

    /**
     * POST /api/intern/registers/{registerId}/sign
     * Body: { "signatures": { "monday": "data:image/png;base64,...", "wednesday": "..." } }
     */
    @PostMapping("/registers/{registerId}/sign")
    public ResponseEntity<Map<String, Object>> signRegister(
            @PathVariable Long registerId,
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal UserDetails principal) {

        Register register = registerRepository.findById(registerId).orElse(null);
        if (register == null) return ResponseEntity.notFound().build();

        if (Boolean.TRUE.equals(register.getIsVerified())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "This register has already been verified by the supervisor and cannot be modified."));
        }

        User intern = resolveUser(principal);

        @SuppressWarnings("unchecked")
        Map<String, String> rawSigs = (Map<String, String>) body.get("signatures");
        if (rawSigs == null || rawSigs.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "No signatures provided."));
        }

        // Decode each base64 PNG
        Map<String, byte[]> decoded = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : rawSigs.entrySet()) {
            String data = e.getValue();
            if (data == null || !data.startsWith("data:image/png;base64,")) continue;
            try {
                decoded.put(e.getKey(), Base64.getDecoder().decode(
                        data.substring("data:image/png;base64,".length())));
            } catch (IllegalArgumentException ex) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Invalid base64 for day: " + e.getKey()));
            }
        }

        try {
            internService.saveSignatures(register, intern, decoded);
        } catch (Exception ex) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to save signatures: " + ex.getMessage()));
        }

        return ResponseEntity.ok(Map.of("message", "Signatures saved successfully."));
    }

    // ─── Internal helpers ─────────────────────────────────────────────────────

    private List<Map<String, Object>> buildDayList(Register reg, RegisterEntry entry) {
        List<Map<String, Object>> days = new ArrayList<>();

        String[] dayNames  = {"monday", "tuesday", "wednesday", "thursday", "friday"};
        AttendanceStatus[] statuses = {
            entry.getMondayStatus(), entry.getTuesdayStatus(), entry.getWednesdayStatus(),
            entry.getThursdayStatus(), entry.getFridayStatus()
        };
        String[] sigPaths = {
            entry.getMondaySignaturePath(), entry.getTuesdaySignaturePath(),
            entry.getWednesdaySignaturePath(), entry.getThursdaySignaturePath(),
            entry.getFridaySignaturePath()
        };

        // Build date labels per day from weekStartDate
        java.time.LocalDate startDate = reg.getWeekStartDate();

        for (int i = 0; i < 5; i++) {
            AttendanceStatus status = statuses[i];
            String sigPath = sigPaths[i];
            boolean needsSignature = (status == AttendanceStatus.P) && (sigPath == null);

            Map<String, Object> dayMap = new LinkedHashMap<>();
            dayMap.put("day", dayNames[i]);
            dayMap.put("date", startDate != null ? startDate.plusDays(i).toString() : null);
            dayMap.put("status", status != null ? status.name() : null);
            dayMap.put("hasSigned", sigPath != null);
            dayMap.put("needsSignature", needsSignature);
            dayMap.put("sigUrl", sigPath != null ? pathToUrl(sigPath) : null);
            days.add(dayMap);
        }
        return days;
    }

    private String pathToUrl(String filePath) {
        if (filePath == null) return null;
        return "/uploads/" + filePath.replace("\\", "/").replaceFirst("^uploads/", "");
    }
}
