package ar.edu.itba.paw.interfaces;

import java.net.URI;

/**
 * Service for handling pagination logic and building pagination links
 */
public interface PaginationService {
    
    /**
     * Validates pagination parameters
     * @param page page number (must be >= 1)
     * @param size page size (must be between 1 and 100)
     * @return ValidationResult with errors if any
     */
    ValidationResult validatePaginationParams(int page, int size);

    /**
     * Validates pagination parameters and throws exception if invalid.
     * Use this method when you want exceptions to be handled by ExceptionMapper.
     * 
     * @param page page number (must be >= 1)
     * @param size page size (must be between 1 and 100)
     * @throws InvalidPaginationException if validation fails
     */
    void validatePaginationParamsOrThrow(int page, int size) throws ar.edu.itba.paw.interfaces.exceptions.InvalidPaginationException;
    
    /**
     * Calculates total pages based on total elements and page size
     * @param totalElements total number of elements
     * @param size page size
     * @return total number of pages (at least 1)
     */
    long calculateTotalPages(long totalElements, int size);
    
    /**
     * Creates pagination metadata (without URIs - those should be built in the controller)
     * @param page current page number
     * @param totalPages total number of pages
     * @return PaginationMetadata with page numbers
     */
    PaginationMetadata createPaginationMetadata(int page, long totalPages);
    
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
     * Pagination metadata including links and headers
     */
    class PaginationMetadata {
        private final URI firstPageUri;
        private final URI lastPageUri;
        private final URI prevPageUri;
        private final URI nextPageUri;
        private final long totalPages;
        private final int currentPage;
        private final int pageSize;
        
        public PaginationMetadata(URI firstPageUri, URI lastPageUri, URI prevPageUri, URI nextPageUri,
                                 long totalPages, int currentPage, int pageSize) {
            this.firstPageUri = firstPageUri;
            this.lastPageUri = lastPageUri;
            this.prevPageUri = prevPageUri;
            this.nextPageUri = nextPageUri;
            this.totalPages = totalPages;
            this.currentPage = currentPage;
            this.pageSize = pageSize;
        }
        
        public URI getFirstPageUri() {
            return firstPageUri;
        }
        
        public URI getLastPageUri() {
            return lastPageUri;
        }
        
        public URI getPrevPageUri() {
            return prevPageUri;
        }
        
        public URI getNextPageUri() {
            return nextPageUri;
        }
        
        public long getTotalPages() {
            return totalPages;
        }
        
        public int getCurrentPage() {
            return currentPage;
        }
        
        public int getPageSize() {
            return pageSize;
        }
    }
}

