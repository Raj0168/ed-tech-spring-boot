package corecap.march.services.Impl.Course;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import corecap.march.dtos.Course.ChapterAccessDto;
import corecap.march.dtos.Course.CourseOverviewDto;
import corecap.march.models.Course.Course;
import corecap.march.repositories.Course.ChapterRepository;
import corecap.march.repositories.Course.CourseRepository;
import corecap.march.repositories.Course.UserChapterPurchaseRepository;
import corecap.march.repositories.Course.UserCoursePurchaseRepository;
import corecap.march.services.Interfaces.Cloud.CloudStorageService;
import corecap.march.services.Interfaces.Course.CourseService;
import corecap.march.services.Interfaces.Course.PDFProcessingService;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {
    private final CourseRepository courseRepository;
    private final UserCoursePurchaseRepository userCourseRepository;
    private final PDFProcessingService pdfProcessingService;
    private final CloudStorageService cloudStorageService;
    private final ChapterRepository chapterRepository;
    private final UserChapterPurchaseRepository userChapterPurchaseRepository;

    @Override
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    @Override
    public List<Course> getAllPublicCourses() {
        return courseRepository.findByIsPublicTrue();
    }

    @Override
    public Course getCourseDetails(UUID courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
    }

    @Override
    public boolean hasUserPurchasedCourse(UUID userId, UUID courseId) {
        return userCourseRepository.existsByUserIdAndCourseId(userId, courseId);
    }

    @Override
    public List<Course> getUserPurchasedCourses(UUID userId) {
        return courseRepository.findAll()
                .stream()
                .filter(course -> hasUserPurchasedCourse(userId, course.getId()))
                .toList();
    }

    @Override
    public Course saveCourse(Course course) {
        return courseRepository.save(course);
    }

    @Override
    public void updateCoursePdf(UUID courseID, String pdfUrl) {
        Course course = getCourseDetails(courseID);
        course.setPdfUrl(pdfUrl);
        courseRepository.save(course);
    }

    @Override
    public byte[] getFullCoursePdf(UUID userId, UUID courseId) {
        Course course = getCourseDetails(courseId);

        if (!course.isPublic() && (userId == null || !hasUserPurchasedCourse(userId, courseId))) {
            throw new RuntimeException("Access denied to full course PDF.");
        }

        String signedUrl = cloudStorageService.generateSignedUrl(course.getPdfUrl());

        byte[] res = pdfProcessingService.downloadPdfBytes(signedUrl);
        System.out.println(res);
        return res;
    }

    @Override
    public CourseOverviewDto getCourseOverview(UUID courseId, UUID userId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        boolean hasPurchasedCourse = userCourseRepository.existsByUserIdAndCourseId(userId, courseId);

        List<ChapterAccessDto> chapterDtos = chapterRepository.findProjectedByCourseId(courseId)
                .stream()
                .map(chapter -> {
                    boolean hasPurchasedChapter = userChapterPurchaseRepository.existsByUserIdAndChapterId(userId,
                            chapter.getId());
                    boolean isAccessible = chapter.isPublic() || hasPurchasedChapter || hasPurchasedCourse;

                    return new ChapterAccessDto(
                            chapter.getId(),
                            chapter.getTitle(),
                            chapter.getContent(),
                            chapter.isPublic(),
                            isAccessible,
                            course.getChapterPrice());
                })
                .collect(Collectors.toList());

        return new CourseOverviewDto(
                course.getId(),
                course.getTitle(),
                course.getDescription(),
                course.getCourseImageUrl(),
                course.isPublic(),
                course.isPublic() || hasPurchasedCourse,
                course.getCoursePrice(),
                chapterDtos);
    }
}
