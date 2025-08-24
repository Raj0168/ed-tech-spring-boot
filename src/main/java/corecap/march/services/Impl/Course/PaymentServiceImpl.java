package corecap.march.services.Impl.Course;

import java.util.UUID;

import org.springframework.stereotype.Service;

import corecap.march.services.Interfaces.Course.PaymentService;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class PaymentServiceImpl implements PaymentService{
    
    @Override
    public boolean processPayment(UUID userId, UUID courseId, double amount) {
        return true;
    }
}
