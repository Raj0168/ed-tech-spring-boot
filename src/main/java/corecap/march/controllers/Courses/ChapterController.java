package corecap.march.controllers.Courses;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import corecap.march.dtos.Course.ChapterSummaryDto;
import corecap.march.dtos.Course.ChapterViewDto;
import corecap.march.models.Course.Chapter;
import corecap.march.security.UserPrincipal;
import corecap.march.services.Interfaces.Course.ChapterService;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/chapters")
public class ChapterController {
    private final ChapterService chapterService;

    @GetMapping("/public/{courseId}")
    public ResponseEntity<List<Chapter>> getPublicChapters(@PathVariable UUID courseId) {
        return ResponseEntity.ok(chapterService.getPublicChapters(courseId));
    }

    @GetMapping("/overview/{courseId}")
    public ResponseEntity<List<ChapterSummaryDto>> getCourseOverview(@PathVariable UUID courseId) {
        return ResponseEntity.ok(chapterService.chapterOverview(courseId));
    }

    @GetMapping("/{courseId}")
    @PreAuthorize("hasRole('USER') and #userPrincipal.id == authentication.principal.id")
    public ResponseEntity<List<Chapter>> getAllChapters(@PathVariable UUID courseId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        UUID userId = userPrincipal.getId();
        return ResponseEntity.ok(chapterService.getAllChapters(userId, courseId));
    }

    @GetMapping("/list/{courseId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<ChapterViewDto>> getChapterList(@PathVariable UUID courseId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        UUID userId = userPrincipal.getId();
        return ResponseEntity.ok(chapterService.getChapterList(userId, courseId));
    }

    @GetMapping("/details/{chapterId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ChapterSummaryDto> getChapterSummary(@PathVariable UUID chapterId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        return ResponseEntity.ok(chapterService.getChapterSummary(chapterId));
    }

}
