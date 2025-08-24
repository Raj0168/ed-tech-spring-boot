package corecap.march.services.Impl.Auth;

import corecap.march.Enums.OtpType;
import corecap.march.models.Auth.OtpEntity;
import corecap.march.repositories.Auth.OtpRepository;
import corecap.march.services.Interfaces.Auth.OtpService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@RequiredArgsConstructor
@Service
public class OtpServiceImpl implements OtpService {
    private final OtpRepository otpRepository;

    @Override
    public String generateOtp(String email) {
        String otp = String.format("%06d", new Random().nextInt(999999));

        Optional<OtpEntity> existingOtp = otpRepository.findByEmail(email);
        OtpEntity otpEntity;

        if (existingOtp.isPresent()) {
            otpEntity = existingOtp.get();

            if (otpEntity.getResendOtpTime().isAfter(LocalDateTime.now())) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                        "OTP recently sent. Please wait before requesting a new one.");
            }

            otpEntity.setOtp(otp);
            otpEntity.setExpiresAt(LocalDateTime.now().plusMinutes(5));
            otpEntity.setResendOtpTime(LocalDateTime.now().plusMinutes(2));
        } else {
            otpEntity = new OtpEntity();
            otpEntity.setOtpType(OtpType.REGISTER);
            otpEntity.setEmail(email);
            otpEntity.setOtp(otp);
            otpEntity.setExpiresAt(LocalDateTime.now().plusMinutes(5));
            otpEntity.setResendOtpTime(LocalDateTime.now().plusMinutes(2));
        }

        otpRepository.save(otpEntity);
        return otp;
    }

    @Override
    public boolean validateOtp(String email, String otp) {
        Optional<OtpEntity> otpEntityOpt = otpRepository.findByEmail(email);

        if (otpEntityOpt.isEmpty()) {
            return false;
        }

        OtpEntity otpEntity = otpEntityOpt.get();

        if (otpEntity.getExpiresAt().isBefore(LocalDateTime.now())) {
            otpRepository.delete(otpEntity);
            return false;
        }

        boolean isValid = otpEntity.getOtp().equals(otp);

        if (isValid) {
            otpRepository.delete(otpEntity);
        }

        return isValid;
    }

    @Override
    public void invalidateOtp(String email) {
        otpRepository.deleteByEmail(email);
    }
}
