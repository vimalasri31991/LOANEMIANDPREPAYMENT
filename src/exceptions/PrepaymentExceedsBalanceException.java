package exceptions;

public class PrepaymentExceedsBalanceException extends RuntimeException {
    public PrepaymentExceedsBalanceException(String msg) {
        super(msg);
    }
}
