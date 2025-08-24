package corecap.march.services.Impl.Course;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import corecap.march.models.Auth.User;
import corecap.march.models.Course.Chapter;
import corecap.march.models.Course.UserChapterPurchase;
import corecap.march.repositories.Auth.UserRepository;
import corecap.march.repositories.Course.ChapterRepository;
import corecap.march.repositories.Course.UserChapterPurchaseRepository;
import corecap.march.repositories.Course.UserCoursePurchaseRepository;
import corecap.march.services.Interfaces.Course.PaymentService;
import corecap.march.services.Interfaces.Course.UserChapterPurchaseService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserChapterPurchaseServiceImpl implements UserChapterPurchaseService {
    private final UserChapterPurchaseRepository userChapterPurchaseRepository;
    private final UserCoursePurchaseRepository userCourseRepository;
    private final UserRepository userRepository;
    private final ChapterRepository chapterRepository;
    private final PaymentService paymentService;

    @Override
    public void purchaseChapter(UUID userId, UUID courseId, UUID chapterId) {
        if (userChapterPurchaseRepository.existsByUserIdAndChapterId(userId, chapterId)
                || userCourseRepository.existsByUserIdAndCourseId(userId, courseId)) {
            throw new RuntimeException("Chapter already purchased");
        }

        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new RuntimeException("Chapter not found"));
        if (!chapter.getCourse().getId().equals(courseId)) {
            throw new RuntimeException("Chapter does not belong to the specified course");
        }

        double chapterPrice = chapter.getCourse().getChapterPrice();
        boolean paymentSuccess = paymentService.processPayment(userId, courseId, chapterPrice);
        if (!paymentSuccess) {
            throw new RuntimeException("Payment failed. Please try again.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserChapterPurchase userChapterPurchase = UserChapterPurchase.builder()
                .user(user)
                .chapter(chapter)
                .purchasePrice(chapterPrice)
                .purchaseDate(LocalDateTime.now())
                .build();

        userChapterPurchaseRepository.save(userChapterPurchase);
    }
}
