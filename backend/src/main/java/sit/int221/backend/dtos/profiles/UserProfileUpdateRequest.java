package sit.int221.backend.dtos.profiles;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserProfileUpdateRequest {
    // Requirements: Buyer can edit nickname and fullname only; email is read-only.
    // Seller can edit nickname, fullname, email, password like buyer, but phone/bank/id fields are not edited here.

    @NotBlank(message = "Nickname is required")
    @Size(min = 1, max = 50, message = "Nickname must be 1-50 characters long")
    @Pattern(regexp = "^[a-zA-Z0-9_\\-\\s]+$", message = "Nickname can only contain letters, numbers, spaces, hyphens, and underscores")
    private String nickName;

    @NotBlank(message = "Full name is required")
    @Size(min = 4, max = 40, message = "Full name must be 4-40 characters long")
    @Pattern(regexp = "^[a-zA-Z\\s\\u0E00-\\u0E7F]+$", message = "Full name can only contain letters and spaces")
    private String fullName;

    // Read-only at FE; kept for safety if future changes but ignored in service for updates
    @Email
    private String email;

    // Custom setters to trim string fields
    public void setNickName(String nickName) {
        this.nickName = nickName != null ? nickName.trim() : null;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName != null ? fullName.trim() : null;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim() : null;
    }
}


