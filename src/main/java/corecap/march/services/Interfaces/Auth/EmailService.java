package corecap.march.services.Interfaces.Auth;

public interface EmailService {
    void sendOtpEmail(String to, String otp);
    void sendAdminEmail(String to, String inviteLink);
}
