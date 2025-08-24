package corecap.march.controllers.Courses;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import corecap.march.dtos.Course.CourseOverviewDto;
import corecap.march.models.Course.Course;
import corecap.march.security.UserPrincipal;
import corecap.march.services.Interfaces.Course.CourseService;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {
    private final CourseService courseService;

    @GetMapping("/public")
    public ResponseEntity<List<Course>> getPublicCourses(@RequestParam String param) {
        return ResponseEntity.ok(courseService.getAllCourses());
    }

    @GetMapping("{courseId}/details")
    public ResponseEntity<Course> getCourseDetails(@PathVariable UUID courseId) {
        return ResponseEntity.ok(courseService.getCourseDetails(courseId));
    }

    @GetMapping("/my-courses")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Course>> getUserCourses(@AuthenticationPrincipal UserPrincipal userPrincipal) {

        UUID userId = userPrincipal.getId();
        return ResponseEntity.ok(courseService.getUserPurchasedCourses(userId));
    }

    @GetMapping("/overview/{courseId}")
    public ResponseEntity<CourseOverviewDto> getCourseOverview(
            @PathVariable UUID courseId,
            @AuthenticationPrincipal UserPrincipal userDetails) {

        UUID userId = userDetails.getId();
        CourseOverviewDto courseOverview = courseService.getCourseOverview(courseId, userId);
        return ResponseEntity.ok(courseOverview);
    }
}