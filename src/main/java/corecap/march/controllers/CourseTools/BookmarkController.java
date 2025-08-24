package corecap.march.controllers.CourseTools;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import corecap.march.dtos.CourseTools.BookmarkDto;
import corecap.march.dtos.CourseTools.BookmarkRequest;
import corecap.march.dtos.CourseTools.CourseBookmarkDto;
import corecap.march.dtos.CourseTools.CourseNotesDto;
import corecap.march.dtos.CourseTools.PageSummaryDto;
import corecap.march.dtos.CourseTools.PageSummaryRequest;
import corecap.march.security.UserPrincipal;
import corecap.march.services.Interfaces.CourseTools.BookmarkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/bookmarks")
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
public class BookmarkController {
    private final BookmarkService bookmarkService;

    @PostMapping
    public ResponseEntity<BookmarkDto> addBookmark(@AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestBody @Valid BookmarkRequest request) {
        UUID userId = userPrincipal.getId();

        BookmarkDto bookmark = bookmarkService.addBookmark(userId, request.getCourseId(), request.getChapterId(),
                request.getPageNumber());

        return ResponseEntity.status(HttpStatus.CREATED).body(bookmark);
    }

    @DeleteMapping("/{bookmarkId}")
    public ResponseEntity<String> removeBookmark(@AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable UUID bookmarkId) {
        UUID userId = userPrincipal.getId();

        bookmarkService.removeBookmark(userId, bookmarkId);

        return ResponseEntity.ok().body("Bookmark removed.");
    }

    @GetMapping
    public ResponseEntity<List<BookmarkDto>> getUserBookmarks(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        UUID userId = userPrincipal.getId();
        List<BookmarkDto> bookmarks = bookmarkService.getUserBookmarks(userId);
        return ResponseEntity.ok(bookmarks);
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<CourseBookmarkDto>> getBookmarksForCourse(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable UUID courseId) {
        UUID userId = userPrincipal.getId();
        List<CourseBookmarkDto> bookmarks = bookmarkService.getBookmarksForCourse(userId, courseId);
        return ResponseEntity.ok(bookmarks);
    }

    @GetMapping("/course/{courseId}/chapter/{chapterId}")
    public ResponseEntity<List<BookmarkDto>> getBookmarksForChapter(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable UUID courseId,
            @PathVariable UUID chapterId) {
        UUID userId = userPrincipal.getId();
        List<BookmarkDto> bookmarks = bookmarkService.getBookmarksForChapter(userId, courseId, chapterId);
        return ResponseEntity.ok(bookmarks);
    }

    @PostMapping("/summary")
    public ResponseEntity<String> addPageSummary(@AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestBody @Valid PageSummaryRequest request) {
        UUID userId = userPrincipal.getId();
        bookmarkService.addOrUpdatePageSummary(userId, request.getCourseId(), request.getChapterId(),
                request.getPageNumber(), request.getSummary());
        return ResponseEntity.status(HttpStatus.CREATED).body("Page summary saved.");
    }

    @DeleteMapping("/summary/{summaryId}")
    public ResponseEntity<String> removePageSummary(@AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable UUID summaryId) {
        UUID userId = userPrincipal.getId();

        bookmarkService.removePageSummary(userId, summaryId);
        return ResponseEntity.ok().body("Page summary removed");
    }

    @GetMapping("/summary")
    public ResponseEntity<?> getPageSummary(@AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam UUID courseId,
            @RequestParam UUID chapterId,
            @RequestParam int pageNumber) {
        UUID userId = userPrincipal.getId();

        try {
            PageSummaryDto summary = bookmarkService.getPageSummary(userId, courseId, chapterId, pageNumber);
            return ResponseEntity.ok(summary != null ? summary : new HashMap<>()); // ✅ empty 200 OK
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Unexpected error."));
        }
    }

    @GetMapping("/summary/course/{courseId}")
    public ResponseEntity<List<CourseNotesDto>> getCourseNotes(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable UUID courseId) {
        UUID userId = userPrincipal.getId();
        List<CourseNotesDto> courseNotes = bookmarkService.getCourseNotes(userId, courseId);
        return ResponseEntity.ok(courseNotes);
    }

}
