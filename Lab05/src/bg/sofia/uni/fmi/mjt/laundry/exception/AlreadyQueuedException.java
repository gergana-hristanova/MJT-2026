package bg.sofia.uni.fmi.mjt.laundry.exception;

public class AlreadyQueuedException extends RuntimeException {

    public AlreadyQueuedException() {
    }

    public AlreadyQueuedException(String message) {
        super(message);
    }

    public AlreadyQueuedException(String message, Throwable cause) {
        super(message, cause);
    }
}
