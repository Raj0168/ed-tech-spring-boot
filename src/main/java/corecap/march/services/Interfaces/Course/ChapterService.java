package corecap.march.services.Interfaces.Course;

import java.util.List;
import java.util.UUID;

import corecap.march.dtos.Course.ChapterSummaryDto;
import corecap.march.dtos.Course.ChapterViewDto;
import corecap.march.models.Course.Chapter;

public interface ChapterService {
    List<Chapter> getPublicChapters(UUID courseId);

    List<ChapterSummaryDto> chapterOverview(UUID courseId);

    ChapterSummaryDto getChapterSummary(UUID chapterId);

    List<Chapter> getAllChapters(UUID userId, UUID courseId);

    Chapter getChapterByUserId(UUID userId, UUID courseId, UUID chapterId);

    List<ChapterViewDto> getChapterList(UUID userId, UUID courseId);

    List<Chapter> addChapters(UUID courseId, List<Chapter> chapters);

    byte[] getChapterPdf(UUID userId, UUID courseId, UUID chapterId);
}
