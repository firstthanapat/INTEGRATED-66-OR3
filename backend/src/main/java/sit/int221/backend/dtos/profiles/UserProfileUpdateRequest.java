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
}


