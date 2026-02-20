package ar.edu.itba.paw.interfaces.exceptions;

public class PasswordMismatchException extends InvalidPasswordException {
    private static final long serialVersionUID = 1L;

    public PasswordMismatchException() {
        super("Passwords do not match");
    }
}
