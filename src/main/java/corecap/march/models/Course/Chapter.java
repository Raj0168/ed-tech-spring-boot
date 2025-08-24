package corecap.march.models.Course;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
public class    Chapter {
    @Id
    @GeneratedValue
    private UUID id;

    private String title;

    private String content;

    private boolean isPublic;

    private int startPage;

    private int endPage;

    private int chapterOrder;

    private int chapterNumber;

    private LocalDateTime uploadDate;

    @ManyToOne
    @JoinColumn(name = "course_id")
    private Course course;
}