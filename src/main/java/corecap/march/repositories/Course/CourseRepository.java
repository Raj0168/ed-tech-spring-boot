package corecap.march.repositories.Course;

import org.springframework.data.jpa.repository.JpaRepository;

import corecap.march.models.Course.Course;

import java.util.UUID;
import java.util.List;

public interface CourseRepository extends JpaRepository<Course, UUID> {
    List<Course> findByIsPublicTrue(); 
}
