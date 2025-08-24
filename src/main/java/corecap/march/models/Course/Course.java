package corecap.march.models.Course;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
public class Course {
    @Id
    @GeneratedValue
    private UUID id;

    private String title;

    private String description;

    private boolean isPublic;

    private double chapterPrice;

    private double coursePrice;

    private String pdfUrl;

    private String courseImageUrl;
}
