package corecap.march.dtos.Course;

import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserPurchaseDto {
    private UUID courseId;
    private String courseTitle;
    private String courseImageUrl;
    private boolean fullCoursePurchased;
    private List<ChapterDto> purchasedChapters;
}
