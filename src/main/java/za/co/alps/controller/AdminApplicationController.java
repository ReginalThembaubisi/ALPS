package za.co.alps.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import za.co.alps.entity.Application;
import za.co.alps.entity.enums.ApplicationStatus;
import za.co.alps.repository.ApplicationRepository;
import za.co.alps.service.EmailService;

import java.util.Optional;

@RestController
@RequestMapping("/api/admin/applications")
public class AdminApplicationController {

    private final ApplicationRepository applicationRepository;
    private final EmailService emailService;

    public AdminApplicationController(ApplicationRepository applicationRepository, EmailService emailService) {
        this.applicationRepository = applicationRepository;
        this.emailService = emailService;
    }

    @GetMapping
    public ResponseEntity<Page<Application>> getApplications(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());

        if (status != null && !status.isEmpty() && !status.equals("ALL")) {
            ApplicationStatus appStatus = ApplicationStatus.valueOf(status);
            return ResponseEntity.ok(applicationRepository.findByStatus(appStatus, pageRequest));
        }

        return ResponseEntity.ok(applicationRepository.findAll(pageRequest));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Application> getApplication(@PathVariable Long id) {
        Optional<Application> app = applicationRepository.findById(id);
        return app.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<String> approveApplication(@PathVariable Long id) {
        Optional<Application> appOpt = applicationRepository.findById(id);
        if (appOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Application app = appOpt.get();
        app.setStatus(ApplicationStatus.APPROVED);
        applicationRepository.save(app);
        
        try {
            emailService.sendApprovalEmail(app);
        } catch (Exception e) {
            System.err.println("Failed to send approval email: " + e.getMessage());
        }

        return ResponseEntity.ok("Application approved successfully.");
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<String> rejectApplication(@PathVariable Long id) {
        Optional<Application> appOpt = applicationRepository.findById(id);
        if (appOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Application app = appOpt.get();
        app.setStatus(ApplicationStatus.REJECTED);
        applicationRepository.save(app);
        
        try {
            emailService.sendRejectionEmail(app);
        } catch (Exception e) {
            System.err.println("Failed to send rejection email: " + e.getMessage());
        }

        return ResponseEntity.ok("Application rejected successfully.");
    }
}
