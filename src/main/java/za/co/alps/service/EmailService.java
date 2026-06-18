package za.co.alps.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import za.co.alps.entity.Application;

@Service
public class EmailService {

    private final JavaMailSender emailSender;

    public EmailService(JavaMailSender emailSender) {
        this.emailSender = emailSender;
    }

    // ── Application status emails ─────────────────────────────────────────────

    public void sendApprovalEmail(Application application) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(application.getEmail());
        message.setSubject("ALPS - Application Approved");
        message.setText(String.format(
            "Dear %s,%n%n" +
            "Congratulations! We are pleased to inform you that your application for the %s programme " +
            "has been approved.%n%n" +
            "You will be contacted shortly by the Adom Technologies team with further onboarding instructions.%n%n" +
            "Best Regards,%n" +
            "Adom Technologies - ALPS System",
            application.getFirstName(), application.getProgrammeType()
        ));
        emailSender.send(message);
    }

    public void sendRejectionEmail(Application application) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(application.getEmail());
        message.setSubject("ALPS - Application Outcome");
        message.setText(String.format(
            "Dear %s,%n%n" +
            "Thank you for applying to the %s programme.%n%n" +
            "We have carefully reviewed your application. Unfortunately, we must inform you that your " +
            "application was unsuccessful at this time.%n%n" +
            "We encourage you to keep developing your skills and apply again in the future. We wish you " +
            "all the best in your endeavours.%n%n" +
            "Best Regards,%n" +
            "Adom Technologies - ALPS System",
            application.getFirstName(), application.getProgrammeType()
        ));
        emailSender.send(message);
    }
}
