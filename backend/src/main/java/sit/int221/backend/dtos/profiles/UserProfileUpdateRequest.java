package sit.int221.backend.dtos.profiles;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserProfileUpdateRequest {
    // Requirements: Buyer can edit nickname and fullname only; email is read-only.
    // Seller can edit nickname, fullname, email, password like buyer, but phone/bank/id fields are not edited here.

    @NotBlank
    private String nickName;

    @NotBlank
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


