package corecap.march.dtos.Auth;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminRegistrationRequest {
    private String token;
    private String password;
}
