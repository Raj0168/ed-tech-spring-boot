package corecap.march.repositories.Auth;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import corecap.march.models.Auth.RefreshToken;
import corecap.march.models.Auth.User;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    Optional<RefreshToken> findByToken(String token);

    void deleteByUser(User user);

    boolean existsByUser(User user);

    void deleteByToken(String token);
}
