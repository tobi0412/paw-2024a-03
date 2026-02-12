package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.OrderStatisticsService;
import ar.edu.itba.paw.interfaces.ReviewService;
import ar.edu.itba.paw.models.results.ChefOrdersSearchResult;
import ar.edu.itba.paw.models.results.ChefSearchResult;
import ar.edu.itba.paw.models.results.ChefWithDishCount;
import ar.edu.itba.paw.models.results.ReviewSearchResult;
import ar.edu.itba.paw.interfaces.SecurityService;
import ar.edu.itba.paw.interfaces.exceptions.ChefNotFoundException;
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
        private final OrderService orderService;
        private final ReviewService reviewService;
        private final SecurityService securityService;
        private final OrderStatisticsService orderStatisticsService;

        @Context
        private UriInfo uriInfo;

        @Autowired
        public ChefResource(ChefService chefService,
                        OrderService orderService,
                        ReviewService reviewService, SecurityService securityService,
                        OrderStatisticsService orderStatisticsService) {
                this.chefService = chefService;
                this.orderService = orderService;
                this.reviewService = reviewService;
                this.securityService = securityService;
                this.orderStatisticsService = orderStatisticsService;
        }

        @GET
        @Path("/")
        @Produces(MediaType.APPLICATION_JSON)
        public Response list(@Valid @BeanParam ChefListQueryParams params,
                        @Context Request request) {

                ChefSearchResult result = chefService.searchChefs(
                                params.getNeighborhoods(),
                                params.getSearchText(),
                                params.getPage(),
                                params.getSize(),
                                params.getOrder(),
                                params.getMinRating());

                String etagValue = CacheUtils.buildEtagForListUsingIds(result.getChefs(),
                                Chef::getId,
                                "chefs-page" + params.getPage());
                CacheControl cacheControl = CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false);

                Response notModifiedResponse = CacheUtils.evaluatePreconditions(request, etagValue, cacheControl);
                if (notModifiedResponse != null) {
                        return notModifiedResponse;
                }

                List<ChefDto> dto = result.getChefs().stream().map(c -> {
                        ChefDto chefDto = ChefDto.fromChef(uriInfo, c);
                        int dishCount = result.getDishCount(c.getId());
                        chefDto.setDishCount(dishCount);
                        return chefDto;
                }).collect(Collectors.toList());

                Response.ResponseBuilder responseBuilder = PaginationUtils.buildPaginatedResponse(
                                uriInfo,
                                dto,
                                result.getTotalCount(),
                                params.getPage(),
                                params.getSize());

                return CacheUtils.buildCachedResponse(responseBuilder, etagValue, cacheControl);
        }

        @GET
        @Path("/{chefId}")
        @Produces(MediaType.APPLICATION_JSON)
        public Response getById(@PathParam("chefId") int id, @Context Request request) {
                ChefWithDishCount chefWithCount = chefService.findChefByIdWithDishCount(id)
                                .orElseThrow(() -> new ChefNotFoundException(id));

                Chef chef = chefWithCount.getChef();

                String etagValue = CacheUtils.buildEtagForObject(chef, "chef-" + id);
                CacheControl cacheControl = CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false);

                Response notModifiedResponse = CacheUtils.evaluatePreconditions(request, etagValue, cacheControl);
                if (notModifiedResponse != null) {
                        return notModifiedResponse;
                }

                ChefDto chefDto = ChefDto.fromChef(uriInfo, chef);
                chefDto.setDishCount(chefWithCount.getDishCount());

                return CacheUtils.buildCachedResponse(
                                Response.ok(chefDto),
                                etagValue,
                                cacheControl);
        }

        @GET
        @Path("/{chefId}/reviews")
        @Produces(MediaType.APPLICATION_JSON)
        public Response listChefReviews(@PathParam("chefId") int chefId,
                        @Valid @BeanParam ChefReviewsQueryParams params,
                        @Context Request request) {
                ReviewSearchResult result = reviewService.searchReviewsByChef(
                                chefId,
                                params.getOrderBy(),
                                params.getPage(),
                                params.getSize());

                String etagValue = CacheUtils.buildEtagForListUsingIds(result.getReviews(),
                                Review::getReviewId,
                                "reviews-chef" + chefId + "-page" + params.getPage());
                CacheControl cacheControl = CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false);

                Response notModifiedResponse = CacheUtils.evaluatePreconditions(request, etagValue, cacheControl);
                if (notModifiedResponse != null) {
                        return notModifiedResponse;
                }

                List<ReviewDto> dto = result.getReviews().stream()
                                .map(r -> ReviewDto.fromReview(uriInfo, r))
                                .collect(Collectors.toList());

                Response.ResponseBuilder responseBuilder = PaginationUtils.buildPaginatedResponse(
                                uriInfo,
                                dto,
                                result.getTotalCount(),
                                params.getPage(),
                                params.getSize());

                return CacheUtils.buildCachedResponse(responseBuilder, etagValue, cacheControl);
        }

        @GET
        @Path("/{chefId}/orders/count")
        @Produces(MediaType.APPLICATION_JSON)
        public Response getChefOrdersCount(@PathParam("chefId") int chefId) {
                Chef chef = securityService.getCurrentChef().orElseThrow(
                                () -> new IllegalStateException("Chef should be authenticated at this point"));

                java.util.Map<String, Integer> countsMap = orderStatisticsService.getChefOrderCounts(chef);

                return Response.ok(countsMap)
                                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, true, true, true))
                                .build();
        }

        @GET
        @Path("/{chefId}/orders")
        @Produces(MediaType.APPLICATION_JSON)
        public Response listChefOrders(@PathParam("chefId") int chefId,
                        @Valid @BeanParam ChefOrdersQueryParams params) {
                Chef chef = securityService.getCurrentChef().orElseThrow(
                                () -> new IllegalStateException("Chef should be authenticated at this point"));

                ChefOrdersSearchResult result = orderService.searchChefOrders(
                                chef,
                                params.getStatus() != null ? params.getStatus() : "PENDING_CONFIRMATION",
                                params.getPage(),
                                params.getSize());

                Response.ResponseBuilder responseBuilder = PaginationUtils.buildPaginatedResponse(
                                uriInfo,
                                result.getOrders().stream()
                                                .map(o -> OrderDto.fromOrder(uriInfo, o))
                                                .collect(Collectors.toList()),
                                result.getTotalCount(),
                                params.getPage(),
                                params.getSize(),
                                baseUri -> baseUri.replaceQueryParam("status", params.getStatus()));

                responseBuilder.cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, false, true, true));

                return responseBuilder.build();
        }

}
