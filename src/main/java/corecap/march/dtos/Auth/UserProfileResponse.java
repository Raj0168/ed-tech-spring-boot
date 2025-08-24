package corecap.march.dtos.Auth;

import corecap.march.Enums.Gender;
import corecap.march.Enums.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserProfileResponse {
    private String email;
    private Role role;
    private String name;
    private String mobile;
    private String classStandard;
    private Gender gender;
    private String city;
    private String state;
}
