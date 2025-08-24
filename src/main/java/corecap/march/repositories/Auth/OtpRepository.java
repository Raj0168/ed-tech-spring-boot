package corecap.march.repositories.Auth;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import corecap.march.models.Auth.OtpEntity;

@Repository
public interface OtpRepository extends JpaRepository<OtpEntity, UUID> {
    Optional<OtpEntity> findByEmail(String email);
    void deleteByEmail(String email);
}
