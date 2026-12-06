package bg.sofia.uni.fmi.mjt.laundry.exception;

public class BasketOverloadedException extends RuntimeException {

    public BasketOverloadedException() {
    }

    public BasketOverloadedException(String message) {
        super(message);
    }

    public BasketOverloadedException(String message, Throwable cause) {
        super(message, cause);
    }
}
