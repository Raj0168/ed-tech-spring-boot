package corecap.march.services.Interfaces.Auth;

import corecap.march.dtos.*;
import corecap.march.dtos.Auth.AuthResponse;
import corecap.march.dtos.Auth.LoginRequest;
import corecap.march.dtos.Auth.OtpRequest;
import corecap.march.dtos.Auth.RefreshTokenRequest;
import corecap.march.dtos.Auth.ResetPasswordRequest;
import corecap.march.dtos.Auth.SendOtpRequest;
import corecap.march.dtos.Auth.UserDetailsDTO;
import corecap.march.dtos.Auth.UserProfileResponse;
import corecap.march.dtos.Auth.UserRegistrationRequest;

import java.util.UUID;

import org.springframework.http.ResponseEntity;

public interface UserService {
    String registerUser(UserRegistrationRequest request);

    String verifyOtp(OtpRequest request);

    JwtResponse loginUser(LoginRequest request);

    String sendOtpForPasswordReset(SendOtpRequest request);

    String resetPassword(ResetPasswordRequest request);

    UserProfileResponse getUserProfile(UUID userId);

    ResponseEntity<String> addUserDetails(UUID userId, UserDetailsDTO userDetailsDTO);

    String logoutUser(String token, String refreshToken);

    AuthResponse refreshToken(RefreshTokenRequest request);
}
