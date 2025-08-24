package corecap.march.services.Interfaces.Course;

import java.util.UUID;

public interface PaymentService {
    boolean processPayment(UUID userId, UUID courseId, double amount);
}
