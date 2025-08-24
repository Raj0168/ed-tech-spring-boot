package corecap.march.models.Auth;

import java.time.LocalDateTime;
import java.util.UUID;

import corecap.march.Enums.InviteStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminInvite {
    @Id
    @GeneratedValue
    private UUID id;

    private String email;
    private String token;
    private LocalDateTime expiryTime;

    @Enumerated(EnumType.STRING)
    private InviteStatus status;
}
