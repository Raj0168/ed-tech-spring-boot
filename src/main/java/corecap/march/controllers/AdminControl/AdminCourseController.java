package corecap.march.controllers.AdminControl;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import corecap.march.models.Course.Chapter;
import corecap.march.models.Course.Course;
import corecap.march.repositories.Course.CourseRepository;
import corecap.march.services.Interfaces.Cloud.CloudStorageService;
import corecap.march.services.Interfaces.Course.ChapterService;
import corecap.march.services.Interfaces.Course.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/admin/courses")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminCourseController {
    private final CourseService courseService;
    private final CloudStorageService cloudStorageService;
    private final CourseRepository courseRepository;
    private final ChapterService chapterService;

    @PostMapping
    public ResponseEntity<Course> createOrUpdateCourse(@RequestBody Course course) {
        Course savedCourse = courseService.saveCourse(course);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCourse);
    }

    @PutMapping("{courseId}/upload-pdf")
    public ResponseEntity<String> uploadCoursePdf(@PathVariable UUID courseId,
            @RequestParam("file") MultipartFile file) {
        String fileUrl = cloudStorageService.uploadFile(file);
        if (fileUrl == null) {
            return ResponseEntity.badRequest().body("PDF upload failed");
        }

        courseService.updateCoursePdf(courseId, fileUrl);
        return ResponseEntity.ok("PDF uploaded with URL: " + fileUrl);
    }

    @DeleteMapping
    public ResponseEntity<String> deleteCourse(@PathVariable UUID courseId) {
        courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course Not found."));

        courseRepository.deleteById(courseId);
        return ResponseEntity.ok("Course deleted successfully.");
    }

    @PostMapping("/{courseId}/chapters")
    public ResponseEntity<List<Chapter>> addChapters(@PathVariable UUID courseId,
            @RequestBody List<Chapter> chapters) {
        List<Chapter> savedChapters = chapterService.addChapters(courseId, chapters);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedChapters);
    }
}
