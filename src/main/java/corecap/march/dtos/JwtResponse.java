package corecap.march.dtos;

import corecap.march.Enums.Gender;
import corecap.march.Enums.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class JwtResponse {
    private String token;
    private String refreshToken;
    private String message;
    private String name;
    private String email;
    private Role role;
    private String classStandard;
    private String mobile;
    private Gender gender;
    private String city;
    private String state;
}
