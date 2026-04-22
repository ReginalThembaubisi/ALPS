package za.co.alps.entity;

import jakarta.persistence.*;


@Entity
@Table(name = "programme_supervisors")
public class ProgrammeSupervisor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "programme_id", nullable = false)
    private Programme programme;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public ProgrammeSupervisor() {}

    public ProgrammeSupervisor(Long id, Programme programme, User user) {
        this.id = id;
        this.programme = programme;
        this.user = user;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Programme getProgramme() { return programme; }
    public void setProgramme(Programme programme) { this.programme = programme; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public static ProgrammeSupervisorBuilder builder() { return new ProgrammeSupervisorBuilder(); }
    public static class ProgrammeSupervisorBuilder {
        private Long id;
        private Programme programme;
        private User user;
        public ProgrammeSupervisorBuilder id(Long id) {
            this.id = id;
            return this;
        }
        public ProgrammeSupervisorBuilder programme(Programme programme) {
            this.programme = programme;
            return this;
        }
        public ProgrammeSupervisorBuilder user(User user) {
            this.user = user;
            return this;
        }
        public ProgrammeSupervisor build() {
            return new ProgrammeSupervisor(id, programme, user);
        }
    }
}
