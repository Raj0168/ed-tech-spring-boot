package corecap.march.repositories.Auth;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import corecap.march.models.Auth.AdminInvite;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AdminInviteRepository extends JpaRepository<AdminInvite, UUID> {
    Optional<AdminInvite> findByToken(String token);
}
