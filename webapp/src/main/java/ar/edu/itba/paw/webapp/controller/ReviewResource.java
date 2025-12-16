package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.PaginationService;
import ar.edu.itba.paw.interfaces.ReviewService;
import ar.edu.itba.paw.interfaces.SecurityService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Review;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.dto.ReviewDto;
import ar.edu.itba.paw.webapp.form.RatingForm;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Path("/api/reviews")
public class ReviewResource {

    private static final int CACHE_MAX_AGE = 0; // Cache desactivada para reflejar cambios inmediatamente

    private final ReviewService reviewService;
    private final ChefService chefService;
    private final SecurityService securityService;
    private final PaginationService paginationService;

    @Context
    private UriInfo uriInfo;

    @Autowired
    public ReviewResource(ReviewService reviewService, ChefService chefService, 
            SecurityService securityService, PaginationService paginationService) {
        this.reviewService = reviewService;
        this.chefService = chefService;
        this.securityService = securityService;
        this.paginationService = paginationService;
    }

    @GET
    @Produces(CustomMediaType.APPLICATION_CHEFS_REVIEWS)
    public Response listByChef(@QueryParam("chefId") int chefId,
            @QueryParam("orderBy") @DefaultValue("0") int orderBy,
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("10") final int size,
            @Context Request request) {
        // Validate pagination
        PaginationService.ValidationResult validation = paginationService.validatePaginationParams(page, size);
        if (!validation.isValid()) {
            return Response.status(Response.Status.BAD_REQUEST).entity(validation.getErrorMessage()).build();
        }
        
        Chef chef = chefService.findChefById(chefId).orElse(null);
        if (chef == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        // Get reviews with pagination
        List<Review> reviews = reviewService.getReviewsByChef(chef, orderBy, page, size);

        // Cache condicional: generar ETag basado en las reviews
        String etagValue = CacheUtils.buildEtagForList(reviews,
                (r1, r2) -> Integer.compare(r1.getReviewId(), r2.getReviewId()),
                "reviews-chef" + chefId + "-page" + page);
        EntityTag etag = new EntityTag(etagValue);

        // Evaluar precondiciones - si el cliente tiene el mismo ETag, devolver 304
        Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
        if (rb != null) {
            return rb.tag(etag)
                    .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false))
                    .build();
        }

        List<ReviewDto> dto = reviews.stream().map(r -> ReviewDto.fromReview(uriInfo, r)).collect(Collectors.toList());

        // Get total count for pagination metadata
        int totalElements = reviewService.getTotalReviewCount(chef);
        long totalPages = paginationService.calculateTotalPages(totalElements, size);

        // Build pagination links
        UriBuilder baseUri = uriInfo.getRequestUriBuilder().replaceQueryParam("page");

        URI firstPageUri = baseUri.clone().queryParam("page", 1).build();
        URI lastPageUri = baseUri.clone().queryParam("page", Math.max(1, totalPages)).build();

        Response.ResponseBuilder responseBuilder = Response.ok(new GenericEntity<List<ReviewDto>>(dto) {
        })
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

        // Agregar headers de cache
        responseBuilder.tag(etag)
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false));

        return responseBuilder.build();
    }

    @POST
    @Path("/orders/{orderId}")
    @Consumes(CustomMediaType.APPLICATION_ORDERS_RATE)
    @Produces(MediaType.APPLICATION_JSON)
    public Response rateOrder(@PathParam("orderId") int orderId, @Valid @NotNull RatingForm ratingForm) {
        // Rating validation is handled by @Min/@Max in RatingForm
        
        User user = securityService.getCurrentUser().orElse(null);
        if (user == null) {
            return Response.status(Response.Status.UNAUTHORIZED).entity("{\"error\": \"User not authenticated\"}")
                    .build();
        }

        try {
            reviewService.rateOrder(orderId, ratingForm.getRating(), ratingForm.getComment(), user);
            return Response.noContent().build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }
}
