package corecap.march.controllers.Courses;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import corecap.march.security.UserPrincipal;
import corecap.march.services.Interfaces.Course.UserChapterPurchaseService;
import corecap.march.services.Interfaces.Course.UserCoursePurchaseService;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@RestController
@RequestMapping("/api/purchase")
@RequiredArgsConstructor
public class PurchaseController {
    private final UserCoursePurchaseService userCourseService;
    private final UserChapterPurchaseService userChapterPurchaseService;

    @PostMapping("/course/{courseId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<String> purchaseCourse(@PathVariable UUID courseId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        UUID userId = userPrincipal.getId();
        userCourseService.purchaseCourse(userId, courseId);
        return ResponseEntity.ok("Course purchased successfully.");
    }

    @PostMapping("/course/{courseId}/chapter/{chapterId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<String> purchaseChapter(@PathVariable UUID courseId,
            @PathVariable UUID chapterId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        UUID userId = userPrincipal.getId();
        userChapterPurchaseService.purchaseChapter(userId, courseId, chapterId);
        return ResponseEntity.ok("Chapter purchased successfully.");
    }
}
