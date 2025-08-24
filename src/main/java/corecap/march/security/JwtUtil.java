package corecap.march.security;

import java.security.Key;
import java.time.Duration;
import java.util.Base64;
import java.util.Date;
import java.util.function.Function;

import org.springframework.stereotype.Component;

import io.github.cdimascio.dotenv.Dotenv;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    private static final Dotenv dotenv = Dotenv.load();

    private static final String ENV_SECRET_KEY = dotenv.get("SECRET_KEY");
    private static final String ENV_SECRET_KEY_REFRESH = dotenv.get("REFRESH_SECRET_KEY");
    private static final String SECRET_KEY = Base64.getEncoder().encodeToString(ENV_SECRET_KEY.getBytes());
    private static final String REFRESH_SECRET_KEY = Base64.getEncoder()
            .encodeToString(ENV_SECRET_KEY_REFRESH.getBytes());

    private static final long EXPIRATION_TIME = 86400000;

    private static final long refreshTokenExpiration = 1000 * 60 * 60 * 24 * 7;

    private final Key key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET_KEY));

    private final Key refresh_key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(REFRESH_SECRET_KEY));

    public String generateToken(String email) {
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateRefreshToken(String email) {
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + refreshTokenExpiration))
                .signWith(refresh_key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateTokenWithTime(String email, Duration duration) {
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + duration.toMillis()))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public boolean validateToken(String token, String email) {
        return extractEmail(token).equals(email) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claimsResolver.apply(claims);
    }
}
