package corecap.march.controllers.Courses;

import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpHeaders;

import corecap.march.security.UserPrincipal;
import corecap.march.services.Interfaces.Course.ChapterService;
import corecap.march.services.Interfaces.Course.CourseService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/download")
@RequiredArgsConstructor
public class DownloadController {

    private final ChapterService chapterService;
    private final CourseService courseService;

    @GetMapping("/course/{courseId}")
    public ResponseEntity<byte[]> downloadFullCourse(@PathVariable UUID courseId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        UUID userId = userPrincipal.getId();

        byte[] fullPdf = courseService.getFullCoursePdf(userId, courseId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=course_" + courseId + ".pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .body(fullPdf);

    }

    @GetMapping("/course/{courseId}/chapters/{chapterId}")
    public ResponseEntity<byte[]> downloadChapter(@PathVariable UUID courseId,
            @PathVariable UUID chapterId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        UUID userId = userPrincipal.getId();

        byte[] chapterPdfBytes = chapterService.getChapterPdf(userId, courseId, chapterId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=chapter_" + chapterId.toString() + ".pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .body(chapterPdfBytes);
    }
}
