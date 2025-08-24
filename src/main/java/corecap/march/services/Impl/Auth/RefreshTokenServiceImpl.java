package corecap.march.services.Impl.Auth;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import corecap.march.models.Auth.RefreshToken;
import corecap.march.models.Auth.User;
import corecap.march.repositories.Auth.RefreshTokenRepository;
import corecap.march.services.Interfaces.Auth.RefreshTokenService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    public final RefreshTokenRepository refreshTokenRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public RefreshToken createRefreshToken(User user, String jwtToken) {
        refreshTokenRepository.deleteByUser(user);
        entityManager.flush();
        RefreshToken token = new RefreshToken();
        token.setUser(user);
        token.setToken(jwtToken);
        token.setExpiryDate(LocalDateTime.now().plusDays(7));

        return refreshTokenRepository.save(token);
    }

    @Override
    public boolean isValid(RefreshToken token) {
        return token.getExpiryDate().isAfter(LocalDateTime.now());
    }

    @Override
    public void deleteByUser(User user) {
        if (refreshTokenRepository.existsByUser(user)) {
            refreshTokenRepository.deleteByUser(user);
        } else {
            throw new EntityNotFoundException("User not found.");
        }
    }

    @Override
    public void deleteByToken(String token) {
        refreshTokenRepository.findByToken(token)
                .ifPresent(refreshTokenRepository::delete);
    }

    @Override
    public RefreshToken getByToken(String token) {
        System.out.println("---------------------" + token);
        return refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));
    }
}
