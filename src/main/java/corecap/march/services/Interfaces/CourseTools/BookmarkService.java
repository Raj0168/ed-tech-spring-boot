package corecap.march.services.Interfaces.CourseTools;

import java.util.List;
import java.util.UUID;

import corecap.march.dtos.CourseTools.BookmarkDto;
import corecap.march.dtos.CourseTools.CourseBookmarkDto;
import corecap.march.dtos.CourseTools.CourseNotesDto;
import corecap.march.dtos.CourseTools.PageSummaryDto;

public interface BookmarkService {
    BookmarkDto addBookmark(UUID userId, UUID courseId, UUID chapterId, int pageNumber);

    void removeBookmark(UUID userId, UUID bookmarkId);

    List<BookmarkDto> getUserBookmarks(UUID userId);

    List<CourseBookmarkDto> getBookmarksForCourse(UUID userId, UUID courseId);

    List<BookmarkDto> getBookmarksForChapter(UUID userId, UUID courseId, UUID chapterId);

    void addOrUpdatePageSummary(UUID userId, UUID courseId, UUID chapterId, int pageNumber, String summary);

    void removePageSummary(UUID userId, UUID summaryId);

    PageSummaryDto getPageSummary(UUID userId, UUID courseId, UUID chapterId, int pageNumber);

    List<CourseNotesDto> getCourseNotes(UUID userId, UUID courseId);
}
