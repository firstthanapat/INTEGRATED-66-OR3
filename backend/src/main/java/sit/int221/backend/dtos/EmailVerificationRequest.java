package sit.int221.backend.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmailVerificationRequest {
    private String jwtToken;
}
