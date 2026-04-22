package za.co.alps.entity;

import jakarta.persistence.*;

import org.hibernate.annotations.CreationTimestamp;
import za.co.alps.entity.enums.ApplicationStatus;
import za.co.alps.entity.enums.ProgrammeType;

import java.time.LocalDateTime;

@Entity
@Table(name = "applications")
public class Application {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "id_number", nullable = false)
    private String idNumber;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String phone;
    
    private String address;
    private String qualification;
    private String institution;
    
    @Column(name = "nqf_level")
    private String nqfLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "programme_type", nullable = false)
    private ProgrammeType programmeType;

    @Column(name = "cv_path")
    private String cvPath;

    @Column(name = "transcript_path")
    private String transcriptPath;

    @Column(name = "id_doc_path")
    private String idDocPath;

    @Column(name = "signature_path")
    private String signaturePath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Application() {}

    public Application(Long id, String firstName, String lastName, String idNumber, String email, String phone, String address, String qualification, String institution, String nqfLevel, ProgrammeType programmeType, String cvPath, String transcriptPath, String idDocPath, String signaturePath, ApplicationStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.idNumber = idNumber;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.qualification = qualification;
        this.institution = institution;
        this.nqfLevel = nqfLevel;
        this.programmeType = programmeType;
        this.cvPath = cvPath;
        this.transcriptPath = transcriptPath;
        this.idDocPath = idDocPath;
        this.signaturePath = signaturePath;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }
    public String getInstitution() { return institution; }
    public void setInstitution(String institution) { this.institution = institution; }
    public String getNqfLevel() { return nqfLevel; }
    public void setNqfLevel(String nqfLevel) { this.nqfLevel = nqfLevel; }
    public ProgrammeType getProgrammeType() { return programmeType; }
    public void setProgrammeType(ProgrammeType programmeType) { this.programmeType = programmeType; }
    public String getCvPath() { return cvPath; }
    public void setCvPath(String cvPath) { this.cvPath = cvPath; }
    public String getTranscriptPath() { return transcriptPath; }
    public void setTranscriptPath(String transcriptPath) { this.transcriptPath = transcriptPath; }
    public String getIdDocPath() { return idDocPath; }
    public void setIdDocPath(String idDocPath) { this.idDocPath = idDocPath; }
    public String getSignaturePath() { return signaturePath; }
    public void setSignaturePath(String signaturePath) { this.signaturePath = signaturePath; }
    public ApplicationStatus getStatus() { return status; }
    public void setStatus(ApplicationStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static ApplicationBuilder builder() { return new ApplicationBuilder(); }
    public static class ApplicationBuilder {
        private Long id;
        private String firstName;
        private String lastName;
        private String idNumber;
        private String email;
        private String phone;
        private String address;
        private String qualification;
        private String institution;
        private String nqfLevel;
        private ProgrammeType programmeType;
        private String cvPath;
        private String transcriptPath;
        private String idDocPath;
        private String signaturePath;
        private ApplicationStatus status;
        private LocalDateTime createdAt;
        public ApplicationBuilder id(Long id) {
            this.id = id;
            return this;
        }
        public ApplicationBuilder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }
        public ApplicationBuilder lastName(String lastName) {
            this.lastName = lastName;
            return this;
        }
        public ApplicationBuilder idNumber(String idNumber) {
            this.idNumber = idNumber;
            return this;
        }
        public ApplicationBuilder email(String email) {
            this.email = email;
            return this;
        }
        public ApplicationBuilder phone(String phone) {
            this.phone = phone;
            return this;
        }
        public ApplicationBuilder address(String address) {
            this.address = address;
            return this;
        }
        public ApplicationBuilder qualification(String qualification) {
            this.qualification = qualification;
            return this;
        }
        public ApplicationBuilder institution(String institution) {
            this.institution = institution;
            return this;
        }
        public ApplicationBuilder nqfLevel(String nqfLevel) {
            this.nqfLevel = nqfLevel;
            return this;
        }
        public ApplicationBuilder programmeType(ProgrammeType programmeType) {
            this.programmeType = programmeType;
            return this;
        }
        public ApplicationBuilder cvPath(String cvPath) {
            this.cvPath = cvPath;
            return this;
        }
        public ApplicationBuilder transcriptPath(String transcriptPath) {
            this.transcriptPath = transcriptPath;
            return this;
        }
        public ApplicationBuilder idDocPath(String idDocPath) {
            this.idDocPath = idDocPath;
            return this;
        }
        public ApplicationBuilder signaturePath(String signaturePath) {
            this.signaturePath = signaturePath;
            return this;
        }
        public ApplicationBuilder status(ApplicationStatus status) {
            this.status = status;
            return this;
        }
        public ApplicationBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }
        public Application build() {
            return new Application(id, firstName, lastName, idNumber, email, phone, address, qualification, institution, nqfLevel, programmeType, cvPath, transcriptPath, idDocPath, signaturePath, status, createdAt);
        }
    }
}
