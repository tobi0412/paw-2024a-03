package ar.edu.itba.paw.interfaces.exceptions;

public class UserAlreadyChefException extends RuntimeException {
    public UserAlreadyChefException(int userId) {
        super("User with ID " + userId + " is already a chef");
    }

    public UserAlreadyChefException(String message) {
        super(message);
    }

    public UserAlreadyChefException(String message, Throwable cause) {
        super(message, cause);
    }
}

