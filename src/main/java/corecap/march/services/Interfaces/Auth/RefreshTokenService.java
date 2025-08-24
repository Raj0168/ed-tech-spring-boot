package corecap.march.services.Interfaces.Auth;

import corecap.march.models.Auth.RefreshToken;
import corecap.march.models.Auth.User;

public interface RefreshTokenService {
    RefreshToken createRefreshToken(User user, String token);

    boolean isValid(RefreshToken token);

    void deleteByUser(User user);

    RefreshToken getByToken(String token);

    void deleteByToken(String token);
}
