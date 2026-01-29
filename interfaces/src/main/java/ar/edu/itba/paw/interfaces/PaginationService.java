package ar.edu.itba.paw.interfaces;

public interface PaginationService {

    void validatePaginationParamsOrThrow(int page, int size) throws ar.edu.itba.paw.interfaces.exceptions.InvalidPaginationException;
}

