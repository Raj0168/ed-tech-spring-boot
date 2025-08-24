package corecap.march.services.Interfaces.Course;

import java.util.UUID;

public interface UserChapterPurchaseService {
    void purchaseChapter(UUID userId, UUID courseId, UUID chapterId);
}