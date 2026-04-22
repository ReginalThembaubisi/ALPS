package za.co.alps.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import za.co.alps.entity.Application;
import za.co.alps.entity.enums.ApplicationStatus;
import za.co.alps.entity.enums.ProgrammeType;
import za.co.alps.repository.ApplicationRepository;
import za.co.alps.service.FileStorageService;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationRepository applicationRepository;
    private final FileStorageService fileStorageService;

    public ApplicationController(ApplicationRepository applicationRepository, FileStorageService fileStorageService) {
        this.applicationRepository = applicationRepository;
        this.fileStorageService = fileStorageService;
    }

    @PostMapping("/submit")
    public ResponseEntity<String> submitApplication(
            @RequestParam("firstName") String firstName,
            @RequestParam("lastName") String lastName,
            @RequestParam("idNumber") String idNumber,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam("address") String address,
            @RequestParam("qualification") String qualification,
            @RequestParam("institution") String institution,
            @RequestParam("nqfLevel") String nqfLevel,
            @RequestParam("programmeType") String programmeType,
            @RequestParam("cv") MultipartFile cv,
            @RequestParam("transcript") MultipartFile transcript,
            @RequestParam("idDoc") MultipartFile idDoc,
            @RequestParam("signature") MultipartFile signature) {

        Application application = Application.builder()
                .firstName(firstName)
                .lastName(lastName)
                .idNumber(idNumber)
                .email(email)
                .phone(phone)
                .address(address)
                .qualification(qualification)
                .institution(institution)
                .nqfLevel(nqfLevel)
                .programmeType(ProgrammeType.valueOf(programmeType))
                .status(ApplicationStatus.PENDING)
                .build();

        application = applicationRepository.save(application);

        try {
            String cvPath = fileStorageService.storeFile(application.getId(), "cv_" + application.getId() + ".pdf", cv);
            String transcriptPath = fileStorageService.storeFile(application.getId(), "transcript_" + application.getId() + ".pdf", transcript);
            String idDocPath = fileStorageService.storeFile(application.getId(), "iddoc_" + application.getId() + ".pdf", idDoc);
            String signaturePath = fileStorageService.storeFile(application.getId(), "signature_" + application.getId() + ".png", signature);

            application.setCvPath(cvPath);
            application.setTranscriptPath(transcriptPath);
            application.setIdDocPath(idDocPath);
            application.setSignaturePath(signaturePath);

            applicationRepository.save(application);

            return ResponseEntity.ok("Your application has been submitted successfully. You will be notified via email.");
        } catch (IllegalArgumentException e) {
            applicationRepository.delete(application);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
