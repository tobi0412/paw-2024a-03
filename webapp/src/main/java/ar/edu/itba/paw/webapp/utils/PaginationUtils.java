package ar.edu.itba.paw.webapp.utils;

import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;
import java.util.function.Consumer;

/**
 * Utility class for building paginated responses with HATEOAS links
 */
public class PaginationUtils {

    /**
     * Calculates the total number of pages based on total elements and page size
     * 
     * @param totalElements Total number of elements
     * @param size Page size
     * @return Total number of pages
     */
    private static long calculateTotalPages(long totalElements, int size) {
        if (size <= 0) {
            return 0;
        }
        return (totalElements + size - 1) / size; // Ceiling division
    }

    /**
     * Builds a paginated response with HATEOAS links (first, last, prev, next)
     * 
     * @param <T> Type of items in the list
     * @param uriInfo UriInfo from the request context
     * @param items List of items to include in the response
     * @param totalElements Total number of elements across all pages
     * @param page Current page number (1-based)
     * @param size Page size
     * @param baseUriCustomizer Optional consumer to customize the base URI (e.g., add query params)
     * @return Response.ResponseBuilder with pagination headers and links
     */
    public static <T> Response.ResponseBuilder buildPaginatedResponse(
            UriInfo uriInfo,
            List<T> items,
            long totalElements,
            int page,
            int size,
            Consumer<UriBuilder> baseUriCustomizer) {
        
        long totalPages = calculateTotalPages(totalElements, size);
        
        // Build base URI removing page parameter
        UriBuilder baseUri = uriInfo.getRequestUriBuilder().replaceQueryParam("page");
        
        // Apply customizations (e.g., add status filter)
        if (baseUriCustomizer != null) {
            baseUriCustomizer.accept(baseUri);
        }
        
        // Build pagination links
        URI firstPageUri = baseUri.clone().queryParam("page", 1).build();
        URI lastPageUri = baseUri.clone().queryParam("page", Math.max(1, totalPages)).build();
        
        // Create response builder with common headers and links
        Response.ResponseBuilder responseBuilder = Response.ok(new GenericEntity<List<T>>(items) {})
                .header("X-Total-Count", totalElements)
                .header("X-Total-Pages", totalPages)
                .header("X-Current-Page", page)
                .header("X-Page-Size", size)
                .link(firstPageUri, "first")
                .link(lastPageUri, "last");
        
        // Add previous page link if not on first page
        if (page > 1) {
            URI prevPageUri = baseUri.clone().queryParam("page", page - 1).build();
            responseBuilder.link(prevPageUri, "prev");
        }
        
        // Add next page link if not on last page
        if (page < totalPages) {
            URI nextPageUri = baseUri.clone().queryParam("page", page + 1).build();
            responseBuilder.link(nextPageUri, "next");
        }
        
        return responseBuilder;
    }

    /**
     * Builds a paginated response with HATEOAS links (first, last, prev, next)
     * Simplified version without URI customization
     * 
     * @param <T> Type of items in the list
     * @param uriInfo UriInfo from the request context
     * @param items List of items to include in the response
     * @param totalElements Total number of elements across all pages
     * @param page Current page number (1-based)
     * @param size Page size
     * @return Response.ResponseBuilder with pagination headers and links
     */
    public static <T> Response.ResponseBuilder buildPaginatedResponse(
            UriInfo uriInfo,
            List<T> items,
            long totalElements,
            int page,
            int size) {
        return buildPaginatedResponse(uriInfo, items, totalElements, page, size, null);
    }
}

