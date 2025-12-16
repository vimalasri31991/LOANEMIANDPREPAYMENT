package exceptions;

public class InvalidTenorException extends RuntimeException {
    public InvalidTenorException(String msg) {
        super(msg);
    }
}
