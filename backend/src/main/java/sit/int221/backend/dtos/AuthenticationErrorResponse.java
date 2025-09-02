package sit.int221.backend.dtos;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthenticationErrorResponse {
    private String timestamp;
    private int status;
    private String error;
    private String message;
    private String path;

    public AuthenticationErrorResponse(int status, String error, String message, String path) {
        this.timestamp = LocalDateTime.now()
            .atZone(ZoneId.of("Asia/Bangkok"))
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX"));
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }
}
