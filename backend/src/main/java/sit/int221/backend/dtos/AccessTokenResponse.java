package sit.int221.backend.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccessTokenResponse {
    private String access_token;
    
    public AccessTokenResponse(String accessToken) {
        this.access_token = accessToken;
    }
}