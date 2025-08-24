package sit.int221.backend.dtos;

import lombok.Getter;
import lombok.Setter;
import sit.int221.backend.entities.User.AccountType;

import java.time.Instant;

@Getter
@Setter
public class UserRegistrationResponse {
    private Integer id;
    private String nickname;
    private String email;
    private String fullname;
    private AccountType accountType;
    private String mobileNumber;
    private String bankAccountNumber;
    private String bankName;
    private String nationalIdNumber;
    private String nationalIdFrontPhoto;
    private String nationalIdBackPhoto;
    private Boolean isActive;
    private Instant createdOn;
    private Instant updatedOn;
}
