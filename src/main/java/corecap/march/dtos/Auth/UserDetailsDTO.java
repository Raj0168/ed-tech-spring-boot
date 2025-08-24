package corecap.march.dtos.Auth;

import corecap.march.Enums.Gender;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserDetailsDTO {
    private String name;
    private String classStandard;
    private String mobile;
    private Gender gender;
    private String city;
    private String state;
}
