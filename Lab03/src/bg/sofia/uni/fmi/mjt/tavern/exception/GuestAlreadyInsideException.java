package bg.sofia.uni.fmi.mjt.tavern.exception;

public class GuestAlreadyInsideException extends Exception {
    public GuestAlreadyInsideException() {
        super();
    }

    public GuestAlreadyInsideException(String message) {
        super(message);
    }

    public GuestAlreadyInsideException(Throwable cause) {
        super(cause);
    }

    public GuestAlreadyInsideException(String message, Throwable cause) {
        super(message, cause);
    }
}
