package corecap.march.dtos.CourseTools;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PageSummaryRequest {
    private UUID courseId;
    private UUID chapterId;
    private int pageNumber;

    @NotBlank(message = "Summary cannot be empty.")
    @Size(max = 200, message = "Summary must be within 200 characters.")
    private String summary;
}
