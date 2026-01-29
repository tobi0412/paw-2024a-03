package ar.edu.itba.paw.interfaces;

public interface ValidationService {

    PriceRange parsePriceRange(String minPrice, String maxPrice);

    String normalizeSearchText(String text);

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




