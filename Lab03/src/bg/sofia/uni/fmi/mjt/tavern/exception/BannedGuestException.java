package bg.sofia.uni.fmi.mjt.tavern.exception;

public class BannedGuestException extends Exception {
    public BannedGuestException() {
        super();
    }

    public BannedGuestException(String message) {
        super(message);
    }

    public BannedGuestException(Throwable cause) {
        super(cause);
    }

    public BannedGuestException(String message, Throwable cause) {
        super(message, cause);
    }
}
