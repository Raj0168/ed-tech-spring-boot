package corecap.march.repositories.Course;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import corecap.march.dtos.Course.ChapterSummaryDto;
import corecap.march.models.Course.Chapter;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

public interface ChapterRepository extends JpaRepository<Chapter, UUID> {
    List<Chapter> findByCourseIdAndIsPublicTrue(UUID courseId);

    List<Chapter> findByCourseId(UUID courseId);

    Optional<Chapter> findByCourseIdAndId(UUID courseId, UUID chapterId);

    @Query("SELECT new corecap.march.dtos.Course.ChapterSummaryDto(c.id, c.title, c.content, c.isPublic) " +
            "FROM Chapter c WHERE c.course.id = :courseId ORDER BY c.chapterNumber")
            
    List<ChapterSummaryDto> findProjectedByCourseId(@Param("courseId") UUID courseId);

}