package ar.edu.itba.paw.interfaces.exceptions;

public class InvalidPasswordResetTokenException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public InvalidPasswordResetTokenException() {
        super("Invalid password reset token");
    }

    public InvalidPasswordResetTokenException(String message) {
        super(message);
    }
}
