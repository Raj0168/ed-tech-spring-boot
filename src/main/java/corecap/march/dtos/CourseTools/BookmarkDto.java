package corecap.march.dtos.CourseTools;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookmarkDto {
    private UUID id;
    private UUID courseId;
    private UUID chapterId;
    private int pageNumber;
    private LocalDateTime createdAt;
}
