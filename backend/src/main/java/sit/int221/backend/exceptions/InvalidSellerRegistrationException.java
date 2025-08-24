package sit.int221.backend.exceptions;

public class InvalidSellerRegistrationException extends RuntimeException {
    public InvalidSellerRegistrationException(String message) {
        super(message);
    }
}
