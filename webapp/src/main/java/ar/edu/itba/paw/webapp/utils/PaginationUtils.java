package ar.edu.itba.paw.webapp.utils;

import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;
import java.util.function.Consumer;

public class PaginationUtils {

    private static long calculateTotalPages(long totalElements, int size) {
        if (size <= 0) {
            return 0;
        }
        return (totalElements + size - 1) / size; // Ceiling division
    }

    public static <T> Response.ResponseBuilder buildPaginatedResponse(
            UriInfo uriInfo,
            List<T> items,
            long totalElements,
            int page,
            int size,
            Consumer<UriBuilder> baseUriCustomizer) {
        
        long totalPages = calculateTotalPages(totalElements, size);
        
        UriBuilder baseUri = uriInfo.getRequestUriBuilder().replaceQueryParam("page");
        
        if (baseUriCustomizer != null) {
            baseUriCustomizer.accept(baseUri);
        }
        
        URI firstPageUri = baseUri.clone().queryParam("page", 1).build();
        URI lastPageUri = baseUri.clone().queryParam("page", Math.max(1, totalPages)).build();
        
        Response.ResponseBuilder responseBuilder = Response.ok(new GenericEntity<List<T>>(items) {})
                .header("X-Total-Count", totalElements)
                .header("X-Total-Pages", totalPages)
                .header("X-Current-Page", page)
                .header("X-Page-Size", size)
                .link(firstPageUri, "first")
                .link(lastPageUri, "last");
        
        if (page > 1) {
            URI prevPageUri = baseUri.clone().queryParam("page", page - 1).build();
            responseBuilder.link(prevPageUri, "prev");
        }
        
        if (page < totalPages) {
            URI nextPageUri = baseUri.clone().queryParam("page", page + 1).build();
            responseBuilder.link(nextPageUri, "next");
        }
        
        return responseBuilder;
    }

    public static <T> Response.ResponseBuilder buildPaginatedResponse(
            UriInfo uriInfo,
            List<T> items,
            long totalElements,
            int page,
            int size) {
        return buildPaginatedResponse(uriInfo, items, totalElements, page, size, null);
    }
}

