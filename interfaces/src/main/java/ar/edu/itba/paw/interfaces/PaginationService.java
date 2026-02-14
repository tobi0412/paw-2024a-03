package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.interfaces.exceptions.InvalidPaginationException;

public interface PaginationService {

    void validatePaginationParamsOrThrow(int page, int size) throws InvalidPaginationException;
}

