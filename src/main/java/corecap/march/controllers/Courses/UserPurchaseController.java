package corecap.march.controllers.Courses;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import corecap.march.dtos.Course.UserPurchaseDto;
import corecap.march.security.UserPrincipal;
import corecap.march.services.Interfaces.Course.UserPurchaseService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/user-purchases")
@RequiredArgsConstructor
public class UserPurchaseController {
    private final UserPurchaseService userPurchaseService;

    @GetMapping("/all-purchases")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<UserPurchaseDto>> getUserPurchases(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        UUID userId = userPrincipal.getId();

        List<UserPurchaseDto> purchases = userPurchaseService.getUserPurchases(userId);

        return ResponseEntity.ok(purchases);
    }
}
