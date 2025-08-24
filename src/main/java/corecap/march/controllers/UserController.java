package corecap.march.controllers;

import java.util.UUID;

import org.springframework.context.annotation.Lazy;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import corecap.march.dtos.Auth.UserDetailsDTO;
import corecap.march.dtos.Auth.UserProfileResponse;
import corecap.march.security.UserPrincipal;
import corecap.march.services.Interfaces.Auth.UserService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    @Lazy
    private final UserService userService;

    @GetMapping("/profile")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<UserProfileResponse> getProfile(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        UUID userId = userPrincipal.getId();
        UserProfileResponse response = userService.getUserProfile(userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/add-details")
    public ResponseEntity<?> addUserDetails(@RequestBody UserDetailsDTO detailsDTO,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        UUID userId = userPrincipal.getId();

        return userService.addUserDetails(userId, detailsDTO);
    }

}
