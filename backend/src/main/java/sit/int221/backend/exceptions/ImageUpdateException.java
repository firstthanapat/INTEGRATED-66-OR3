package sit.int221.backend.exceptions;

public class ImageUpdateException extends RuntimeException {
    public ImageUpdateException(String message) {
        super(message);
    }
    
    public ImageUpdateException(String message, Throwable cause) {
        super(message, cause);
    }
}

