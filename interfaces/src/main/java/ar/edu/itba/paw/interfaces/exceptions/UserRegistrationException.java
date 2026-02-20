package ar.edu.itba.paw.interfaces.exceptions;

public class UserRegistrationException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public UserRegistrationException() {
        super("Error registering user");
    }

    public UserRegistrationException(String message) {
        super(message);
    }
}
