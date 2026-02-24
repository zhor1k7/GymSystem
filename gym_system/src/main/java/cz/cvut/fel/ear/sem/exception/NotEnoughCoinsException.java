package cz.cvut.fel.ear.sem.exception;

public class NotEnoughCoinsException extends BaseException {

    public NotEnoughCoinsException() {
        super("Not enough coins");
    }

    public NotEnoughCoinsException(String message) {
        super(message);
    }

    public NotEnoughCoinsException(String message, Throwable cause) {
        super(message, cause);
    }

    public NotEnoughCoinsException(Throwable cause) {
        super(cause);
    }
}
