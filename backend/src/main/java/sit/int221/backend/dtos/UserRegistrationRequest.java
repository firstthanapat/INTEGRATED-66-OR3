package sit.int221.backend.dtos;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import sit.int221.backend.entities.User.AccountType;

@Getter
@Setter
public class UserRegistrationRequest {
    @NotBlank(message = "Nickname is required")
    @Size(max = 50, message = "Nickname must not exceed 50 characters")
    private String nickname;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    @NotBlank(message = "Password is required")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
        message = "Password must be at least 8 characters long and contain at least one lowercase letter, one uppercase letter, one number, and one special character"
    )
    private String password;

    @NotBlank(message = "Full name is required")
    @Size(min = 4, max = 40, message = "Full name must be between 4 and 40 characters")
    private String fullname;

    @NotNull(message = "Account type is required")
    private AccountType accountType;

    // Seller specific fields
    @Size(max = 20, message = "Mobile number must not exceed 20 characters")
    private String mobileNumber;

    @Size(max = 50, message = "Bank account number must not exceed 50 characters")
    private String bankAccountNumber;

    @Size(max = 100, message = "Bank name must not exceed 100 characters")
    private String bankName;

    @Size(max = 50, message = "National ID number must not exceed 50 characters")
    private String nationalIdNumber;

    private String nationalIdFrontPhoto;
    private String nationalIdBackPhoto;

    // Validation method for seller fields
    public boolean isValidSellerRegistration() {
        if (accountType == AccountType.SELLER) {
            return mobileNumber != null && !mobileNumber.trim().isEmpty() &&
                   bankAccountNumber != null && !bankAccountNumber.trim().isEmpty() &&
                   bankName != null && !bankName.trim().isEmpty() &&
                   nationalIdNumber != null && !nationalIdNumber.trim().isEmpty() &&
                   nationalIdFrontPhoto != null && !nationalIdFrontPhoto.trim().isEmpty() &&
                   nationalIdBackPhoto != null && !nationalIdBackPhoto.trim().isEmpty();
        }
        return true;
    }
}
