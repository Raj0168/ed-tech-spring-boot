package corecap.march.services.Impl.CourseTools;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import corecap.march.dtos.CourseTools.BookmarkDto;
import corecap.march.dtos.CourseTools.CourseBookmarkDto;
import corecap.march.dtos.CourseTools.CourseNotesDto;
import corecap.march.dtos.CourseTools.PageNoteDto;
import corecap.march.dtos.CourseTools.PageSummaryDto;
import corecap.march.models.Auth.User;
import corecap.march.models.Course.Chapter;
import corecap.march.models.Course.Course;
import corecap.march.models.CourseTools.Bookmark;
import corecap.march.models.CourseTools.PageSummary;
import corecap.march.repositories.Auth.UserRepository;
import corecap.march.repositories.Course.ChapterRepository;
import corecap.march.repositories.Course.CourseRepository;
import corecap.march.repositories.CourseTools.BookmarkRepository;
import corecap.march.repositories.CourseTools.PageSummaryRepository;
import corecap.march.services.Interfaces.CourseTools.BookmarkService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookmarkServiceImpl implements BookmarkService {

        private final BookmarkRepository bookmarkRepository;
        private final UserRepository userRepository;
        private final CourseRepository courseRepository;
        private final ChapterRepository chapterRepository;
        private final PageSummaryRepository pageSummaryRepository;

        @Override
        public BookmarkDto addBookmark(UUID userId, UUID courseId, UUID chapterId, int pageNumber) {
                User user = userRepository.findById(userId)
                                .orElseThrow(() -> new RuntimeException("User not found."));
                Course course = courseRepository.findById(courseId)
                                .orElseThrow(() -> new RuntimeException("Course not found."));
                Chapter chapter = chapterRepository.findById(chapterId)
                                .orElseThrow(() -> new RuntimeException("Chapter not found."));

                if (bookmarkRepository.existsByUserIdAndCourseIdAndChapterIdAndPageNumber(userId, courseId, chapterId,
                                pageNumber)) {
                        throw new RuntimeException("Bookmark already exists.");
                }

                Bookmark bookmark = Bookmark.builder()
                                .user(user)
                                .course(course)
                                .chapter(chapter)
                                .pageNumber(pageNumber)
                                .createdAt(LocalDateTime.now())
                                .build();

                Bookmark savedBookmark = bookmarkRepository.save(bookmark);
                return mapToDto(savedBookmark);
        }

        @Override
        public void removeBookmark(UUID userId, UUID bookmarkId) {
                Bookmark bookmark = bookmarkRepository.findById(bookmarkId)
                                .orElseThrow(() -> new RuntimeException("Bookmark not found."));
                if (!bookmark.getUser().getId().equals(userId)) {
                        throw new RuntimeException("Unauthorized to delete this bookmark.");
                }
                bookmarkRepository.delete(bookmark);
        }

        @Override
        public void removePageSummary(UUID userId, UUID summaryId) {
                PageSummary summary = pageSummaryRepository.findById(summaryId)
                                .orElseThrow(() -> new RuntimeException("Page Summary Not Found"));
                if (!summary.getUser().getId().equals(userId)) {
                        throw new RuntimeException("Unauthorized user");
                }
                pageSummaryRepository.delete(summary);
        }

        @Override
        public List<BookmarkDto> getUserBookmarks(UUID userId) {
                return bookmarkRepository.findByUserId(userId)
                                .stream()
                                .map(this::mapToDto)
                                .collect(Collectors.toList());
        }

        @Override
        public List<CourseBookmarkDto> getBookmarksForCourse(UUID userId, UUID courseId) {
                return bookmarkRepository.findCourseBookmarks(userId, courseId);
        }

        @Override
        public List<BookmarkDto> getBookmarksForChapter(UUID userId, UUID courseId, UUID chapterId) {
                return bookmarkRepository.findByUserIdAndCourseIdAndChapterId(userId, courseId, chapterId)
                                .stream()
                                .map(this::mapToDto)
                                .collect(Collectors.toList());
        }

        private BookmarkDto mapToDto(Bookmark bookmark) {
                return BookmarkDto.builder()
                                .id(bookmark.getId())
                                .courseId(bookmark.getCourse().getId())
                                .chapterId(bookmark.getChapter().getId())
                                .pageNumber(bookmark.getPageNumber())
                                .createdAt(bookmark.getCreatedAt())
                                .build();
        }

        //
        // PAGE SUMMARY/NOTES
        //

        @Override
        public void addOrUpdatePageSummary(UUID userId, UUID courseId, UUID chapterId, int pageNumber, String summary) {
                User user = userRepository.findById(userId)
                                .orElseThrow(() -> new RuntimeException("User not found."));

                Course course = courseRepository.findById(courseId)
                                .orElseThrow(() -> new RuntimeException("Course not found."));

                Chapter chapter = chapterRepository.findById(chapterId)
                                .orElseThrow(() -> new RuntimeException("Chapter not found."));

                PageSummary pageSummary = pageSummaryRepository
                                .findByUserAndCourseAndChapterAndPageNumber(user, course, chapter, pageNumber)
                                .orElse(new PageSummary());

                pageSummary.setUser(user);
                pageSummary.setCourse(course);
                pageSummary.setChapter(chapter);
                pageSummary.setPageNumber(pageNumber);
                pageSummary.setSummary(summary);

                pageSummaryRepository.save(pageSummary);
        }

        @Override
        public PageSummaryDto getPageSummary(UUID userId, UUID courseId, UUID chapterId, int pageNumber) {
                User user = userRepository.findById(userId)
                                .orElseThrow(() -> new NoSuchElementException("User not found."));
                Course course = courseRepository.findById(courseId)
                                .orElseThrow(() -> new NoSuchElementException("Course not found."));
                Chapter chapter = chapterRepository.findById(chapterId)
                                .orElseThrow(() -> new NoSuchElementException("Chapter not found."));

                return pageSummaryRepository
                                .findByUserAndCourseAndChapterAndPageNumber(user, course, chapter, pageNumber)
                                .map(summary -> new PageSummaryDto(
                                                summary.getId(),
                                                summary.getCourse().getId(),
                                                summary.getChapter().getId(),
                                                summary.getPageNumber(),
                                                summary.getSummary()))
                                .orElse(null);
        }

        @Override
        public List<CourseNotesDto> getCourseNotes(UUID userId, UUID courseId) {
                List<PageSummary> summaries = pageSummaryRepository.findByUserIdAndCourseId(userId, courseId);

                Map<UUID, CourseNotesDto> grouped = new LinkedHashMap<>();

                for (PageSummary summary : summaries) {
                        UUID chapterId = summary.getChapter().getId();
                        String chapterTitle = summary.getChapter().getTitle();

                        grouped.putIfAbsent(chapterId, new CourseNotesDto(chapterId, chapterTitle, new ArrayList<>()));

                        grouped.get(chapterId).getNotes().add(new PageNoteDto(
                                        summary.getPageNumber(),
                                        summary.getSummary()));
                }

                return new ArrayList<>(grouped.values());
        }

}
