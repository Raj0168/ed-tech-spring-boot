package corecap.march.dtos.Course;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChapterAccessDto {
    private UUID chapterId;
    private String title;
    private String description;
    private boolean isPublic;
    private boolean isAccessible;
    private double chapterPrice;
}
