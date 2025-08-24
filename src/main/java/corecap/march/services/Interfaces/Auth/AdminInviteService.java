package corecap.march.services.Interfaces.Auth;

import java.util.UUID;

import corecap.march.dtos.Auth.AdminRegistrationRequest;

public interface AdminInviteService {
    void sendAdminInvite(String email, UUID adminId);

    boolean validateToken(String token);

    void registerAdmin(AdminRegistrationRequest adminRegistrationRequest);
}
