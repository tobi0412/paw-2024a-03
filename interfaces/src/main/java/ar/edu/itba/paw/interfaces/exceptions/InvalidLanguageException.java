package ar.edu.itba.paw.interfaces.exceptions;

public class InvalidLanguageException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    private final String language;
    
    public InvalidLanguageException(String language) {
        super("Invalid language: " + language);
        this.language = language;
    }
    
    public InvalidLanguageException(String language, String message) {
        super(message);
        this.language = language;
    }
    
    public InvalidLanguageException(String language, String message, Throwable cause) {
        super(message, cause);
        this.language = language;
    }
    
    public String getLanguage() {
        return language;
    }
}
