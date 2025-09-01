package sit.int221.backend.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 50, message = "Email must not exceed 50 characters")
    private String email;
    
    @NotBlank(message = "Password is required")
    @Size(max = 14, message = "Password must not exceed 14 characters")
    private String password;
    
    // Custom setters to trim string fields
    public void setEmail(String email) {
        this.email = email != null ? email.trim() : null;
    }
    
    public void setPassword(String password) {
        // Do not trim password - preserve user's exact input for security
        this.password = password;
    }
}
