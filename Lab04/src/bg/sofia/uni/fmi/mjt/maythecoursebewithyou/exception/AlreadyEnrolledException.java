package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception;

public class AlreadyEnrolledException extends RuntimeException {
    public AlreadyEnrolledException() {
    }

    public AlreadyEnrolledException(String message) {
        super(message);
    }

    public AlreadyEnrolledException(String message, Throwable cause) {
        super(message, cause);
    }

    public AlreadyEnrolledException(Throwable cause) {
        super(cause);
    }
}
