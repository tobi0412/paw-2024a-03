package ar.edu.itba.paw.interfaces.exceptions;

public class PasswordTooShortException extends InvalidPasswordException {
    private static final long serialVersionUID = 1L;

    public PasswordTooShortException() {
        super("Password too short");
    }
}
