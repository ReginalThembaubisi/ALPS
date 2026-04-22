package za.co.alps.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import za.co.alps.entity.*;
import za.co.alps.entity.enums.AttendanceStatus;
import za.co.alps.repository.*;
import za.co.alps.service.EmailService;
import za.co.alps.service.PdfService;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class RegisterController {

    private final ProgrammeRepository         programmeRepository;
    private final RegisterRepository           registerRepository;
    private final RegisterEntryRepository      registerEntryRepository;
    private final ProgrammeLearnerRepository   programmeLearnerRepository;
    private final UserRepository               userRepository;
    private final PdfService                   pdfService;
    private final EmailService                 emailService;
    private final RegisterSendLogRepository    sendLogRepository;

    public RegisterController(ProgrammeRepository programmeRepository,
                               RegisterRepository registerRepository,
                               RegisterEntryRepository registerEntryRepository,
                               ProgrammeLearnerRepository programmeLearnerRepository,
                               UserRepository userRepository,
                               PdfService pdfService,
                               EmailService emailService,
                               RegisterSendLogRepository sendLogRepository) {
        this.programmeRepository     = programmeRepository;
        this.registerRepository      = registerRepository;
        this.registerEntryRepository = registerEntryRepository;
        this.programmeLearnerRepository = programmeLearnerRepository;
        this.userRepository          = userRepository;
        this.pdfService              = pdfService;
        this.emailService            = emailService;
        this.sendLogRepository       = sendLogRepository;
    }

    // ─── GET all registers for a programme ───────────────────────────────────

    @GetMapping("/programmes/{programmeId}/registers")
    public ResponseEntity<List<Map<String, Object>>> getRegisters(
            @PathVariable Long programmeId) {

        Programme programme = programmeRepository.findById(programmeId).orElse(null);
        if (programme == null) return ResponseEntity.notFound().build();

        List<Register> registers = registerRepository.findByProgramme(programme);

        List<Map<String, Object>> result = registers.stream().map(r -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", r.getId());
            m.put("weekStartDate", r.getWeekStartDate() != null ? r.getWeekStartDate().toString() : null);
            m.put("weekEndDate",   r.getWeekEndDate()   != null ? r.getWeekEndDate().toString()   : null);
            m.put("month", r.getMonth());
            m.put("year",  r.getYear());
            m.put("isVerified", r.getIsVerified());
            m.put("verifiedDate", r.getVerifiedDate() != null ? r.getVerifiedDate().toString() : null);
            m.put("verifiedBy", r.getVerifiedBy() != null
                    ? r.getVerifiedBy().getFirstName() + " " + r.getVerifiedBy().getLastName() : null);
            long entryCount = registerEntryRepository.findByRegister(r).size();
            m.put("entryCount", entryCount);
            return m;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    // ─── POST create new weekly register ─────────────────────────────────────

    /**
     * Body:
     * {
     *   "month": 4, "year": 2025,
     *   "monday": "2025-04-07", "tuesday": "2025-04-08",
     *   "wednesday": "2025-04-09", "thursday": "2025-04-10", "friday": "2025-04-11"
     * }
     */
    @PostMapping("/programmes/{programmeId}/registers")
    public ResponseEntity<Map<String, Object>> createRegister(
            @PathVariable Long programmeId,
            @RequestBody Map<String, Object> body) {

        Programme programme = programmeRepository.findById(programmeId).orElse(null);
        if (programme == null) return ResponseEntity.notFound().build();

        Integer month = asInt(body.get("month"));
        Integer year  = asInt(body.get("year"));
        LocalDate monday    = parseDate(body.get("monday"));
        LocalDate friday    = parseDate(body.get("friday"));

        Register register = new Register();
        register.setProgramme(programme);
        register.setMonth(month);
        register.setYear(year);
        register.setWeekStartDate(monday);
        register.setWeekEndDate(friday);
        register.setIsVerified(false);
        register = registerRepository.save(register);

        // Auto-create entries for all current learners in the programme
        List<ProgrammeLearner> learners = programmeLearnerRepository.findByProgramme(programme);
        for (ProgrammeLearner pl : learners) {
            RegisterEntry entry = new RegisterEntry();
            entry.setRegister(register);
            entry.setLearner(pl.getUser());
            registerEntryRepository.save(entry);
        }

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("id", register.getId());
        resp.put("message", "Register created with " + learners.size() + " learner entries.");
        return ResponseEntity.ok(resp);
    }

    // ─── PUT update register dates/month ─────────────────────────────────────

    @PutMapping("/registers/{registerId}")
    public ResponseEntity<Map<String, Object>> updateRegister(
            @PathVariable Long registerId,
            @RequestBody Map<String, Object> body) {

        Register register = registerRepository.findById(registerId).orElse(null);
        if (register == null) return ResponseEntity.notFound().build();

        if (body.containsKey("month"))         register.setMonth(asInt(body.get("month")));
        if (body.containsKey("year"))          register.setYear(asInt(body.get("year")));
        if (body.containsKey("weekStartDate")) register.setWeekStartDate(parseDate(body.get("weekStartDate")));
        if (body.containsKey("weekEndDate"))   register.setWeekEndDate(parseDate(body.get("weekEndDate")));

        registerRepository.save(register);
        return ResponseEntity.ok(Map.of("message", "Register updated."));
    }

    // ─── GET register with all entries ───────────────────────────────────────

    @GetMapping("/registers/{registerId}")
    public ResponseEntity<Map<String, Object>> getRegisterDetail(
            @PathVariable Long registerId) {

        Register register = registerRepository.findById(registerId).orElse(null);
        if (register == null) return ResponseEntity.notFound().build();

        List<RegisterEntry> entries = registerEntryRepository.findByRegister(register);
        List<Map<String, Object>> entryRows = entries.stream().map(this::entryToMap).collect(Collectors.toList());

        Programme prog = register.getProgramme();
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("id", register.getId());
        resp.put("programmeId",   prog.getId());
        resp.put("programmeName", prog.getName());
        resp.put("companyName",   prog.getCompanyName());
        resp.put("contractNo",    prog.getContractNo());
        resp.put("weekStartDate", register.getWeekStartDate() != null ? register.getWeekStartDate().toString() : null);
        resp.put("weekEndDate",   register.getWeekEndDate()   != null ? register.getWeekEndDate().toString()   : null);
        resp.put("month",  register.getMonth());
        resp.put("year",   register.getYear());
        resp.put("isVerified",   register.getIsVerified());
        resp.put("verifiedDate", register.getVerifiedDate() != null ? register.getVerifiedDate().toString() : null);
        resp.put("verifiedBy",   register.getVerifiedBy() != null
                ? register.getVerifiedBy().getFirstName() + " " + register.getVerifiedBy().getLastName() : null);
        resp.put("supervisorSigUrl", pathToUrl(register.getSupervisorSignaturePath()));
        resp.put("entries", entryRows);

        // Send log
        List<Map<String, Object>> sendLogs = sendLogRepository
                .findByRegisterOrderBySentAtDesc(register)
                .stream().map(sl -> {
                    Map<String, Object> lm = new LinkedHashMap<>();
                    lm.put("sentAt",        sl.getSentAt() != null ? sl.getSentAt().toString() : null);
                    lm.put("recipientEmail", sl.getRecipientEmail());
                    lm.put("sentBy",        sl.getSentBy() != null
                            ? sl.getSentBy().getFirstName() + " " + sl.getSentBy().getLastName() : "System");
                    return lm;
                }).collect(Collectors.toList());
        resp.put("sendLogs", sendLogs);

        return ResponseEntity.ok(resp);
    }

    // ─── POST send register PDF by email ──────────────────────────────────────

    @PostMapping("/registers/{registerId}/send")
    public ResponseEntity<Map<String, Object>> sendRegisterPdf(
            @PathVariable Long registerId,
            @RequestBody Map<String, Object> body) {

        Register register = registerRepository.findById(registerId).orElse(null);
        if (register == null) return ResponseEntity.notFound().build();

        String recipientEmail = body.getOrDefault("email", "").toString().trim();
        if (recipientEmail.isBlank() || !recipientEmail.contains("@")) {
            return ResponseEntity.badRequest().body(Map.of("error", "A valid recipient email is required."));
        }

        try {
            emailService.sendRegisterToICT(register, recipientEmail);

            // Persist send log — identify admin from Spring Security principal
            RegisterSendLog log = new RegisterSendLog();
            log.setRegister(register);
            log.setRecipientEmail(recipientEmail);
            String principalName = SecurityContextHolder.getContext().getAuthentication().getName();
            userRepository.findByEmail(principalName).ifPresent(log::setSentBy);
            sendLogRepository.save(log);

            return ResponseEntity.ok(Map.of("message",
                    "Register PDF emailed successfully to " + recipientEmail));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to send: " + e.getMessage()));
        }
    }

    // ─── GET register as PDF download ─────────────────────────────────────────

    @GetMapping("/registers/{registerId}/pdf")
    public ResponseEntity<byte[]> downloadRegisterPdf(@PathVariable Long registerId) {
        Register register = registerRepository.findById(registerId).orElse(null);
        if (register == null) return ResponseEntity.notFound().build();

        try {
            byte[] pdfBytes = pdfService.generateRegisterPdf(register);

            String filename = "register_" + registerId + "_"
                    + (register.getMonth() != null ? register.getMonth() : "NA") + "_"
                    + (register.getYear()  != null ? register.getYear()  : "NA") + ".pdf";

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .body(pdfBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private Map<String, Object> entryToMap(RegisterEntry e) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id",           e.getId());
        m.put("learnerId",    e.getLearner().getId());
        m.put("learnerName",  e.getLearner().getFirstName() + " " + e.getLearner().getLastName());
        m.put("learnerEmail", e.getLearner().getEmail());
        m.put("mondayStatus",    statusName(e.getMondayStatus()));
        m.put("tuesdayStatus",   statusName(e.getTuesdayStatus()));
        m.put("wednesdayStatus", statusName(e.getWednesdayStatus()));
        m.put("thursdayStatus",  statusName(e.getThursdayStatus()));
        m.put("fridayStatus",    statusName(e.getFridayStatus()));
        m.put("mondaySigUrl",    pathToUrl(e.getMondaySignaturePath()));
        m.put("tuesdaySigUrl",   pathToUrl(e.getTuesdaySignaturePath()));
        m.put("wednesdaySigUrl", pathToUrl(e.getWednesdaySignaturePath()));
        m.put("thursdaySigUrl",  pathToUrl(e.getThursdaySignaturePath()));
        m.put("fridaySigUrl",    pathToUrl(e.getFridaySignaturePath()));
        m.put("totalDaysAttended", e.getTotalDaysAttended());
        m.put("totalDaysAbsent",   e.getTotalDaysAbsent());
        m.put("stipendToReceive",  e.getStipendToReceive());
        return m;
    }

    private String statusName(AttendanceStatus s) { return s != null ? s.name() : null; }
    private String pathToUrl(String p) {
        if (p == null) return null;
        return "/uploads/" + p.replace("\\", "/").replaceFirst("^uploads/", "");
    }
    private Integer asInt(Object v) {
        if (v == null) return null;
        if (v instanceof Integer i) return i;
        if (v instanceof Number n) return n.intValue();
        try { return Integer.parseInt(v.toString()); } catch (Exception e) { return null; }
    }
    private LocalDate parseDate(Object v) {
        if (v == null) return null;
        try { return LocalDate.parse(v.toString()); } catch (Exception e) { return null; }
    }
}
