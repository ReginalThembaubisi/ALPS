package za.co.alps.entity;

import jakarta.persistence.*;


import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "programme_learners")
public class ProgrammeLearner {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "programme_id", nullable = false)
    private Programme programme;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "stipend_amount")
    private BigDecimal stipendAmount;

    @Column(name = "joined_date")
    private LocalDate joinedDate;

    public ProgrammeLearner() {}

    public ProgrammeLearner(Long id, Programme programme, User user, BigDecimal stipendAmount, LocalDate joinedDate) {
        this.id = id;
        this.programme = programme;
        this.user = user;
        this.stipendAmount = stipendAmount;
        this.joinedDate = joinedDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Programme getProgramme() { return programme; }
    public void setProgramme(Programme programme) { this.programme = programme; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public BigDecimal getStipendAmount() { return stipendAmount; }
    public void setStipendAmount(BigDecimal stipendAmount) { this.stipendAmount = stipendAmount; }
    public LocalDate getJoinedDate() { return joinedDate; }
    public void setJoinedDate(LocalDate joinedDate) { this.joinedDate = joinedDate; }

    public static ProgrammeLearnerBuilder builder() { return new ProgrammeLearnerBuilder(); }
    public static class ProgrammeLearnerBuilder {
        private Long id;
        private Programme programme;
        private User user;
        private BigDecimal stipendAmount;
        private LocalDate joinedDate;
        public ProgrammeLearnerBuilder id(Long id) {
            this.id = id;
            return this;
        }
        public ProgrammeLearnerBuilder programme(Programme programme) {
            this.programme = programme;
            return this;
        }
        public ProgrammeLearnerBuilder user(User user) {
            this.user = user;
            return this;
        }
        public ProgrammeLearnerBuilder stipendAmount(BigDecimal stipendAmount) {
            this.stipendAmount = stipendAmount;
            return this;
        }
        public ProgrammeLearnerBuilder joinedDate(LocalDate joinedDate) {
            this.joinedDate = joinedDate;
            return this;
        }
        public ProgrammeLearner build() {
            return new ProgrammeLearner(id, programme, user, stipendAmount, joinedDate);
        }
    }
}
