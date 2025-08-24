package corecap.march.dtos.CourseTools;

import java.util.UUID;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookmarkRequest {
    @NotNull
    private UUID courseId;

    @NotNull
    private UUID chapterId;

    @Min(1)
    private int pageNumber;
}
