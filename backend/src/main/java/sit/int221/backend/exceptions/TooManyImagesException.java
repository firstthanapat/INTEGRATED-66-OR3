package sit.int221.backend.exceptions;

public class TooManyImagesException extends RuntimeException {
    public TooManyImagesException(String message) {
        super(message);
    }
}

