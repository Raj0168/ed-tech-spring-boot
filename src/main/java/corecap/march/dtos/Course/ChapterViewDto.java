package corecap.march.dtos.Course;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ChapterViewDto {
    private int chapterNumber;
    private String title;
    private boolean accessible;
}