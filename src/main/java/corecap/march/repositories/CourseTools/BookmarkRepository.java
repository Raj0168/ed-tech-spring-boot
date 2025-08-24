package corecap.march.repositories.CourseTools;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import corecap.march.dtos.CourseTools.CourseBookmarkDto;
import corecap.march.models.CourseTools.Bookmark;

public interface BookmarkRepository extends JpaRepository<Bookmark, UUID> {
        List<Bookmark> findByUserId(UUID userId);

        List<Bookmark> findByUserIdAndCourseId(UUID userId, UUID courseId);

        @Query("SELECT new corecap.march.dtos.CourseTools.CourseBookmarkDto( " +
                        "b.id, b.course.id, b.chapter.id, b.chapter.title, b.pageNumber, b.createdAt) " +
                        "FROM Bookmark b " +
                        "JOIN b.chapter c " +
                        "WHERE b.user.id = :userId AND b.course.id = :courseId")
        List<CourseBookmarkDto> findCourseBookmarks(@Param("userId") UUID userId, @Param("courseId") UUID courseId);

        List<Bookmark> findByUserIdAndCourseIdAndChapterId(UUID userId, UUID courseId, UUID chapterId);

        boolean existsByUserIdAndCourseIdAndChapterIdAndPageNumber(UUID userId, UUID courseId, UUID chapterId,
                        int pageNumber);
}