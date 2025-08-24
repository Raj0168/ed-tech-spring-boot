package corecap.march.services.Interfaces.Auth;

public interface OtpService {
    String generateOtp(String email);

    boolean validateOtp(String email, String otp);

    void invalidateOtp(String email);
}
