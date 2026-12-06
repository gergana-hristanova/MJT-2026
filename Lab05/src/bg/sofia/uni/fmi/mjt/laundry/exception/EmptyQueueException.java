package bg.sofia.uni.fmi.mjt.laundry.exception;

public class EmptyQueueException extends RuntimeException {

    public EmptyQueueException() {
    }

    public EmptyQueueException(String message) {
        super(message);
    }

    public EmptyQueueException(String message, Throwable cause) {
        super(message, cause);
    }
}
