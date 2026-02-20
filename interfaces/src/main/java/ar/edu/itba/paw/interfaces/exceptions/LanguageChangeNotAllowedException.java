package ar.edu.itba.paw.interfaces.exceptions;

public class LanguageChangeNotAllowedException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public LanguageChangeNotAllowedException() {
        super("Language change not allowed");
    }

    public LanguageChangeNotAllowedException(String message) {
        super(message);
    }

    public LanguageChangeNotAllowedException(String message, Throwable cause) {
        super(message, cause);
    }
}
