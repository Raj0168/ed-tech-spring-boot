package corecap.march.repositories.Auth;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import corecap.march.models.Auth.User;
import corecap.march.models.Auth.UserDetails;
import jakarta.transaction.Transactional;

@Repository
@Transactional
public interface UserDetailsRepository extends JpaRepository<UserDetails, UUID> {
    @Transactional
    Optional<UserDetails> findByUserId(UUID userId);

    Optional<UserDetails> findByUser(User user);
}
