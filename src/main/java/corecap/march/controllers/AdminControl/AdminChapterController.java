package corecap.march.controllers.AdminControl;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import corecap.march.models.Course.Chapter;
import corecap.march.repositories.Course.ChapterRepository;
import corecap.march.repositories.Course.CourseRepository;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/course")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminChapterController {
    private final CourseRepository courseRepository;
    private final ChapterRepository chapterRepository;

    @PutMapping
    public ResponseEntity<Chapter> updateChapter(@PathVariable UUID courseId, @PathVariable UUID chapterId,
            @RequestBody Chapter updatedChapter) {
        courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        Chapter existingChapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new RuntimeException("Chapter not found"));

        existingChapter.setTitle(updatedChapter.getTitle());
        existingChapter.setContent(updatedChapter.getContent());
        existingChapter.setPublic(updatedChapter.isPublic());
        existingChapter.setStartPage(updatedChapter.getStartPage());
        existingChapter.setEndPage(updatedChapter.getEndPage());
        existingChapter.setChapterOrder(updatedChapter.getChapterOrder());
        existingChapter.setChapterNumber(updatedChapter.getChapterNumber());
        existingChapter.setUploadDate(LocalDateTime.now());

        Chapter saved = chapterRepository.save(updatedChapter);
        return ResponseEntity.ok(saved);
    }
}
