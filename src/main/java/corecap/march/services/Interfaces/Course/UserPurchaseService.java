package corecap.march.services.Interfaces.Course;

import java.util.List;
import java.util.UUID;

import corecap.march.dtos.Course.UserPurchaseDto;

public interface UserPurchaseService {
    List<UserPurchaseDto> getUserPurchases(UUID userId);
}
