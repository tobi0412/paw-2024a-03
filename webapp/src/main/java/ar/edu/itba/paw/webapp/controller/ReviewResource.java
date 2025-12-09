package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.ReviewService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.Review;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.auth.SecurityUtils;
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
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Path("/api/reviews")
public class ReviewResource {

    private static final int CACHE_MAX_AGE = 0; // Cache desactivada para reflejar cambios inmediatamente

    private final ReviewService reviewService;
    private final ChefService chefService;
    private final OrderService orderService;
    private final UserService userService;

    @Context
    private UriInfo uriInfo;

    @Autowired
    public ReviewResource(ReviewService reviewService, ChefService chefService, OrderService orderService, UserService userService) {
        this.reviewService = reviewService;
        this.chefService = chefService;
        this.orderService = orderService;
        this.userService = userService;
    }

    @GET
    @Produces(CustomMediaType.APPLICATION_CHEFS_REVIEWS)
    public Response listByChef(@QueryParam("chefId") int chefId,
            @QueryParam("orderBy") @DefaultValue("0") int orderBy,
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("10") final int size,
            @Context Request request) {
        if (page < 1) {
            page = 1;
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
        int[] ratingQuantity = reviewService.getRatingQuantity(chef);
        int totalElements = Arrays.stream(ratingQuantity).sum();
        long totalPages = totalElements == 0 ? 1 : (totalElements + size - 1) / size; // Ceiling division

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
        if(ratingForm.getRating() < 1 || ratingForm.getRating() > 5) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Rate must be between 1 and 5").build();
        }

        User user = SecurityUtils.getCurrentUser(userService);
        if (user == null) {
            return Response.status(Response.Status.UNAUTHORIZED).entity("{\"error\": \"User not authenticated\"}").build();
        }

        Order order = orderService.getOrderById(orderId).orElse(null);
        if(order == null) return Response.status(Response.Status.NOT_FOUND).build();

        chefService.rateChef(order.getChef(), ratingForm.getRating(), ratingForm.getComment(), user);
        orderService.setRated(order);

        return Response.noContent().build();
    }
}
