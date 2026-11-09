package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception;

public class CourseNotEnlistedException extends RuntimeException {
    public CourseNotEnlistedException() {
    }

    public CourseNotEnlistedException(String message) {
        super(message);
    }

    public CourseNotEnlistedException(String message, Throwable cause) {
        super(message, cause);
    }

    public CourseNotEnlistedException(Throwable cause) {
        super(cause);
    }
}
