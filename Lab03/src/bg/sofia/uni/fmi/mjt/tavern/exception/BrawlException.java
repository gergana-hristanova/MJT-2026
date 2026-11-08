package bg.sofia.uni.fmi.mjt.tavern.exception;

public class BrawlException extends Exception {
    public BrawlException() {
        super();
    }

    public BrawlException(String message) {
        super(message);
    }

    public BrawlException(Throwable cause) {
        super(cause);
    }

    public BrawlException(String message, Throwable cause) {
        super(message, cause);
    }
}
