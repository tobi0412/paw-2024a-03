package ar.edu.itba.paw.interfaces.exceptions;

public class PasswordEmptyException extends InvalidPasswordException {
    private static final long serialVersionUID = 1L;

    public PasswordEmptyException() {
        super("Password cannot be empty");
    }
}
