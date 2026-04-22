package za.co.alps.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import za.co.alps.entity.Application;
import za.co.alps.entity.Register;

import java.time.format.DateTimeFormatter;

@Service
public class EmailService {

    private final JavaMailSender emailSender;
    private final PdfService     pdfService;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMMM yyyy");

    public EmailService(JavaMailSender emailSender, PdfService pdfService) {
        this.emailSender = emailSender;
        this.pdfService  = pdfService;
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

    // ── Register PDF email ────────────────────────────────────────────────────

    /**
     * Generates the register PDF and sends it as an email attachment.
     *
     * @param register       the weekly register to export
     * @param recipientEmail the destination email address (e.g. ICT department)
     * @throws Exception if PDF generation or mail sending fails
     */
    public void sendRegisterToICT(Register register, String recipientEmail) throws Exception {
        // 1. Generate PDF bytes
        byte[] pdfBytes = pdfService.generateRegisterPdf(register);

        // 2. Build subject and body
        String programmeName = register.getProgramme() != null
                ? register.getProgramme().getName() : "Unknown Programme";

        String[] monthNames = { "", "January","February","March","April","May","June",
                "July","August","September","October","November","December" };
        int m = register.getMonth() != null ? register.getMonth() : 0;
        String monthName = (m >= 1 && m <= 12) ? monthNames[m] : String.valueOf(m);
        String year  = register.getYear() != null ? String.valueOf(register.getYear()) : "";

        String startStr = register.getWeekStartDate() != null
                ? register.getWeekStartDate().format(DATE_FMT) : "N/A";
        String endStr   = register.getWeekEndDate()   != null
                ? register.getWeekEndDate().format(DATE_FMT) : "N/A";

        String subject = String.format("ALPS - %s Attendance Register - %s %s",
                programmeName, monthName, year);

        String body = String.format(
            "Dear Recipient,%n%n" +
            "Please find attached the weekly learners' attendance register for:%n%n" +
            "   Programme : %s%n" +
            "   Week      : %s to %s%n" +
            "   Month     : %s %s%n%n" +
            "This register is submitted for your review and records.%n%n" +
            "Should you have any queries regarding this register, please do not hesitate to " +
            "contact the Adom Technologies ALPS administration team.%n%n" +
            "Best Regards,%n" +
            "Adom Technologies - ALPS System",
            programmeName, startStr, endStr, monthName, year
        );

        // 3. Build filename
        String filename = String.format("register_%d_%s_%s.pdf",
                register.getId(), monthName, year);

        // 4. Send via MimeMessage with attachment
        MimeMessage mime = emailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mime, true, "UTF-8");
        helper.setTo(recipientEmail);
        helper.setSubject(subject);
        helper.setText(body);
        helper.addAttachment(filename, new ByteArrayResource(pdfBytes), "application/pdf");

        emailSender.send(mime);
    }
}
