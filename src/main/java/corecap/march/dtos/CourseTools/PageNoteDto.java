package corecap.march.dtos.CourseTools;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PageNoteDto {
    private int pageNumber;
    private String summary;
}
