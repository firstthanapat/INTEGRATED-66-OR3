package sit.int221.backend.exceptions;

public class DuplicateBrandNameException extends RuntimeException {
    public DuplicateBrandNameException(String message) {
        super(message);
    }
}