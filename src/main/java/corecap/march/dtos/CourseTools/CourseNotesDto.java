package corecap.march.dtos.CourseTools;

import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CourseNotesDto {
    private UUID chapterId;
    private String chapterName;
    private List<PageNoteDto> notes;
}
