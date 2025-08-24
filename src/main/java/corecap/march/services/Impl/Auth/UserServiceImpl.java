package corecap.march.services.Impl.Auth;

import corecap.march.Enums.Role;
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
import corecap.march.models.Auth.BlacklistedToken;
import corecap.march.models.Auth.RefreshToken;
import corecap.march.models.Auth.User;
import corecap.march.models.Auth.UserDetails;
import corecap.march.repositories.Auth.BlacklistedTokenRepository;
import corecap.march.repositories.Auth.UserDetailsRepository;
import corecap.march.repositories.Auth.UserRepository;
import corecap.march.security.JwtUtil;
import corecap.march.services.Interfaces.Auth.EmailService;
import corecap.march.services.Interfaces.Auth.OtpService;
import corecap.march.services.Interfaces.Auth.RefreshTokenService;
import corecap.march.services.Interfaces.Auth.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserDetailsRepository userDetailsRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final OtpService otpService;
    private final EmailService emailService;
    private final BlacklistedTokenRepository blacklistedTokenRepository;
    private final RefreshTokenService refreshTokenService;

    @Override
    @Transactional
    public String registerUser(UserRegistrationRequest request) {
        Optional<User> existingUserOpt = userRepository.findByEmail(request.getEmail());

        if (existingUserOpt.isPresent() && existingUserOpt.get().isEnabled()) {
            throw new RuntimeException("Email is already in use.");
        }

        if (!isValidPassword(request.getPassword())) {
            throw new RuntimeException(
                    "Password must be at least 8 characters long and include a mix of uppercase, lowercase, numbers, and symbols.");
        }

        User user;
        if (existingUserOpt.isPresent()) {
            user = existingUserOpt.get();
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        } else {
            user = new User();
            user.setEmail(request.getEmail());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setRole(Role.USER);
            user.setEnabled(false);
        }

        userRepository.save(user);

        String otp = otpService.generateOtp(request.getEmail());
        emailService.sendOtpEmail(request.getEmail(), otp);

        return "OTP sent to email.";
    }

    @Transactional
    @Override
    public String verifyOtp(OtpRequest request) {
        boolean isOtpValid = otpService.validateOtp(request.getEmail(), request.getOtp());
        if (!isOtpValid) {
            throw new RuntimeException("Invalid OTP.");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found."));
        user.setEnabled(true);
        userRepository.save(user);

        Optional<UserDetails> existingDetails = userDetailsRepository.findByUserId(user.getId());
        if (existingDetails.isEmpty()) {
            UserDetails details = new UserDetails();
            details.setUser(user);
            details.setName(request.getEmail().split("@")[0]);
            details.setMobile("");
            details.setGender(null);
            details.setClassStandard("");
            details.setCity("");
            details.setState("");
            userDetailsRepository.save(details);
        }

        otpService.invalidateOtp(request.getEmail());

        return "OTP verified successfully. Please complete your profile.";
    }

    @Override
    public JwtResponse loginUser(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password.");
        }

        // if (!isValidPassword(request.getPassword())) {
        // throw new RuntimeException(
        // "Password must be at least 8 characters long and include a mix of uppercase,
        // lowercase, numbers, and symbols.");
        // }

        if (!user.isEnabled()) {
            throw new RuntimeException("Email not verified. Complete OTP verification.");
        }

        UserDetails userDetails = userDetailsRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("User details not found."));

        String accessToken = jwtUtil.generateToken(user.getEmail());
        String refreshToken = jwtUtil.generateRefreshToken(user.getEmail());

        refreshTokenService.createRefreshToken(user, refreshToken);

        return new JwtResponse(
                accessToken,
                refreshToken,
                "Login successful.",
                userDetails.getName(),
                user.getEmail(),
                user.getRole(),
                userDetails.getClassStandard(),
                userDetails.getMobile(),
                userDetails.getGender(),
                userDetails.getCity(),
                userDetails.getState());
    }

    @Override
    public String sendOtpForPasswordReset(SendOtpRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found."));
        String otp = otpService.generateOtp(user.getEmail());
        emailService.sendOtpEmail(user.getEmail(), otp);
        return "OTP sent for password reset.";
    }

    @Override
    @Transactional
    public String resetPassword(ResetPasswordRequest request) {
        if (!otpService.validateOtp(request.getEmail(), request.getOtp())) {
            throw new RuntimeException("Invalid OTP.");
        }

        if (!isValidPassword(request.getNewPassword())) {
            throw new RuntimeException(
                    "Password must be at least 8 characters long and include a mix of uppercase, lowercase, numbers, and symbols.");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found."));
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        otpService.invalidateOtp(request.getEmail());
        return "Password reset successfully.";
    }

    @Override
    public UserProfileResponse getUserProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found."));
        UserDetails details = userDetailsRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("User details not found."));
        return new UserProfileResponse(
                user.getEmail(),
                user.getRole(),
                details.getName(),
                details.getMobile(),
                details.getClassStandard(),
                details.getGender(),
                details.getCity(),
                details.getState());
    }

    @Override
    @Transactional
    public ResponseEntity<String> addUserDetails(UUID userId, UserDetailsDTO detailsDTO) {
        Optional<User> userOpt = userRepository.findById(userId);

        if (userOpt.isEmpty())
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User Not Found");

        User user = userOpt.get();
        UserDetails userDetails = user.getUserDetails();

        if (userDetails == null) {
            userDetails = new UserDetails();
            userDetails.setUser(user);
        }

        userDetails.setName(detailsDTO.getName());
        userDetails.setClassStandard(detailsDTO.getClassStandard());
        userDetails.setMobile(detailsDTO.getMobile());
        userDetails.setGender(detailsDTO.getGender());
        userDetails.setCity(detailsDTO.getCity());
        userDetails.setState(detailsDTO.getState());

        userDetailsRepository.save(userDetails);
        return ResponseEntity.ok("User details added/updated successfully!");
    }

    @Override
    @Transactional
    public String logoutUser(String token, String refreshToken) {
        BlacklistedToken bt = new BlacklistedToken();
        bt.setToken(token);
        bt.setBlacklistedAt(LocalDateTime.now());
        blacklistedTokenRepository.save(bt);

        refreshTokenService.deleteByToken(refreshToken);

        return "Logout successful.";
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {

        RefreshToken token = refreshTokenService.getByToken(request.getToken());

        if (!refreshTokenService.isValid(token)) {
            refreshTokenService.deleteByUser(token.getUser());
            throw new RuntimeException("Refresh token expired. Please login again.");
        }

        String accessToken = jwtUtil.generateRefreshToken(token.getUser().getEmail());

        return new AuthResponse(accessToken, request.getToken());
    }

    private boolean isValidPassword(String password) {
        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        return password.matches(regex);
    }
}
