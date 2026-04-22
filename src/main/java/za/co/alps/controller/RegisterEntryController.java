package za.co.alps.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import za.co.alps.entity.*;
import za.co.alps.entity.enums.AttendanceStatus;
import za.co.alps.repository.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/admin/registers")
public class RegisterEntryController {

    private final RegisterRepository registerRepository;
    private final RegisterEntryRepository registerEntryRepository;
    private final UserRepository userRepository;
    private final ProgrammeLearnerRepository programmeLearnerRepository;

    public RegisterEntryController(RegisterRepository registerRepository,
                                    RegisterEntryRepository registerEntryRepository,
                                    UserRepository userRepository,
                                    ProgrammeLearnerRepository programmeLearnerRepository) {
        this.registerRepository = registerRepository;
        this.registerEntryRepository = registerEntryRepository;
        this.userRepository = userRepository;
        this.programmeLearnerRepository = programmeLearnerRepository;
    }

    /**
     * POST /api/admin/registers/{registerId}/entries
     * Creates or updates learner entries in bulk.
     *
     * Body: { "entries": [
     *   { "learnerId": 5, "mondayStatus": "P", "tuesdayStatus": "A", ... }
     * ]}
     */
    @PostMapping("/{registerId}/entries")
    public ResponseEntity<Map<String, Object>> upsertEntries(
            @PathVariable Long registerId,
            @RequestBody Map<String, Object> body) {

        Register register = registerRepository.findById(registerId).orElse(null);
        if (register == null) return ResponseEntity.notFound().build();

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> entries = (List<Map<String, Object>>) body.get("entries");
        if (entries == null) return ResponseEntity.badRequest().body(Map.of("error", "Missing entries array."));

        int saved = 0;
        for (Map<String, Object> row : entries) {
            Long learnerId = asLong(row.get("learnerId"));
            if (learnerId == null) continue;

            User learner = userRepository.findById(learnerId).orElse(null);
            if (learner == null) continue;

            // Upsert — find existing or create new
            RegisterEntry entry = registerEntryRepository
                    .findByRegisterAndLearner(register, learner)
                    .orElseGet(() -> {
                        RegisterEntry e = new RegisterEntry();
                        e.setRegister(register);
                        e.setLearner(learner);
                        return e;
                    });

            entry.setMondayStatus(parseStatus(row.get("mondayStatus")));
            entry.setTuesdayStatus(parseStatus(row.get("tuesdayStatus")));
            entry.setWednesdayStatus(parseStatus(row.get("wednesdayStatus")));
            entry.setThursdayStatus(parseStatus(row.get("thursdayStatus")));
            entry.setFridayStatus(parseStatus(row.get("fridayStatus")));

            // Recalculate totals
            int present = 0, absent = 0;
            AttendanceStatus[] statuses = {
                entry.getMondayStatus(), entry.getTuesdayStatus(), entry.getWednesdayStatus(),
                entry.getThursdayStatus(), entry.getFridayStatus()
            };
            for (AttendanceStatus s : statuses) {
                if (s == AttendanceStatus.P) present++;
                else if (s == AttendanceStatus.A) absent++;
            }
            entry.setTotalDaysAttended(present);
            entry.setTotalDaysAbsent(absent);

            // Stipend calculation — copy to effectively-final variable for lambda capture
            final int presentDays = present;
            programmeLearnerRepository.findByProgrammeAndUser(register.getProgramme(), learner)
                    .ifPresent(pl -> {
                        if (pl.getStipendAmount() != null) {
                            BigDecimal daily = pl.getStipendAmount().divide(BigDecimal.valueOf(5), 2, java.math.RoundingMode.HALF_UP);
                            entry.setStipendToReceive(daily.multiply(BigDecimal.valueOf(presentDays)));
                        }
                    });

            registerEntryRepository.save(entry);
            saved++;
        }

        return ResponseEntity.ok(Map.of("message", "Saved " + saved + " entries."));
    }

    /**
     * DELETE /api/admin/registers/{registerId}/entries/{entryId}
     * Removes a learner row from a register.
     */
    @DeleteMapping("/{registerId}/entries/{entryId}")
    public ResponseEntity<Map<String, Object>> deleteEntry(
            @PathVariable Long registerId,
            @PathVariable Long entryId) {

        Register register = registerRepository.findById(registerId).orElse(null);
        if (register == null) return ResponseEntity.notFound().build();

        RegisterEntry entry = registerEntryRepository.findById(entryId).orElse(null);
        if (entry == null || !entry.getRegister().getId().equals(registerId))
            return ResponseEntity.notFound().build();

        registerEntryRepository.delete(entry);
        return ResponseEntity.ok(Map.of("message", "Entry removed."));
    }

    /**
     * POST /api/admin/registers/{registerId}/entries/add-learner
     * Adds a learner (by userId) into an existing register.
     * Body: { "learnerId": 7 }
     */
    @PostMapping("/{registerId}/entries/add-learner")
    public ResponseEntity<Map<String, Object>> addLearner(
            @PathVariable Long registerId,
            @RequestBody Map<String, Object> body) {

        Register register = registerRepository.findById(registerId).orElse(null);
        if (register == null) return ResponseEntity.notFound().build();

        Long learnerId = asLong(body.get("learnerId"));
        if (learnerId == null) return ResponseEntity.badRequest().body(Map.of("error", "Missing learnerId."));

        User learner = userRepository.findById(learnerId).orElse(null);
        if (learner == null) return ResponseEntity.notFound().build();

        // Check no duplicate
        if (registerEntryRepository.findByRegisterAndLearner(register, learner).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Learner already has an entry in this register."));
        }

        RegisterEntry entry = new RegisterEntry();
        entry.setRegister(register);
        entry.setLearner(learner);
        registerEntryRepository.save(entry);

        return ResponseEntity.ok(Map.of("message", "Learner added.", "entryId", entry.getId()));
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private AttendanceStatus parseStatus(Object v) {
        if (v == null || v.toString().isBlank() || v.toString().equals("null")) return null;
        try { return AttendanceStatus.valueOf(v.toString().trim()); } catch (Exception e) { return null; }
    }

    private Long asLong(Object v) {
        if (v == null) return null;
        if (v instanceof Long l) return l;
        if (v instanceof Number n) return n.longValue();
        try { return Long.parseLong(v.toString()); } catch (Exception e) { return null; }
    }
}
