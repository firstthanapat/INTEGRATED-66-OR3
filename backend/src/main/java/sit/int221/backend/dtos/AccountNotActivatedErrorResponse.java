package sit.int221.backend.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccountNotActivatedErrorResponse {
    private int status;
    private String error;
    private String message;
    private String path;
    
    public AccountNotActivatedErrorResponse(int status, String error, String message, String path) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }
}
