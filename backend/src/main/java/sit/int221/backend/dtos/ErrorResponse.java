package sit.int221.backend.dtos;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ErrorResponse {
    private LocalDateTime timestamp;
    private String message;
    private String status;

    public ErrorResponse(int statusCode, String message) {
        this.timestamp = LocalDateTime.now();
        this.status    = String.valueOf(statusCode);
        this.message   = message;
    }
    
}
