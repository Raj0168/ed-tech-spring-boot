package corecap.march.services.Interfaces.Course;

import java.util.UUID;

public interface UserCoursePurchaseService {
    void purchaseCourse(UUID userId, UUID courseId);
}