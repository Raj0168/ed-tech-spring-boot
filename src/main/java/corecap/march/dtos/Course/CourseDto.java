package corecap.march.dtos.Course;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CourseDto {
    private UUID id;
    private String title;
    private String description;
    private boolean isPublic;
    private double chapterPrice;
    private double coursePrice;
    private String pdfUrl;
    private String courseImageUrl;
}
