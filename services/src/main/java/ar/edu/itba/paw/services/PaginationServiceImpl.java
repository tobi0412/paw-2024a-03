package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.PaginationService;
import ar.edu.itba.paw.interfaces.exceptions.InvalidPaginationException;
import org.springframework.stereotype.Service;

@Service
public class PaginationServiceImpl implements PaginationService {


    @Override
    public void validatePaginationParamsOrThrow(int page, int size) throws InvalidPaginationException {
        if (page < 1) {
            throw new InvalidPaginationException("Page number must be greater than 0");
        }
        if (size < 1 || size > 100) {
            throw new InvalidPaginationException("Page size must be between 1 and 100");
        }
    }

}

