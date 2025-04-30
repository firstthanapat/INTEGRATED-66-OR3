package sit.int221.backend.dtos;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class ErrorResponse {
    private LocalDateTime timestamp;
    private String message;
    private String status;

    public ErrorResponse(String message, String status) {
        this.timestamp = LocalDateTime.now();
        this.message = message;
        this.status = status;
    }
}
