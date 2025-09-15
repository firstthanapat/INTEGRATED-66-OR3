package sit.int221.backend.dtos.profiles;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserProfileResponse {
    private Integer id;
    private String email;
    private String fullName;
    private String userType;
    private String nickName;

    // Seller-only fields (nullable for BUYER)
    private String phoneNumber;
    private String bankName;
    private String bankAccount;
}


