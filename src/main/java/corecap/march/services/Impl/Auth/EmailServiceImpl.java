package corecap.march.services.Impl.Auth;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import corecap.march.services.Interfaces.Auth.EmailService;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {
    private final JavaMailSender mailSender;

    @Override
    public void sendOtpEmail(String to, String otp) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(to);
            helper.setSubject("Hi! Your OTP for Registration");
            helper.setText("<h3>Your OTP is: <b>" + otp + "</b></h3><p>It expires in 5 minutes.</p>", true);
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send message: " + e.getMessage(), e);
        }
    }

    @Override
    public void sendAdminEmail(String to, String inviteLink) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(to);
            helper.setSubject("Admin Invite");
            helper.setText("<h3> The invite link is : <a>inviteLink</a></h3>");
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failes to send message: " + e.getMessage(), e);
        }
    }
}
