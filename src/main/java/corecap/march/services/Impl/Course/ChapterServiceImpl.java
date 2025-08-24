package corecap.march.services.Impl.Course;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import corecap.march.dtos.Course.ChapterSummaryDto;
import corecap.march.dtos.Course.ChapterViewDto;
import corecap.march.models.Course.Chapter;
import corecap.march.models.Course.Course;
import corecap.march.models.Course.UserChapterPurchase;
import corecap.march.repositories.Course.ChapterRepository;
import corecap.march.repositories.Course.UserChapterPurchaseRepository;
import corecap.march.services.Interfaces.Cloud.CloudStorageService;
import corecap.march.services.Interfaces.Course.ChapterService;
import corecap.march.services.Interfaces.Course.CourseService;
import corecap.march.services.Interfaces.Course.PDFProcessingService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ChapterServiceImpl implements ChapterService {
    private final ChapterRepository chapterRepository;
    private final CourseService courseService;
    private final PDFProcessingService pdfProcessingService;
    private final CloudStorageService cloudStorageService;
    private final UserChapterPurchaseRepository userChapterPurchaseRepository;
    private final corecap.march.repositories.Course.CourseRepository courseRepository; // if needed

    @Override
    public List<Chapter> getPublicChapters(UUID courseId) {
        return chapterRepository.findByCourseIdAndIsPublicTrue(courseId);
    }

    @Override
    public List<ChapterSummaryDto> chapterOverview(UUID courseId) {
        return chapterRepository.findProjectedByCourseId(courseId);
    }

    @Override
    public ChapterSummaryDto getChapterSummary(UUID chapterId) {
        return chapterRepository.findById(chapterId).map(chapter -> new ChapterSummaryDto(chapter.getId(),
                chapter.getTitle(), chapter.getContent(), chapter.isPublic()))
                .orElseThrow(() -> new EntityNotFoundException("Chapter not found."));
    }

    @Override
    public List<Chapter> getAllChapters(UUID userId, UUID courseId) {
        boolean hasAccess = courseService.hasUserPurchasedCourse(userId, courseId);
        if (hasAccess) {
            return chapterRepository.findByCourseId(courseId);
        }
        List<Chapter> publicChapters = chapterRepository.findByCourseIdAndIsPublicTrue(courseId);
        List<Chapter> purchasedChapters = userChapterPurchaseRepository
                .findByUser_IdAndChapter_Course_Id(userId, courseId)
                .stream()
                .map(up -> up.getChapter())
                .collect(Collectors.toList());
        Set<Chapter> combined = new HashSet<>(publicChapters);
        combined.addAll(purchasedChapters);
        return new ArrayList<>(combined);
    }

    @Override
    public Chapter getChapterByUserId(UUID userId, UUID courseId, UUID chapterId) {
        boolean hasCourseAccess = courseService.hasUserPurchasedCourse(userId, courseId);
        Chapter chapter = chapterRepository.findByCourseIdAndId(courseId, chapterId)
                .orElseThrow(() -> new RuntimeException("Chapter not found."));
        if (hasCourseAccess || chapter.isPublic()) {
            return chapter;
        } else {
            List<UserChapterPurchase> purchases = userChapterPurchaseRepository
                    .findByUser_IdAndChapter_Course_Id(userId, courseId);
            List<Chapter> purchasedChapters = purchases.stream()
                    .<Chapter>map(up -> up.getChapter())
                    .collect(Collectors.toList());

            boolean purchased = purchasedChapters.stream()
                    .anyMatch(ch -> ch.getId().equals(chapter.getId()));
            if (!purchased) {
                throw new RuntimeException("User does not have access to this chapter.");
            }
            return chapter;
        }
    }

    @Override
    public List<ChapterViewDto> getChapterList(UUID userId, UUID courseId) {
        boolean hasCourseAccess = courseService.hasUserPurchasedCourse(userId, courseId);
        List<Chapter> allChapters = chapterRepository.findByCourseId(courseId);
        List<Chapter> purchasedChapters = userChapterPurchaseRepository
                .findByUser_IdAndChapter_Course_Id(userId, courseId)
                .stream()
                .map(up -> up.getChapter())
                .collect(Collectors.toList());
        Set<UUID> purchasedChapterIds = purchasedChapters.stream().map(Chapter::getId).collect(Collectors.toSet());
        List<ChapterViewDto> chapterList = new ArrayList<>();
        for (Chapter ch : allChapters) {
            boolean accessible = hasCourseAccess || ch.isPublic() || purchasedChapterIds.contains(ch.getId());
            chapterList.add(new ChapterViewDto(ch.getChapterNumber(), ch.getTitle(), accessible));
        }
        chapterList.sort(Comparator.comparingInt(ChapterViewDto::getChapterNumber));
        return chapterList;
    }

    @Override
    public List<Chapter> addChapters(UUID courseId, List<Chapter> chapters) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course Not Found"));
        for (Chapter chapter : chapters) {
            chapter.setCourse(course);
            chapter.setUploadDate(LocalDateTime.now());
        }
        return chapterRepository.saveAll(chapters);
    }

    @Override
    public byte[] getChapterPdf(UUID userId, UUID courseId, UUID chapterId) {
        Chapter chapter = this.getChapterByUserId(userId, courseId, chapterId);
        Course course = courseService.getCourseDetails(courseId);
        String signedUrl = cloudStorageService.generateSignedUrl(course.getPdfUrl());
        byte[] pdfBytes = pdfProcessingService.downloadPdfBytes(signedUrl);

        byte[] chapterPdfBytes = pdfProcessingService.extractPages(pdfBytes, chapter.getStartPage(),
                chapter.getEndPage());

        return chapterPdfBytes;
    }

}