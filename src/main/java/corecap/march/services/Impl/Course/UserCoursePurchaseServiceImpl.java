package corecap.march.services.Impl.Course;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import corecap.march.models.Auth.User;
import corecap.march.models.Course.Course;
import corecap.march.models.Course.UserCoursePurchase;
import corecap.march.repositories.Auth.UserRepository;
import corecap.march.repositories.Course.CourseRepository;
import corecap.march.repositories.Course.UserCoursePurchaseRepository;
import corecap.march.services.Interfaces.Course.PaymentService;
import corecap.march.services.Interfaces.Course.UserCoursePurchaseService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class UserCoursePurchaseServiceImpl implements UserCoursePurchaseService {
    private final UserCoursePurchaseRepository userCourseRepository;
    private final PaymentService paymentService;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    @Override
    public void purchaseCourse(UUID userId, UUID courseId) {
        if (userCourseRepository.existsByUserIdAndCourseId(userId, courseId)) {
            throw new RuntimeException("User already owns this course");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        double currentPrice = course.getCoursePrice();
        boolean paymentSuccess = paymentService.processPayment(userId, courseId, currentPrice);
        if (!paymentSuccess) {
            throw new RuntimeException("Payment failed. Please try again.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserCoursePurchase userCourse = UserCoursePurchase.builder()
                .user(user)
                .course(course)
                .purchasePrice(currentPrice)
                .purchaseDate(LocalDateTime.now())
                .build();

        userCourseRepository.save(userCourse);
    }
}
