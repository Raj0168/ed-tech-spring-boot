package corecap.march.services.Impl.Course;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

import corecap.march.dtos.Course.ChapterDto;
import corecap.march.dtos.Course.UserPurchaseDto;
import corecap.march.models.Course.Chapter;
import corecap.march.models.Course.Course;
import corecap.march.models.Course.UserChapterPurchase;
import corecap.march.models.Course.UserCoursePurchase;
import corecap.march.repositories.Course.UserChapterPurchaseRepository;
import corecap.march.repositories.Course.UserCoursePurchaseRepository;
import corecap.march.services.Interfaces.Course.UserPurchaseService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserPurchaseServiceImpl implements UserPurchaseService {
    private final UserCoursePurchaseRepository userCoursePurchaseRepository;
    private final UserChapterPurchaseRepository userChapterPurchaseRepository;

    public List<UserPurchaseDto> getUserPurchases(UUID userId) {
        List<UserCoursePurchase> fullCourses = userCoursePurchaseRepository.findByUserId(userId);

        List<UserChapterPurchase> chapterPurchases = userChapterPurchaseRepository.findByUserId(userId);

        Map<UUID, UserPurchaseDto> purchaseMap = new HashMap<>();

        for (UserCoursePurchase uc : fullCourses) {
            Course course = uc.getCourse();
            UserPurchaseDto dto = new UserPurchaseDto();
            dto.setCourseId(course.getId());
            dto.setCourseTitle(course.getTitle());
            dto.setFullCoursePurchased(true);
            dto.setCourseImageUrl(course.getCourseImageUrl());
            dto.setPurchasedChapters(Collections.emptyList());
            purchaseMap.put(course.getId(), dto);
        }

        for (UserChapterPurchase ucp : chapterPurchases) {
            Chapter chapter = ucp.getChapter();
            Course course = chapter.getCourse();

            if (purchaseMap.containsKey(course.getId()) && purchaseMap.get(course.getId()).isFullCoursePurchased()) {
                continue;
            }

            UserPurchaseDto dto = purchaseMap.getOrDefault(course.getId(), new UserPurchaseDto());

            dto.setCourseId(course.getId());
            dto.setCourseTitle(course.getTitle());
            dto.setCourseImageUrl(course.getCourseImageUrl());
            dto.setFullCoursePurchased(false);
            if (dto.getPurchasedChapters() == null) {
                dto.setPurchasedChapters(new ArrayList<>());
            }
            dto.getPurchasedChapters().add(new ChapterDto(chapter.getId(), chapter.getTitle()));
            purchaseMap.put(course.getId(), dto);
        }

        return new ArrayList<>(purchaseMap.values());
    }

}
