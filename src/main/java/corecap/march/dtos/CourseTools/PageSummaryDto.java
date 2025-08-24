package corecap.march.dtos.CourseTools;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PageSummaryDto {
    private UUID id;
    private UUID courseId;
    private UUID chapterId;
    private int pageNumber;
    private String summary;
}
