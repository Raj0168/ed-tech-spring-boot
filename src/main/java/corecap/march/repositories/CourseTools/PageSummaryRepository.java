package corecap.march.repositories.CourseTools;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import corecap.march.models.Auth.User;
import corecap.march.models.Course.Chapter;
import corecap.march.models.Course.Course;
import corecap.march.models.CourseTools.PageSummary;

public interface PageSummaryRepository extends JpaRepository<PageSummary, UUID> {
    Optional<PageSummary> findByUserAndCourseAndChapterAndPageNumber(User user, Course course, Chapter chapter,
            int pageNumber);

    List<PageSummary> findByUserIdAndCourseId(UUID userId, UUID courseId);
}