package corecap.march.dtos.Course;

import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CourseOverviewDto {
    private UUID id;
    private String title;
    private String description;
    private String courseImageUrl;
    private boolean isPublic;
    private boolean isAccessible;
    private double coursePrice;
    private List<ChapterAccessDto> chapters;
}
