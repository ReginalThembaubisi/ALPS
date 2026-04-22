package za.co.alps.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "register_send_logs")
public class RegisterSendLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "register_id", nullable = false)
    private Register register;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sent_by")
    private User sentBy;

    @Column(name = "recipient_email", nullable = false)
    private String recipientEmail;

    @CreationTimestamp
    @Column(name = "sent_at", nullable = false, updatable = false)
    private LocalDateTime sentAt;

    public RegisterSendLog() {}

    public Long getId()                                { return id; }
    public void setId(Long id)                         { this.id = id; }
    public Register getRegister()                      { return register; }
    public void setRegister(Register register)         { this.register = register; }
    public User getSentBy()                            { return sentBy; }
    public void setSentBy(User sentBy)                 { this.sentBy = sentBy; }
    public String getRecipientEmail()                  { return recipientEmail; }
    public void setRecipientEmail(String recipientEmail){ this.recipientEmail = recipientEmail; }
    public LocalDateTime getSentAt()                   { return sentAt; }
    public void setSentAt(LocalDateTime sentAt)        { this.sentAt = sentAt; }
}
