package sit.int221.backend.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginResponse {
    private String access_token;
    private String refresh_token;
    private String nickname;
    
    public LoginResponse(String accessToken, String refreshToken, String nickname) {
        this.access_token = accessToken;
        this.refresh_token = refreshToken;
        this.nickname = nickname;
    }
}
