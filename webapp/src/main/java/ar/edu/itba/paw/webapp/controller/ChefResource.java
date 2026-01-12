package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ChefOrdersSearchResult;
import ar.edu.itba.paw.interfaces.ChefSearchResult;
import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.DishService;
import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.OrderStatisticsService;
import ar.edu.itba.paw.interfaces.PaginationService;
import ar.edu.itba.paw.interfaces.ReviewSearchResult;
import ar.edu.itba.paw.interfaces.ReviewService;
import ar.edu.itba.paw.interfaces.SecurityService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Review;
import ar.edu.itba.paw.webapp.dto.ChefDto;
import ar.edu.itba.paw.webapp.dto.OrderDto;
import ar.edu.itba.paw.webapp.dto.ReviewDto;
import ar.edu.itba.paw.webapp.form.ChefListQueryParams;
import ar.edu.itba.paw.webapp.form.ChefOrdersQueryParams;
import ar.edu.itba.paw.webapp.form.ChefReviewsQueryParams;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import ar.edu.itba.paw.webapp.utils.PaginationUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import javax.ws.rs.core.CacheControl;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Path("/api/chefs")
public class ChefResource {

    private static final int CACHE_MAX_AGE = 0;
    private final ChefService chefService;
    private final DishService dishService;
    private final PaginationService paginationService;
    private final OrderService orderService;
    private final ReviewService reviewService;
    private final SecurityService securityService;

    @Context
    private UriInfo uriInfo;

    @Autowired
    public ChefResource(ChefService chefService, DishService dishService,
            PaginationService paginationService,
            OrderService orderService,
            ReviewService reviewService, SecurityService securityService) {
        this.chefService = chefService;
        this.dishService = dishService;
        this.paginationService = paginationService;
        this.orderService = orderService;
        this.reviewService = reviewService;
        this.securityService = securityService;
    }

    @GET
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public Response list(@Valid @BeanParam ChefListQueryParams params,
            @Context Request request) {

        // Validate pagination parameters
        PaginationService.ValidationResult validation = paginationService.validatePaginationParams(params.getPage(), params.getSize());
        if (!validation.isValid()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(validation.getErrorMessage())
                    .build();
        }

        ChefSearchResult result = chefService.searchChefs(
                params.getNeighborhoods(),
                params.getSearchText(),
                params.getPage(),
                params.getSize(),
                params.getOrder(),
                params.getMinRating()
        );

        // Build ETag for conditional caching
        String etagValue = CacheUtils.buildEtagForListUsingIds(result.getChefs(),
                Chef::getId,
                "chefs-page" + params.getPage());
        CacheControl cacheControl = CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false);

        // Evaluate preconditions - if client has same ETag, return 304
        Response notModifiedResponse = CacheUtils.evaluatePreconditions(request, etagValue, cacheControl);
        if (notModifiedResponse != null) {
            return notModifiedResponse;
        }

        // Map to DTOs and calculate dish count
        List<ChefDto> dto = result.getChefs().stream().map(c -> {
            ChefDto chefDto = ChefDto.fromChef(uriInfo, c);
            int dishCount = dishService.getDishByUser(c, null).size();
            chefDto.setDishCount(dishCount);
            return chefDto;
        }).collect(Collectors.toList());

        // Build paginated response
        Response.ResponseBuilder responseBuilder = PaginationUtils.buildPaginatedResponse(
                uriInfo,
                dto,
                result.getTotalCount(),
                params.getPage(),
                params.getSize()
        );

        // Add cache headers
        return CacheUtils.buildCachedResponse(responseBuilder, etagValue, cacheControl);
    }

    @GET
    @Path("/{chefId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("chefId") int id, @Context Request request) {
        java.util.Optional<Chef> chefOpt = chefService.findChefById(id);

        if (chefOpt.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        Chef chef = chefOpt.get();

        String etagValue = CacheUtils.buildEtagForObject(chef, "chef-" + id);
        EntityTag etag = new EntityTag(etagValue);

        Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
        if (rb != null) {
            return rb.tag(etag)
                    .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false))
                    .build();
        }

        ChefDto chefDto = ChefDto.fromChef(uriInfo, chef);
        int dishCount = dishService.getDishByUser(chef, null).size();
        chefDto.setDishCount(dishCount);

        return Response.ok(chefDto)
                .tag(etag)
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false))
                .build();
    }

    @GET
    @Path("/{chefId}/reviews")
    @Produces(MediaType.APPLICATION_JSON)
    public Response listChefReviews(@PathParam("chefId") int chefId,
            @Valid @BeanParam ChefReviewsQueryParams params,
            @Context Request request) {
        // Validate pagination parameters
        PaginationService.ValidationResult validation = paginationService.validatePaginationParams(params.getPage(), params.getSize());
        if (!validation.isValid()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(validation.getErrorMessage())
                    .build();
        }

        ReviewSearchResult result = reviewService.searchReviewsByChef(
                chefId,
                params.getOrderBy(),
                params.getPage(),
                params.getSize()
        );

        // Build ETag for conditional caching
        String etagValue = CacheUtils.buildEtagForListUsingIds(result.getReviews(),
                Review::getReviewId,
                "reviews-chef" + chefId + "-page" + params.getPage());
        CacheControl cacheControl = CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false);

        // Evaluate preconditions - if client has same ETag, return 304
        Response notModifiedResponse = CacheUtils.evaluatePreconditions(request, etagValue, cacheControl);
        if (notModifiedResponse != null) {
            return notModifiedResponse;
        }

        // Map to DTOs
        List<ReviewDto> dto = result.getReviews().stream()
                .map(r -> ReviewDto.fromReview(uriInfo, r))
                .collect(Collectors.toList());

        // Build paginated response
        Response.ResponseBuilder responseBuilder = PaginationUtils.buildPaginatedResponse(
                uriInfo,
                dto,
                result.getTotalCount(),
                params.getPage(),
                params.getSize()
        );

        // Add cache headers
        return CacheUtils.buildCachedResponse(responseBuilder, etagValue, cacheControl);
    }

    @GET
    @Path("/{chefId}/orders")
    @Produces(MediaType.APPLICATION_JSON)
    // Autorización delegada a Spring Security en WebAuthConfig
    public Response listChefOrders(@PathParam("chefId") int chefId,
                                   @Valid @BeanParam ChefOrdersQueryParams params) {
        PaginationService.ValidationResult validation = paginationService.validatePaginationParams(params.getPage(), params.getSize());
        if (!validation.isValid()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(validation.getErrorMessage())
                    .build();
        }

        Chef chef = securityService.getCurrentChef().orElseThrow(() -> 
            new IllegalStateException("Chef should be authenticated at this point"));

        ChefOrdersSearchResult result = orderService.searchChefOrders(
                chef, 
                params.getStatusCode(), 
                params.getPage(), 
                params.getSize()
        );

        List<OrderDto> orderDtos = result.getOrders().stream()
                .map(o -> OrderDto.fromOrder(uriInfo, o))
                .collect(Collectors.toList());

        Response.ResponseBuilder responseBuilder = PaginationUtils.buildPaginatedResponse(
                uriInfo,
                orderDtos,
                result.getTotalCount(),
                params.getPage(),
                params.getSize(),
                baseUri -> baseUri.replaceQueryParam("status", params.getStatusCode())
        );

        responseBuilder.cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, false, true, true));

        return responseBuilder.build();
    }

}
