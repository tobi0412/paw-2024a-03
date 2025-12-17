package ar.edu.itba.paw.interfaces;

/**
 * Service for handling validation logic
 */
public interface ValidationService {
    
    /**
     * Validates email availability
     * @param email email to check
     * @return true if email is available, false otherwise
     */
    boolean validateEmailAvailability(String email);
    
    /**
     * Validates that two passwords match
     * @param password password
     * @param repeatPassword repeated password
     * @return ValidationResult with errors if passwords don't match
     */
    ValidationResult validatePasswordMatch(String password, String repeatPassword);
    
    /**
     * Parses and validates price range
     * @param minPrice minimum price as string
     * @param maxPrice maximum price as string
     * @return PriceRange object with parsed values
     */
    PriceRange parsePriceRange(String minPrice, String maxPrice);
    
    /**
     * Normalizes search text (trim, null handling)
     * @param text text to normalize
     * @return normalized text or null if empty/whitespace
     */
    String normalizeSearchText(String text);
    
    /**
     * Result of validation
     */
    class ValidationResult {
        private final boolean valid;
        private final String errorMessage;
        
        public ValidationResult(boolean valid, String errorMessage) {
            this.valid = valid;
            this.errorMessage = errorMessage;
        }
        
        public boolean isValid() {
            return valid;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
        
        public static ValidationResult success() {
            return new ValidationResult(true, null);
        }
        
        public static ValidationResult error(String message) {
            return new ValidationResult(false, message);
        }
    }
    
    /**
     * Price range with min and max values
     */
    class PriceRange {
        private final int minPrice;
        private final int maxPrice;
        
        public PriceRange(int minPrice, int maxPrice) {
            this.minPrice = minPrice;
            this.maxPrice = maxPrice;
        }
        
        public int getMinPrice() {
            return minPrice;
        }
        
        public int getMaxPrice() {
            return maxPrice;
        }
    }
}




