package za.co.alps.entity;

import jakarta.persistence.*;

import za.co.alps.entity.enums.AttendanceStatus;

import java.math.BigDecimal;

@Entity
@Table(name = "register_entries")
public class RegisterEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "register_id", nullable = false)
    private Register register;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "learner_id", nullable = false)
    private User learner;

    @Enumerated(EnumType.STRING)
    @Column(name = "monday_status")
    private AttendanceStatus mondayStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "tuesday_status")
    private AttendanceStatus tuesdayStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "wednesday_status")
    private AttendanceStatus wednesdayStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "thursday_status")
    private AttendanceStatus thursdayStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "friday_status")
    private AttendanceStatus fridayStatus;

    @Column(name = "monday_signature_path")
    private String mondaySignaturePath;

    @Column(name = "tuesday_signature_path")
    private String tuesdaySignaturePath;

    @Column(name = "wednesday_signature_path")
    private String wednesdaySignaturePath;

    @Column(name = "thursday_signature_path")
    private String thursdaySignaturePath;

    @Column(name = "friday_signature_path")
    private String fridaySignaturePath;

    @Column(name = "total_days_attended")
    private Integer totalDaysAttended;

    @Column(name = "total_days_absent")
    private Integer totalDaysAbsent;

    @Column(name = "stipend_to_receive")
    private BigDecimal stipendToReceive;

    public RegisterEntry() {}

    public RegisterEntry(Long id, Register register, User learner, AttendanceStatus mondayStatus, AttendanceStatus tuesdayStatus, AttendanceStatus wednesdayStatus, AttendanceStatus thursdayStatus, AttendanceStatus fridayStatus, String mondaySignaturePath, String tuesdaySignaturePath, String wednesdaySignaturePath, String thursdaySignaturePath, String fridaySignaturePath, Integer totalDaysAttended, Integer totalDaysAbsent, BigDecimal stipendToReceive) {
        this.id = id;
        this.register = register;
        this.learner = learner;
        this.mondayStatus = mondayStatus;
        this.tuesdayStatus = tuesdayStatus;
        this.wednesdayStatus = wednesdayStatus;
        this.thursdayStatus = thursdayStatus;
        this.fridayStatus = fridayStatus;
        this.mondaySignaturePath = mondaySignaturePath;
        this.tuesdaySignaturePath = tuesdaySignaturePath;
        this.wednesdaySignaturePath = wednesdaySignaturePath;
        this.thursdaySignaturePath = thursdaySignaturePath;
        this.fridaySignaturePath = fridaySignaturePath;
        this.totalDaysAttended = totalDaysAttended;
        this.totalDaysAbsent = totalDaysAbsent;
        this.stipendToReceive = stipendToReceive;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Register getRegister() { return register; }
    public void setRegister(Register register) { this.register = register; }
    public User getLearner() { return learner; }
    public void setLearner(User learner) { this.learner = learner; }
    public AttendanceStatus getMondayStatus() { return mondayStatus; }
    public void setMondayStatus(AttendanceStatus mondayStatus) { this.mondayStatus = mondayStatus; }
    public AttendanceStatus getTuesdayStatus() { return tuesdayStatus; }
    public void setTuesdayStatus(AttendanceStatus tuesdayStatus) { this.tuesdayStatus = tuesdayStatus; }
    public AttendanceStatus getWednesdayStatus() { return wednesdayStatus; }
    public void setWednesdayStatus(AttendanceStatus wednesdayStatus) { this.wednesdayStatus = wednesdayStatus; }
    public AttendanceStatus getThursdayStatus() { return thursdayStatus; }
    public void setThursdayStatus(AttendanceStatus thursdayStatus) { this.thursdayStatus = thursdayStatus; }
    public AttendanceStatus getFridayStatus() { return fridayStatus; }
    public void setFridayStatus(AttendanceStatus fridayStatus) { this.fridayStatus = fridayStatus; }
    public String getMondaySignaturePath() { return mondaySignaturePath; }
    public void setMondaySignaturePath(String mondaySignaturePath) { this.mondaySignaturePath = mondaySignaturePath; }
    public String getTuesdaySignaturePath() { return tuesdaySignaturePath; }
    public void setTuesdaySignaturePath(String tuesdaySignaturePath) { this.tuesdaySignaturePath = tuesdaySignaturePath; }
    public String getWednesdaySignaturePath() { return wednesdaySignaturePath; }
    public void setWednesdaySignaturePath(String wednesdaySignaturePath) { this.wednesdaySignaturePath = wednesdaySignaturePath; }
    public String getThursdaySignaturePath() { return thursdaySignaturePath; }
    public void setThursdaySignaturePath(String thursdaySignaturePath) { this.thursdaySignaturePath = thursdaySignaturePath; }
    public String getFridaySignaturePath() { return fridaySignaturePath; }
    public void setFridaySignaturePath(String fridaySignaturePath) { this.fridaySignaturePath = fridaySignaturePath; }
    public Integer getTotalDaysAttended() { return totalDaysAttended; }
    public void setTotalDaysAttended(Integer totalDaysAttended) { this.totalDaysAttended = totalDaysAttended; }
    public Integer getTotalDaysAbsent() { return totalDaysAbsent; }
    public void setTotalDaysAbsent(Integer totalDaysAbsent) { this.totalDaysAbsent = totalDaysAbsent; }
    public BigDecimal getStipendToReceive() { return stipendToReceive; }
    public void setStipendToReceive(BigDecimal stipendToReceive) { this.stipendToReceive = stipendToReceive; }

    public static RegisterEntryBuilder builder() { return new RegisterEntryBuilder(); }
    public static class RegisterEntryBuilder {
        private Long id;
        private Register register;
        private User learner;
        private AttendanceStatus mondayStatus;
        private AttendanceStatus tuesdayStatus;
        private AttendanceStatus wednesdayStatus;
        private AttendanceStatus thursdayStatus;
        private AttendanceStatus fridayStatus;
        private String mondaySignaturePath;
        private String tuesdaySignaturePath;
        private String wednesdaySignaturePath;
        private String thursdaySignaturePath;
        private String fridaySignaturePath;
        private Integer totalDaysAttended;
        private Integer totalDaysAbsent;
        private BigDecimal stipendToReceive;
        public RegisterEntryBuilder id(Long id) {
            this.id = id;
            return this;
        }
        public RegisterEntryBuilder register(Register register) {
            this.register = register;
            return this;
        }
        public RegisterEntryBuilder learner(User learner) {
            this.learner = learner;
            return this;
        }
        public RegisterEntryBuilder mondayStatus(AttendanceStatus mondayStatus) {
            this.mondayStatus = mondayStatus;
            return this;
        }
        public RegisterEntryBuilder tuesdayStatus(AttendanceStatus tuesdayStatus) {
            this.tuesdayStatus = tuesdayStatus;
            return this;
        }
        public RegisterEntryBuilder wednesdayStatus(AttendanceStatus wednesdayStatus) {
            this.wednesdayStatus = wednesdayStatus;
            return this;
        }
        public RegisterEntryBuilder thursdayStatus(AttendanceStatus thursdayStatus) {
            this.thursdayStatus = thursdayStatus;
            return this;
        }
        public RegisterEntryBuilder fridayStatus(AttendanceStatus fridayStatus) {
            this.fridayStatus = fridayStatus;
            return this;
        }
        public RegisterEntryBuilder mondaySignaturePath(String mondaySignaturePath) {
            this.mondaySignaturePath = mondaySignaturePath;
            return this;
        }
        public RegisterEntryBuilder tuesdaySignaturePath(String tuesdaySignaturePath) {
            this.tuesdaySignaturePath = tuesdaySignaturePath;
            return this;
        }
        public RegisterEntryBuilder wednesdaySignaturePath(String wednesdaySignaturePath) {
            this.wednesdaySignaturePath = wednesdaySignaturePath;
            return this;
        }
        public RegisterEntryBuilder thursdaySignaturePath(String thursdaySignaturePath) {
            this.thursdaySignaturePath = thursdaySignaturePath;
            return this;
        }
        public RegisterEntryBuilder fridaySignaturePath(String fridaySignaturePath) {
            this.fridaySignaturePath = fridaySignaturePath;
            return this;
        }
        public RegisterEntryBuilder totalDaysAttended(Integer totalDaysAttended) {
            this.totalDaysAttended = totalDaysAttended;
            return this;
        }
        public RegisterEntryBuilder totalDaysAbsent(Integer totalDaysAbsent) {
            this.totalDaysAbsent = totalDaysAbsent;
            return this;
        }
        public RegisterEntryBuilder stipendToReceive(BigDecimal stipendToReceive) {
            this.stipendToReceive = stipendToReceive;
            return this;
        }
        public RegisterEntry build() {
            return new RegisterEntry(id, register, learner, mondayStatus, tuesdayStatus, wednesdayStatus, thursdayStatus, fridayStatus, mondaySignaturePath, tuesdaySignaturePath, wednesdaySignaturePath, thursdaySignaturePath, fridaySignaturePath, totalDaysAttended, totalDaysAbsent, stipendToReceive);
        }
    }
}
