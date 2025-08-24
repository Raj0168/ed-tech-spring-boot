package corecap.march.dtos.Course;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ChapterSummaryDto {
    private UUID id;
    private String title;
    private String content;
    private boolean isPublic;

    public ChapterSummaryDto(String title, String content, boolean isPublic) {
        this.title = title;
        this.content = content;
        this.isPublic = isPublic;
    }

}