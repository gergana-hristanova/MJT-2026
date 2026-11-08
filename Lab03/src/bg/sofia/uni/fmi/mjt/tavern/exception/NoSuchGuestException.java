package bg.sofia.uni.fmi.mjt.tavern.exception;

public class NoSuchGuestException extends Exception {
    public NoSuchGuestException() {
        super();
    }

    public NoSuchGuestException(String message) {
        super(message);
    }

    public NoSuchGuestException(Throwable cause) {
        super(cause);
    }

    public NoSuchGuestException(String message, Throwable cause) {
        super(message, cause);
    }
}
