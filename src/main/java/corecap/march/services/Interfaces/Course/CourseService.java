package corecap.march.services.Interfaces.Course;

import java.util.List;
import java.util.UUID;

import corecap.march.dtos.Course.CourseOverviewDto;
import corecap.march.models.Course.Course;

public interface CourseService {
    List<Course> getAllPublicCourses();

    List<Course> getAllCourses();

    Course getCourseDetails(UUID courseId);

    boolean hasUserPurchasedCourse(UUID userId, UUID courseId);

    List<Course> getUserPurchasedCourses(UUID userId);

    Course saveCourse(Course course);

    void updateCoursePdf(UUID courseId, String pdfUrl);

    byte[] getFullCoursePdf(UUID userId, UUID courseId);

    CourseOverviewDto getCourseOverview(UUID courseId, UUID userId);
}
