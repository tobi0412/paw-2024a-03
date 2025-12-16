package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.PaginationService;
import org.springframework.stereotype.Service;

@Service
public class PaginationServiceImpl implements PaginationService {

    @Override
    public ValidationResult validatePaginationParams(int page, int size) {
        if (page < 1) {
            return ValidationResult.error("Page number must be greater than 0");
        }
        if (size < 1 || size > 100) {
            return ValidationResult.error("Page size must be between 1 and 100");
        }
        return ValidationResult.success();
    }

    @Override
    public long calculateTotalPages(long totalElements, int size) {
        return totalElements == 0 ? 1 : (totalElements + size - 1) / size; // Ceiling division
    }

    @Override
    public PaginationMetadata createPaginationMetadata(int page, long totalPages) {
        // Returns metadata with page numbers only
        // URIs should be built in the controller using UriInfo
        return new PaginationMetadata(null, null, null, null, totalPages, page, 0);
    }
}

