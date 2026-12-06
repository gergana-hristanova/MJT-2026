package bg.sofia.uni.fmi.mjt.laundry.exception;

public class EmptyBasketException extends RuntimeException {

    public EmptyBasketException() {
    }

    public EmptyBasketException(String message) {
        super(message);
    }

    public EmptyBasketException(String message, Throwable cause) {
        super(message, cause);
    }
}
