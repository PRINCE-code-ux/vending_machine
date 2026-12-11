package exceptions;

public class InvalidCardException extends PaymentException {
    public InvalidCardException() {
        super();
    }

    public InvalidCardException(String message) {
        super(message);
    }
}
