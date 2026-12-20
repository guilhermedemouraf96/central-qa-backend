package central.qa.backend.exception;

public class ManyRequestsException extends RuntimeException {

    public ManyRequestsException(String message) {
        super(message);
    }

}
