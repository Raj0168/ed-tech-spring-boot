package corecap.march.services.Impl.Auth;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import corecap.march.Enums.InviteStatus;
import corecap.march.Enums.Role;
import corecap.march.dtos.Auth.AdminRegistrationRequest;
import corecap.march.models.Auth.AdminInvite;
import corecap.march.models.Auth.User;
import corecap.march.repositories.Auth.AdminInviteRepository;
import corecap.march.repositories.Auth.UserRepository;
import corecap.march.security.JwtUtil;
import corecap.march.services.Interfaces.Auth.AdminInviteService;
import corecap.march.services.Interfaces.Auth.EmailService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminInviteServiceImpl implements AdminInviteService {
    private final AdminInviteRepository adminInviteRepository;
    private final EmailService emailService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void sendAdminInvite(String email, UUID adminId) {
        String token = jwtUtil.generateTokenWithTime(email, Duration.ofHours(6));

        AdminInvite invite = new AdminInvite();

        invite.setEmail(email);
        invite.setToken(token);
        invite.setExpiryTime(LocalDateTime.now().plusHours(6));
        invite.setStatus(InviteStatus.PENDING);
        adminInviteRepository.save(invite);

        String inviteLink = "localhost:8081/admin-register?token=" + token;
        emailService.sendAdminEmail(token, inviteLink);
    }

    @Override
    public boolean validateToken(String token) {
        AdminInvite adminInvite = adminInviteRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invite not found."));

        return adminInvite.getExpiryTime().isAfter(LocalDateTime.now());
    }

    @Override
    public void registerAdmin(AdminRegistrationRequest request) {
        if (!validateToken(request.getToken())) {
            throw new RuntimeException("Invalid or expired token");
        }

        String email = jwtUtil.extractEmail(request.getToken());

        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        User admin = new User();
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(request.getPassword()));
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);
        userRepository.save(admin);
    }
}
