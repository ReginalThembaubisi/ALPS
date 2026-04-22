package za.co.alps.entity;

import jakarta.persistence.*;


import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "registers")
public class Register {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "programme_id", nullable = false)
    private Programme programme;

    @Column(name = "week_start_date")
    private LocalDate weekStartDate;

    @Column(name = "week_end_date")
    private LocalDate weekEndDate;

    @Column(nullable = false)
    private Integer month;

    @Column(nullable = false)
    private Integer year;

    @Column(name = "is_verified")
    private Boolean isVerified;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by")
    private User verifiedBy;

    @Column(name = "verified_date")
    private LocalDateTime verifiedDate;

    @Column(name = "supervisor_signature_path")
    private String supervisorSignaturePath;

    public Register() {}

    public Register(Long id, Programme programme, LocalDate weekStartDate, LocalDate weekEndDate, Integer month, Integer year, Boolean isVerified, User verifiedBy, LocalDateTime verifiedDate, String supervisorSignaturePath) {
        this.id = id;
        this.programme = programme;
        this.weekStartDate = weekStartDate;
        this.weekEndDate = weekEndDate;
        this.month = month;
        this.year = year;
        this.isVerified = isVerified;
        this.verifiedBy = verifiedBy;
        this.verifiedDate = verifiedDate;
        this.supervisorSignaturePath = supervisorSignaturePath;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Programme getProgramme() { return programme; }
    public void setProgramme(Programme programme) { this.programme = programme; }
    public LocalDate getWeekStartDate() { return weekStartDate; }
    public void setWeekStartDate(LocalDate weekStartDate) { this.weekStartDate = weekStartDate; }
    public LocalDate getWeekEndDate() { return weekEndDate; }
    public void setWeekEndDate(LocalDate weekEndDate) { this.weekEndDate = weekEndDate; }
    public Integer getMonth() { return month; }
    public void setMonth(Integer month) { this.month = month; }
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    public Boolean getIsVerified() { return isVerified; }
    public void setIsVerified(Boolean isVerified) { this.isVerified = isVerified; }
    public User getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(User verifiedBy) { this.verifiedBy = verifiedBy; }
    public LocalDateTime getVerifiedDate() { return verifiedDate; }
    public void setVerifiedDate(LocalDateTime verifiedDate) { this.verifiedDate = verifiedDate; }
    public String getSupervisorSignaturePath() { return supervisorSignaturePath; }
    public void setSupervisorSignaturePath(String supervisorSignaturePath) { this.supervisorSignaturePath = supervisorSignaturePath; }

    public static RegisterBuilder builder() { return new RegisterBuilder(); }
    public static class RegisterBuilder {
        private Long id;
        private Programme programme;
        private LocalDate weekStartDate;
        private LocalDate weekEndDate;
        private Integer month;
        private Integer year;
        private Boolean isVerified;
        private User verifiedBy;
        private LocalDateTime verifiedDate;
        private String supervisorSignaturePath;
        public RegisterBuilder id(Long id) {
            this.id = id;
            return this;
        }
        public RegisterBuilder programme(Programme programme) {
            this.programme = programme;
            return this;
        }
        public RegisterBuilder weekStartDate(LocalDate weekStartDate) {
            this.weekStartDate = weekStartDate;
            return this;
        }
        public RegisterBuilder weekEndDate(LocalDate weekEndDate) {
            this.weekEndDate = weekEndDate;
            return this;
        }
        public RegisterBuilder month(Integer month) {
            this.month = month;
            return this;
        }
        public RegisterBuilder year(Integer year) {
            this.year = year;
            return this;
        }
        public RegisterBuilder isVerified(Boolean isVerified) {
            this.isVerified = isVerified;
            return this;
        }
        public RegisterBuilder verifiedBy(User verifiedBy) {
            this.verifiedBy = verifiedBy;
            return this;
        }
        public RegisterBuilder verifiedDate(LocalDateTime verifiedDate) {
            this.verifiedDate = verifiedDate;
            return this;
        }
        public RegisterBuilder supervisorSignaturePath(String supervisorSignaturePath) {
            this.supervisorSignaturePath = supervisorSignaturePath;
            return this;
        }
        public Register build() {
            return new Register(id, programme, weekStartDate, weekEndDate, month, year, isVerified, verifiedBy, verifiedDate, supervisorSignaturePath);
        }
    }
}
