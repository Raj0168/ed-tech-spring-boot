package corecap.march.repositories.Course;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import corecap.march.models.Course.UserCoursePurchase;

public interface UserCoursePurchaseRepository extends JpaRepository<UserCoursePurchase, UUID> {
    boolean existsByUserIdAndCourseId(UUID userId, UUID courseId);

    List<UserCoursePurchase> findByUserId(UUID userId);
}