package sit.int221.backend.dtos;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;


@Getter
@Setter
public class UserRegistrationRequest {
    @NotBlank(message = "Nickname is required")
    @Size(max = 50, message = "Nickname must not exceed 50 characters")
    private String nickName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    @NotBlank(message = "Full name is required")
    @Size(min = 4, max = 100, message = "Full name must be between 4 and 100 characters")
    private String fullName;

    @NotBlank(message = "Password is required")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&/])[A-Za-z\\d@$!%*?&/]{8,}$",
        message = "Password must be at least 8 characters long and contain at least one lowercase letter, one uppercase letter, one number, and one special character"
    )
    private String password;

    @NotBlank(message = "User type is required")
    private String userType;

    // Seller specific fields
    @Size(max = 20, message = "Phone number must not exceed 20 characters")
    private String phoneNumber;

    @Size(max = 50, message = "Bank account must not exceed 50 characters")
    private String bankAccount;

    @Size(max = 100, message = "Bank name must not exceed 100 characters")
    private String bankName;

    @Size(max = 50, message = "ID card number must not exceed 50 characters")
    private String idCardNumber;

    private MultipartFile idCardImageFront;
    private MultipartFile idCardImageBack;

    // Custom setters to trim string fields
    public void setNickName(String nickName) {
        this.nickName = nickName != null ? nickName.trim() : null;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim() : null;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName != null ? fullName.trim() : null;
    }

    public void setPassword(String password) {
        // Trim password as per PBI requirement
        this.password = password != null ? password.trim() : null;
    }

    public void setUserType(String userType) {
        this.userType = userType != null ? userType.trim() : null;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber != null ? phoneNumber.trim() : null;
    }

    public void setBankAccount(String bankAccount) {
        this.bankAccount = bankAccount != null ? bankAccount.trim() : null;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName != null ? bankName.trim() : null;
    }

    public void setIdCardNumber(String idCardNumber) {
        this.idCardNumber = idCardNumber != null ? idCardNumber.trim() : null;
    }

    // Validation method for seller fields
    public boolean isValidSellerRegistration() {
        if ("SELLER".equals(userType)) {
            return phoneNumber != null && !phoneNumber.trim().isEmpty() &&
                   bankAccount != null && !bankAccount.trim().isEmpty() &&
                   bankName != null && !bankName.trim().isEmpty() &&
                   idCardNumber != null && !idCardNumber.trim().isEmpty() &&
                   idCardImageFront != null && !idCardImageFront.isEmpty() &&
                   idCardImageBack != null && !idCardImageBack.isEmpty();
        }
        return true;
    }
}
