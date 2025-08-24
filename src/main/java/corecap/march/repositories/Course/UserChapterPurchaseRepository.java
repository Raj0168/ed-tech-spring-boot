package corecap.march.repositories.Course;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import corecap.march.models.Course.UserChapterPurchase;

public interface UserChapterPurchaseRepository extends JpaRepository<UserChapterPurchase, UUID> {
    boolean existsByUserIdAndChapterId(UUID userId, UUID chapterId);

    List<UserChapterPurchase> findByUser_IdAndChapter_Course_Id(UUID userId, UUID courseId);

    List<UserChapterPurchase> findByUserId(UUID userId);
}