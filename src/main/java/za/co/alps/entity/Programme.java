package za.co.alps.entity;

import jakarta.persistence.*;

import org.hibernate.annotations.CreationTimestamp;
import za.co.alps.entity.enums.ProgrammeStatus;
import za.co.alps.entity.enums.ProgrammeType;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "programmes")
public class Programme {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProgrammeType type;

    @Column(name = "company_name")
    private String companyName;

    @Column(name = "host_employer")
    private String hostEmployer;

    @Column(name = "contract_no")
    private String contractNo;
    
    @Column(name = "training_provider")
    private String trainingProvider;

    @Column(name = "qualification_id")
    private String qualificationId;

    @Column(name = "qualification_title")
    private String qualificationTitle;

    @Column(name = "nqf_level")
    private String nqfLevel;

    @Column(name = "programme_description", columnDefinition = "TEXT")
    private String programmeDescription;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "total_learners_approved")
    private Integer totalLearnersApproved;

    @Column(name = "number_of_terminations")
    private Integer numberOfTerminations;

    @Column(name = "current_learners")
    private Integer currentLearners;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProgrammeStatus status;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Programme() {}

    public Programme(Long id, String name, ProgrammeType type, String companyName, String hostEmployer, String contractNo, String trainingProvider, String qualificationId, String qualificationTitle, String nqfLevel, String programmeDescription, LocalDate startDate, LocalDate endDate, Integer totalLearnersApproved, Integer numberOfTerminations, Integer currentLearners, ProgrammeStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.companyName = companyName;
        this.hostEmployer = hostEmployer;
        this.contractNo = contractNo;
        this.trainingProvider = trainingProvider;
        this.qualificationId = qualificationId;
        this.qualificationTitle = qualificationTitle;
        this.nqfLevel = nqfLevel;
        this.programmeDescription = programmeDescription;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalLearnersApproved = totalLearnersApproved;
        this.numberOfTerminations = numberOfTerminations;
        this.currentLearners = currentLearners;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public ProgrammeType getType() { return type; }
    public void setType(ProgrammeType type) { this.type = type; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getHostEmployer() { return hostEmployer; }
    public void setHostEmployer(String hostEmployer) { this.hostEmployer = hostEmployer; }
    public String getContractNo() { return contractNo; }
    public void setContractNo(String contractNo) { this.contractNo = contractNo; }
    public String getTrainingProvider() { return trainingProvider; }
    public void setTrainingProvider(String trainingProvider) { this.trainingProvider = trainingProvider; }
    public String getQualificationId() { return qualificationId; }
    public void setQualificationId(String qualificationId) { this.qualificationId = qualificationId; }
    public String getQualificationTitle() { return qualificationTitle; }
    public void setQualificationTitle(String qualificationTitle) { this.qualificationTitle = qualificationTitle; }
    public String getNqfLevel() { return nqfLevel; }
    public void setNqfLevel(String nqfLevel) { this.nqfLevel = nqfLevel; }
    public String getProgrammeDescription() { return programmeDescription; }
    public void setProgrammeDescription(String programmeDescription) { this.programmeDescription = programmeDescription; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public Integer getTotalLearnersApproved() { return totalLearnersApproved; }
    public void setTotalLearnersApproved(Integer totalLearnersApproved) { this.totalLearnersApproved = totalLearnersApproved; }
    public Integer getNumberOfTerminations() { return numberOfTerminations; }
    public void setNumberOfTerminations(Integer numberOfTerminations) { this.numberOfTerminations = numberOfTerminations; }
    public Integer getCurrentLearners() { return currentLearners; }
    public void setCurrentLearners(Integer currentLearners) { this.currentLearners = currentLearners; }
    public ProgrammeStatus getStatus() { return status; }
    public void setStatus(ProgrammeStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static ProgrammeBuilder builder() { return new ProgrammeBuilder(); }
    public static class ProgrammeBuilder {
        private Long id;
        private String name;
        private ProgrammeType type;
        private String companyName;
        private String hostEmployer;
        private String contractNo;
        private String trainingProvider;
        private String qualificationId;
        private String qualificationTitle;
        private String nqfLevel;
        private String programmeDescription;
        private LocalDate startDate;
        private LocalDate endDate;
        private Integer totalLearnersApproved;
        private Integer numberOfTerminations;
        private Integer currentLearners;
        private ProgrammeStatus status;
        private LocalDateTime createdAt;
        public ProgrammeBuilder id(Long id) {
            this.id = id;
            return this;
        }
        public ProgrammeBuilder name(String name) {
            this.name = name;
            return this;
        }
        public ProgrammeBuilder type(ProgrammeType type) {
            this.type = type;
            return this;
        }
        public ProgrammeBuilder companyName(String companyName) {
            this.companyName = companyName;
            return this;
        }
        public ProgrammeBuilder hostEmployer(String hostEmployer) {
            this.hostEmployer = hostEmployer;
            return this;
        }
        public ProgrammeBuilder contractNo(String contractNo) {
            this.contractNo = contractNo;
            return this;
        }
        public ProgrammeBuilder trainingProvider(String trainingProvider) {
            this.trainingProvider = trainingProvider;
            return this;
        }
        public ProgrammeBuilder qualificationId(String qualificationId) {
            this.qualificationId = qualificationId;
            return this;
        }
        public ProgrammeBuilder qualificationTitle(String qualificationTitle) {
            this.qualificationTitle = qualificationTitle;
            return this;
        }
        public ProgrammeBuilder nqfLevel(String nqfLevel) {
            this.nqfLevel = nqfLevel;
            return this;
        }
        public ProgrammeBuilder programmeDescription(String programmeDescription) {
            this.programmeDescription = programmeDescription;
            return this;
        }
        public ProgrammeBuilder startDate(LocalDate startDate) {
            this.startDate = startDate;
            return this;
        }
        public ProgrammeBuilder endDate(LocalDate endDate) {
            this.endDate = endDate;
            return this;
        }
        public ProgrammeBuilder totalLearnersApproved(Integer totalLearnersApproved) {
            this.totalLearnersApproved = totalLearnersApproved;
            return this;
        }
        public ProgrammeBuilder numberOfTerminations(Integer numberOfTerminations) {
            this.numberOfTerminations = numberOfTerminations;
            return this;
        }
        public ProgrammeBuilder currentLearners(Integer currentLearners) {
            this.currentLearners = currentLearners;
            return this;
        }
        public ProgrammeBuilder status(ProgrammeStatus status) {
            this.status = status;
            return this;
        }
        public ProgrammeBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }
        public Programme build() {
            return new Programme(id, name, type, companyName, hostEmployer, contractNo, trainingProvider, qualificationId, qualificationTitle, nqfLevel, programmeDescription, startDate, endDate, totalLearnersApproved, numberOfTerminations, currentLearners, status, createdAt);
        }
    }
}
