package corecap.march.controllers.AdminControl;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import corecap.march.dtos.Auth.AdminRegistrationRequest;
import corecap.march.security.UserPrincipal;
import corecap.march.services.Interfaces.Auth.AdminInviteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {
    private final AdminInviteService adminInviteService;

    @PostMapping("/invite")
    public ResponseEntity<String> inviteAdmin(@RequestParam String email,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        UUID userId = userPrincipal.getId();
        adminInviteService.sendAdminInvite(email, userId);
        return ResponseEntity.ok("Admin invitation successfully sent.");
    }

    @PostMapping("/register")
    public ResponseEntity<String> postMethodName(@RequestBody AdminRegistrationRequest request) {
        adminInviteService.registerAdmin(request);
        return ResponseEntity.ok().body("Admin successfully registered.");
    }

}
